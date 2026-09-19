package com.gameinsight.behavior.controller;

import com.gameinsight.behavior.domain.BehaviorType;
import com.gameinsight.behavior.dto.BehaviorRecordRequest;
import com.gameinsight.behavior.service.BehaviorService;
import com.gameinsight.behavior.vo.UserBehaviorResponse;
import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/behaviors")
@Tag(name = "用户行为", description = "当前登录用户最近的游戏交互")
@SecurityRequirement(name = "bearerAuth")
public class BehaviorController {

    private final BehaviorService behaviorService;

    public BehaviorController(BehaviorService behaviorService) {
        this.behaviorService = behaviorService;
    }

    @GetMapping
    @Operation(summary = "查询最近行为")
    public ApiResponse<List<UserBehaviorResponse>> recent(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit
    ) {
        return ApiResponse.success(behaviorService.recent(user.id(), limit));
    }

    @PostMapping("/views")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "显式记录一次游戏浏览")
    public ApiResponse<Void> recordView(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody BehaviorRecordRequest request
    ) {
        behaviorService.record(user.id(), request.gameCode(), BehaviorType.VIEW);
        return ApiResponse.success(null);
    }
}
