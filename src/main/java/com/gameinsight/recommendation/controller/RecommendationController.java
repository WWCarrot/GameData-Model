package com.gameinsight.recommendation.controller;

import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.recommendation.service.RecommendationService;
import com.gameinsight.recommendation.vo.RecommendationResponse;
import com.gameinsight.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/recommendations")
@Tag(name = "Recommendations", description = "Explainable personalized game recommendations")
@SecurityRequirement(name = "bearerAuth")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    @Operation(summary = "Get personalized recommendations")
    public ApiResponse<List<RecommendationResponse>> recommend(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit
    ) {
        return ApiResponse.success(recommendationService.recommend(user.id(), limit));
    }
}
