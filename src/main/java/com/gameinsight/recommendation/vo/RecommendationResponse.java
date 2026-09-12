package com.gameinsight.recommendation.vo;

import com.gameinsight.game.vo.GameResponse;

import java.math.BigDecimal;

public record RecommendationResponse(
        GameResponse game,
        BigDecimal matchScore,
        String reason
) {
}
