package com.gameinsight.behavior.service;

import com.gameinsight.behavior.domain.BehaviorType;
import com.gameinsight.behavior.domain.UserBehavior;
import com.gameinsight.behavior.mapper.BehaviorMapper;
import com.gameinsight.behavior.vo.UserBehaviorResponse;
import com.gameinsight.common.exception.GameNotFoundException;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.mapper.GameMapper;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.gameinsight.statistics.service.StatisticsService.OVERVIEW_CACHE;

@Service
public class BehaviorService {

    private final BehaviorMapper behaviorMapper;
    private final GameMapper gameMapper;

    public BehaviorService(BehaviorMapper behaviorMapper, GameMapper gameMapper) {
        this.behaviorMapper = behaviorMapper;
        this.gameMapper = gameMapper;
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public void record(long userId, String gameCode, BehaviorType type) {
        Game game = gameMapper.findByCode(gameCode);
        if (game == null) {
            throw new GameNotFoundException(gameCode);
        }
        record(userId, game.getId(), type);
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public void record(long userId, long gameId, BehaviorType type) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setGameId(gameId);
        behavior.setBehaviorType(type);
        behaviorMapper.insert(behavior);
    }

    public List<UserBehaviorResponse> recent(long userId, int limit) {
        return behaviorMapper.findRecentByUserId(userId, limit).stream()
                .map(behavior -> new UserBehaviorResponse(
                        behavior.getId(),
                        behavior.getGameCode(),
                        behavior.getGameName(),
                        behavior.getBehaviorType(),
                        behavior.getCreatedAt()
                ))
                .toList();
    }
}
