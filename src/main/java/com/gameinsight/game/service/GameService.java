package com.gameinsight.game.service;

import com.gameinsight.common.api.PageResponse;
import com.gameinsight.common.exception.BadRequestException;
import com.gameinsight.common.exception.GameNotFoundException;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.domain.GameNamedRelation;
import com.gameinsight.game.dto.GameQueryRequest;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.game.mapper.GamePlatformMapper;
import com.gameinsight.game.mapper.GameTagMapper;
import com.gameinsight.game.vo.GameResponse;
import com.gameinsight.game.vo.ReviewDistributionResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameService {

    private final GameMapper gameMapper;
    private final GamePlatformMapper gamePlatformMapper;
    private final GameTagMapper gameTagMapper;

    public GameService(
            GameMapper gameMapper,
            GamePlatformMapper gamePlatformMapper,
            GameTagMapper gameTagMapper
    ) {
        this.gameMapper = gameMapper;
        this.gamePlatformMapper = gamePlatformMapper;
        this.gameTagMapper = gameTagMapper;
    }

    public PageResponse<GameResponse> listGames(GameQueryRequest query) {
        validatePriceRange(query);
        long total = gameMapper.countByQuery(query);
        if (total == 0) {
            return PageResponse.of(List.of(), 0, query.getPage(), query.getSize());
        }

        int offset = (query.getPage() - 1) * query.getSize();
        List<Game> games = gameMapper.findPage(query, offset);
        return PageResponse.of(toResponses(games), total, query.getPage(), query.getSize());
    }

    public GameResponse getGame(String gameCode) {
        Game game = gameMapper.findByCode(gameCode);
        if (game == null) {
            throw new GameNotFoundException(gameCode);
        }
        return toResponses(List.of(game)).getFirst();
    }

    private void validatePriceRange(GameQueryRequest query) {
        if (query.getPriceMin() != null
                && query.getPriceMax() != null
                && query.getPriceMin().compareTo(query.getPriceMax()) > 0) {
            throw new BadRequestException("priceMin must not exceed priceMax");
        }
    }

    private List<GameResponse> toResponses(List<Game> games) {
        if (games.isEmpty()) {
            return List.of();
        }

        List<Long> gameIds = games.stream().map(Game::getId).toList();
        Map<Long, List<String>> platforms = groupRelations(gamePlatformMapper.findNamesByGameIds(gameIds));
        Map<Long, List<String>> tags = groupRelations(gameTagMapper.findNamesByGameIds(gameIds));

        return games.stream()
                .map(game -> new GameResponse(
                        game.getGameCode(),
                        game.getName(),
                        platforms.getOrDefault(game.getId(), List.of()),
                        game.getGenreName(),
                        game.getPrice(),
                        game.getRating(),
                        new ReviewDistributionResponse(
                                game.getGoodReviewPercent(),
                                game.getMediumReviewPercent(),
                                game.getPoorReviewPercent()
                        ),
                        tags.getOrDefault(game.getId(), List.of()),
                        game.getReleaseDate(),
                        game.getDeveloper(),
                        game.getDescription()
                ))
                .toList();
    }

    private Map<Long, List<String>> groupRelations(List<GameNamedRelation> relations) {
        Map<Long, List<String>> grouped = new LinkedHashMap<>();
        for (GameNamedRelation relation : relations) {
            grouped.computeIfAbsent(relation.getGameId(), ignored -> new ArrayList<>())
                    .add(relation.getName());
        }
        grouped.replaceAll((ignored, names) -> Collections.unmodifiableList(names));
        return grouped;
    }
}
