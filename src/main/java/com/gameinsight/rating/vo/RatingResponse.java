package com.gameinsight.rating.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RatingResponse(String gameId, BigDecimal score, LocalDateTime updatedAt) {
}
