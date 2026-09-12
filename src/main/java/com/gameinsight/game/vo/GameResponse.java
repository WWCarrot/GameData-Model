package com.gameinsight.game.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record GameResponse(
        String id,
        String name,
        List<String> platforms,
        String genre,
        BigDecimal price,
        BigDecimal rating,
        @JsonProperty("review_distribution") ReviewDistributionResponse reviewDistribution,
        List<String> tags,
        @JsonProperty("release_date") LocalDate releaseDate,
        String developer,
        String description
) {
}

