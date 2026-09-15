package com.gameinsight.admin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AdminGameRequest(
        @NotBlank @Pattern(regexp = "game-[0-9]{3}") String gameCode,
        @NotBlank @Size(max = 120) String name,
        @NotEmpty List<@NotBlank @Size(max = 50) String> platforms,
        @NotBlank @Size(max = 50) String genre,
        @NotNull @DecimalMin("0.0") @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") @Digits(integer = 2, fraction = 1) BigDecimal rating,
        @NotNull @Valid AdminReviewDistributionRequest reviewDistribution,
        @NotEmpty List<@NotBlank @Size(max = 50) String> tags,
        @NotNull LocalDate releaseDate,
        @NotBlank @Size(max = 120) String developer,
        @NotBlank @Size(max = 5000) String description
) {
}
