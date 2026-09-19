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
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        return gameService.toResponses(favoriteMapper.findGamesByUserId(userId));
    }

    @Transactional
    public FavoriteStatusResponse add(long userId, String gameCode) {
        Game game = requireGame(gameCode);
        if (favoriteMapper.exists(userId, game.getId()) == 0) {
            try {
                favoriteMapper.insert(userId, game.getId());
                behaviorService.record(userId, game.getId(), BehaviorType.FAVORITE);
            } catch (DuplicateKeyException ignored) {
                // Another concurrent request already created the same favorite.
            }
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
