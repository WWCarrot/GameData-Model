package com.gameinsight.game.controller;

import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.common.api.PageResponse;
import com.gameinsight.game.dto.GameQueryRequest;
import com.gameinsight.game.service.GameService;
import com.gameinsight.game.vo.GameResponse;
import com.gameinsight.behavior.domain.BehaviorType;
import com.gameinsight.behavior.service.BehaviorService;
import com.gameinsight.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/games")
@Tag(name = "Games", description = "Game catalogue queries")
public class GameController {

    private final GameService gameService;
    private final BehaviorService behaviorService;

    public GameController(GameService gameService, BehaviorService behaviorService) {
        this.gameService = gameService;
        this.behaviorService = behaviorService;
    }

    @GetMapping
    @Operation(summary = "List games", description = "Search, filter, sort and paginate the game catalogue")
    public ApiResponse<PageResponse<GameResponse>> listGames(
            @Valid @ModelAttribute GameQueryRequest query
    ) {
        return ApiResponse.success(gameService.listGames(query));
    }

    @GetMapping("/{gameCode}")
    @Operation(summary = "Get a game", description = "Find a game by its stable business code")
    public ApiResponse<GameResponse> getGame(
            @PathVariable
            @Pattern(regexp = "game-[0-9]{3}", message = "gameCode must match game-000")
            String gameCode,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        GameResponse game = gameService.getGame(gameCode);
        if (user != null) {
            behaviorService.record(user.id(), gameCode, BehaviorType.VIEW);
        }
        return ApiResponse.success(game);
    }
}
