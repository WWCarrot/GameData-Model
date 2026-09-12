package com.gameinsight.rating.controller;

import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.rating.dto.RatingRequest;
import com.gameinsight.rating.service.RatingService;
import com.gameinsight.rating.vo.RatingResponse;
import com.gameinsight.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/games/{gameCode}/ratings")
@Tag(name = "Ratings", description = "Authenticated user's game ratings")
@SecurityRequirement(name = "bearerAuth")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    @Operation(summary = "Create or update a rating")
    public ApiResponse<RatingResponse> rate(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Pattern(regexp = "game-[0-9]{3}") String gameCode,
            @Valid @RequestBody RatingRequest request
    ) {
        return ApiResponse.success(ratingService.rate(user.id(), gameCode, request.score()));
    }
}
