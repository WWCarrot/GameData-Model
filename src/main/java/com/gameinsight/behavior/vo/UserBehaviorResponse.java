package com.gameinsight.behavior.vo;

import com.gameinsight.behavior.domain.BehaviorType;

import java.time.LocalDateTime;

public record UserBehaviorResponse(
        long id,
        String gameId,
        String gameName,
        BehaviorType type,
        LocalDateTime createdAt
) {
}
