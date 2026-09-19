package com.gameinsight.statistics.domain;

import java.math.BigDecimal;

public class CatalogSummary {

    private long totalGames;
    private long freeGames;
    private BigDecimal averageRating;

    public long getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(long totalGames) {
        this.totalGames = totalGames;
    }

    public long getFreeGames() {
        return freeGames;
    }

    public void setFreeGames(long freeGames) {
        this.freeGames = freeGames;
    }

    public BigDecimal getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }
}
