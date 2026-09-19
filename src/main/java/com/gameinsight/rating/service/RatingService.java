package com.gameinsight.rating.service;

import com.gameinsight.behavior.domain.BehaviorType;
import com.gameinsight.behavior.service.BehaviorService;
import com.gameinsight.common.exception.GameNotFoundException;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.rating.domain.UserRating;
import com.gameinsight.rating.mapper.RatingMapper;
import com.gameinsight.rating.vo.RatingResponse;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class RatingService {

    private final RatingMapper ratingMapper;
    private final GameMapper gameMapper;
    private final BehaviorService behaviorService;

    public RatingService(RatingMapper ratingMapper, GameMapper gameMapper, BehaviorService behaviorService) {
        this.ratingMapper = ratingMapper;
        this.gameMapper = gameMapper;
        this.behaviorService = behaviorService;
    }

    @Transactional
    public RatingResponse rate(long userId, String gameCode, BigDecimal score) {
        Game game = gameMapper.findByCode(gameCode);
        if (game == null) {
            throw new GameNotFoundException(gameCode);
        }

        if (ratingMapper.findOne(userId, game.getId()) == null) {
            try {
                ratingMapper.insert(userId, game.getId(), score);
            } catch (DuplicateKeyException ignored) {
                ratingMapper.update(userId, game.getId(), score);
            }
        } else {
            ratingMapper.update(userId, game.getId(), score);
        }
        behaviorService.record(userId, game.getId(), BehaviorType.RATING);
        UserRating saved = ratingMapper.findOne(userId, game.getId());
        return new RatingResponse(gameCode, saved.getScore(), saved.getUpdatedAt());
    }
}
