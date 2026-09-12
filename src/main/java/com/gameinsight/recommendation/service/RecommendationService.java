package com.gameinsight.recommendation.service;

import com.gameinsight.behavior.domain.BehaviorType;
import com.gameinsight.behavior.domain.UserBehavior;
import com.gameinsight.behavior.mapper.BehaviorMapper;
import com.gameinsight.favorite.mapper.FavoriteMapper;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.game.service.GameService;
import com.gameinsight.game.vo.GameResponse;
import com.gameinsight.rating.domain.UserRating;
import com.gameinsight.rating.mapper.RatingMapper;
import com.gameinsight.recommendation.vo.RecommendationResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RecommendationService {

    private final GameMapper gameMapper;
    private final GameService gameService;
    private final FavoriteMapper favoriteMapper;
    private final RatingMapper ratingMapper;
    private final BehaviorMapper behaviorMapper;

    public RecommendationService(
            GameMapper gameMapper,
            GameService gameService,
            FavoriteMapper favoriteMapper,
            RatingMapper ratingMapper,
            BehaviorMapper behaviorMapper
    ) {
        this.gameMapper = gameMapper;
        this.gameService = gameService;
        this.favoriteMapper = favoriteMapper;
        this.ratingMapper = ratingMapper;
        this.behaviorMapper = behaviorMapper;
    }

    public List<RecommendationResponse> recommend(long userId, int limit) {
        List<Game> games = gameMapper.findAll();
        if (games.isEmpty()) {
            return List.of();
        }
        List<GameResponse> responses = gameService.toResponses(games);
        Map<Long, GameResponse> responseByGameId = new HashMap<>();
        for (int index = 0; index < games.size(); index++) {
            responseByGameId.put(games.get(index).getId(), responses.get(index));
        }

        Map<String, Double> genreWeights = new HashMap<>();
        Map<String, Double> tagWeights = new HashMap<>();
        Map<String, Double> platformWeights = new HashMap<>();
        Set<Long> excludedGameIds = new HashSet<>();

        List<Long> favorites = favoriteMapper.findGameIdsByUserId(userId);
        for (Long gameId : favorites) {
            excludedGameIds.add(gameId);
            addPreferences(responseByGameId.get(gameId), 6.0, genreWeights, tagWeights, platformWeights);
        }

        List<UserRating> ratings = ratingMapper.findByUserId(userId);
        for (UserRating rating : ratings) {
            excludedGameIds.add(rating.getGameId());
            double positiveWeight = Math.max(0.0, rating.getScore().doubleValue() - 5.0);
            addPreferences(
                    responseByGameId.get(rating.getGameId()),
                    positiveWeight,
                    genreWeights,
                    tagWeights,
                    platformWeights
            );
        }

        for (UserBehavior behavior : behaviorMapper.findRecentByUserId(userId, 100)) {
            double weight = switch (behavior.getBehaviorType()) {
                case VIEW -> 0.5;
                case FAVORITE -> 1.0;
                case RATING -> 0.75;
            };
            addPreferences(
                    responseByGameId.get(behavior.getGameId()),
                    weight,
                    genreWeights,
                    tagWeights,
                    platformWeights
            );
        }

        boolean personalized = !genreWeights.isEmpty() || !tagWeights.isEmpty() || !platformWeights.isEmpty();
        List<RecommendationCandidate> candidates = new ArrayList<>();
        for (Game game : games) {
            if (excludedGameIds.contains(game.getId())) {
                continue;
            }
            GameResponse response = responseByGameId.get(game.getId());
            double genreScore = genreWeights.getOrDefault(response.genre(), 0.0);
            double tagScore = response.tags().stream().mapToDouble(tag -> tagWeights.getOrDefault(tag, 0.0)).sum();
            double platformScore = response.platforms().stream()
                    .mapToDouble(platform -> platformWeights.getOrDefault(platform, 0.0)).sum();
            double score = response.rating().doubleValue() * 5
                    + Math.min(20, genreScore)
                    + Math.min(20, tagScore / 2)
                    + Math.min(10, platformScore / 4);
            String reason = buildReason(response, genreWeights, tagWeights, personalized);
            candidates.add(new RecommendationCandidate(response, score, reason));
        }

        return candidates.stream()
                .sorted(Comparator.comparingDouble(RecommendationCandidate::score).reversed()
                        .thenComparing(candidate -> candidate.game().rating(), Comparator.reverseOrder())
                        .thenComparing(candidate -> candidate.game().name()))
                .limit(limit)
                .map(candidate -> new RecommendationResponse(
                        candidate.game(),
                        BigDecimal.valueOf(candidate.score()).setScale(1, RoundingMode.HALF_UP),
                        candidate.reason()
                ))
                .toList();
    }

    private void addPreferences(
            GameResponse game,
            double weight,
            Map<String, Double> genreWeights,
            Map<String, Double> tagWeights,
            Map<String, Double> platformWeights
    ) {
        if (game == null || weight <= 0) {
            return;
        }
        genreWeights.merge(game.genre(), weight, Double::sum);
        game.tags().forEach(tag -> tagWeights.merge(tag, weight / 2, Double::sum));
        game.platforms().forEach(platform -> platformWeights.merge(platform, weight / 4, Double::sum));
    }

    private String buildReason(
            GameResponse game,
            Map<String, Double> genreWeights,
            Map<String, Double> tagWeights,
            boolean personalized
    ) {
        if (!personalized) {
            return "高评分热门游戏";
        }
        if (genreWeights.getOrDefault(game.genre(), 0.0) > 0) {
            return "匹配偏好类型：" + game.genre();
        }
        return game.tags().stream()
                .filter(tag -> tagWeights.getOrDefault(tag, 0.0) > 0)
                .max(Comparator.comparingDouble(tag -> tagWeights.getOrDefault(tag, 0.0)))
                .map(tag -> "匹配偏好标签：" + tag)
                .orElse("综合评分较高");
    }

    private record RecommendationCandidate(GameResponse game, double score, String reason) {
    }
}
