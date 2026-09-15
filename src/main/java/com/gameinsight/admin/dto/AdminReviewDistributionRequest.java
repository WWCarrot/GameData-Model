package com.gameinsight.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AdminReviewDistributionRequest(
        @Min(0) @Max(100) int good,
        @Min(0) @Max(100) int medium,
        @Min(0) @Max(100) int poor
) {
}
