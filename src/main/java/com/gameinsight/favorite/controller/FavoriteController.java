package com.gameinsight.favorite.controller;

import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.favorite.service.FavoriteService;
import com.gameinsight.favorite.vo.FavoriteStatusResponse;
import com.gameinsight.game.vo.GameResponse;
import com.gameinsight.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/favorites")
@Tag(name = "Favorites", description = "Authenticated user's favorite games")
@SecurityRequirement(name = "bearerAuth")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    @Operation(summary = "List favorites")
    public ApiResponse<List<GameResponse>> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.success(favoriteService.list(user.id()));
    }

    @PostMapping("/{gameCode}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a favorite")
    public ApiResponse<FavoriteStatusResponse> add(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Pattern(regexp = "game-[0-9]{3}") String gameCode
    ) {
        return ApiResponse.success(favoriteService.add(user.id(), gameCode));
    }

    @DeleteMapping("/{gameCode}")
    @Operation(summary = "Remove a favorite")
    public ApiResponse<FavoriteStatusResponse> remove(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Pattern(regexp = "game-[0-9]{3}") String gameCode
    ) {
        return ApiResponse.success(favoriteService.remove(user.id(), gameCode));
    }
}
