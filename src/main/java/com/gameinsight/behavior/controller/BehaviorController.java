package com.gameinsight.behavior.controller;

import com.gameinsight.behavior.service.BehaviorService;
import com.gameinsight.behavior.vo.UserBehaviorResponse;
import com.gameinsight.common.api.ApiResponse;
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
@RequestMapping("/api/behaviors")
@Tag(name = "Behaviors", description = "Authenticated user's recent game interactions")
@SecurityRequirement(name = "bearerAuth")
public class BehaviorController {

    private final BehaviorService behaviorService;

    public BehaviorController(BehaviorService behaviorService) {
        this.behaviorService = behaviorService;
    }

    @GetMapping
    @Operation(summary = "List recent behaviors")
    public ApiResponse<List<UserBehaviorResponse>> recent(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit
    ) {
        return ApiResponse.success(behaviorService.recent(user.id(), limit));
    }
}
