package com.gameinsight.statistics.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

public record OverviewResponse(
        long totalGames,
        long freeGames,
        BigDecimal averageRating,
        long totalUsers,
        long totalFavorites,
        long totalRatings,
        long totalBehaviors,
        List<NamedCountResponse> topGenres,
        List<NamedCountResponse> popularGames
) implements Serializable {
}
