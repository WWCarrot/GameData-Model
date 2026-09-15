package com.gameinsight.admin.controller;

import com.gameinsight.admin.dto.AdminGameRequest;
import com.gameinsight.admin.service.AdminGameService;
import com.gameinsight.admin.vo.AdminDeleteResponse;
import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.game.vo.GameResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/games")
@Tag(name = "Admin games", description = "Administrator game catalogue management")
@SecurityRequirement(name = "bearerAuth")
public class AdminGameController {

    private final AdminGameService adminGameService;

    public AdminGameController(AdminGameService adminGameService) {
        this.adminGameService = adminGameService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a game")
    public ApiResponse<GameResponse> create(@Valid @RequestBody AdminGameRequest request) {
        return ApiResponse.success(adminGameService.create(request));
    }

    @PutMapping("/{gameCode}")
    @Operation(summary = "Update a game")
    public ApiResponse<GameResponse> update(
            @PathVariable @Pattern(regexp = "game-[0-9]{3}") String gameCode,
            @Valid @RequestBody AdminGameRequest request
    ) {
        return ApiResponse.success(adminGameService.update(gameCode, request));
    }

    @DeleteMapping("/{gameCode}")
    @Operation(summary = "Delete a game")
    public ApiResponse<AdminDeleteResponse> delete(
            @PathVariable @Pattern(regexp = "game-[0-9]{3}") String gameCode
    ) {
        return ApiResponse.success(adminGameService.delete(gameCode));
    }
}
