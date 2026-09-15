package com.gameinsight.favorite.service;

import com.gameinsight.behavior.domain.BehaviorType;
import com.gameinsight.behavior.service.BehaviorService;
import com.gameinsight.common.exception.GameNotFoundException;
import com.gameinsight.favorite.mapper.FavoriteMapper;
import com.gameinsight.favorite.vo.FavoriteStatusResponse;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.game.service.GameService;
import com.gameinsight.game.vo.GameResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gameinsight.statistics.service.StatisticsService.OVERVIEW_CACHE;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final GameMapper gameMapper;
    private final GameService gameService;
    private final BehaviorService behaviorService;

    public FavoriteService(
            FavoriteMapper favoriteMapper,
            GameMapper gameMapper,
            GameService gameService,
            BehaviorService behaviorService
    ) {
        this.favoriteMapper = favoriteMapper;
        this.gameMapper = gameMapper;
        this.gameService = gameService;
        this.behaviorService = behaviorService;
    }

    public List<GameResponse> list(long userId) {
        List<Long> favoriteIds = favoriteMapper.findGameIdsByUserId(userId);
        if (favoriteIds.isEmpty()) {
            return List.of();
        }
        Map<Long, Integer> order = new HashMap<>();
        for (int index = 0; index < favoriteIds.size(); index++) {
            order.put(favoriteIds.get(index), index);
        }
        List<Game> games = gameMapper.findAll().stream()
                .filter(game -> order.containsKey(game.getId()))
                .sorted(Comparator.comparingInt(game -> order.get(game.getId())))
                .toList();
        return gameService.toResponses(games);
    }

    @Transactional
    public FavoriteStatusResponse add(long userId, String gameCode) {
        Game game = requireGame(gameCode);
        if (favoriteMapper.exists(userId, game.getId()) == 0) {
            favoriteMapper.insert(userId, game.getId());
            behaviorService.record(userId, game.getId(), BehaviorType.FAVORITE);
        }
        return new FavoriteStatusResponse(gameCode, true);
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public FavoriteStatusResponse remove(long userId, String gameCode) {
        Game game = requireGame(gameCode);
        favoriteMapper.delete(userId, game.getId());
        return new FavoriteStatusResponse(gameCode, false);
    }

    private Game requireGame(String gameCode) {
        Game game = gameMapper.findByCode(gameCode);
        if (game == null) {
            throw new GameNotFoundException(gameCode);
        }
        return game;
    }
}
