package com.gameinsight.behavior.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BehaviorRecordRequest(
        @NotBlank
        @Pattern(regexp = "game-[0-9]{3}", message = "gameCode must match game-000")
        String gameCode
) {
}
