package com.gameinsight.admin.service;

import com.gameinsight.admin.dto.AdminGameRequest;
import com.gameinsight.admin.vo.AdminDeleteResponse;
import com.gameinsight.common.exception.BadRequestException;
import com.gameinsight.common.exception.ConflictException;
import com.gameinsight.common.exception.GameNotFoundException;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.domain.NamedEntity;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.game.mapper.GamePlatformMapper;
import com.gameinsight.game.mapper.GameTagMapper;
import com.gameinsight.game.mapper.GenreMapper;
import com.gameinsight.game.mapper.PlatformMapper;
import com.gameinsight.game.mapper.TagMapper;
import com.gameinsight.game.service.GameService;
import com.gameinsight.game.vo.GameResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;

import static com.gameinsight.statistics.service.StatisticsService.OVERVIEW_CACHE;

@Service
public class AdminGameService {

    private final GameMapper gameMapper;
    private final GenreMapper genreMapper;
    private final PlatformMapper platformMapper;
    private final TagMapper tagMapper;
    private final GamePlatformMapper gamePlatformMapper;
    private final GameTagMapper gameTagMapper;
    private final GameService gameService;

    public AdminGameService(
            GameMapper gameMapper,
            GenreMapper genreMapper,
            PlatformMapper platformMapper,
            TagMapper tagMapper,
            GamePlatformMapper gamePlatformMapper,
            GameTagMapper gameTagMapper,
            GameService gameService
    ) {
        this.gameMapper = gameMapper;
        this.genreMapper = genreMapper;
        this.platformMapper = platformMapper;
        this.tagMapper = tagMapper;
        this.gamePlatformMapper = gamePlatformMapper;
        this.gameTagMapper = gameTagMapper;
        this.gameService = gameService;
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public GameResponse create(AdminGameRequest request) {
        if (gameMapper.findByCode(request.gameCode()) != null) {
            throw new ConflictException("game code already exists: " + request.gameCode());
        }
        validateReviewDistribution(request);
        Game game = toGame(request, null);
        gameMapper.insert(game);
        replaceRelations(game.getId(), request.platforms(), request.tags());
        return gameService.getGame(game.getGameCode());
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public GameResponse update(String gameCode, AdminGameRequest request) {
        if (!gameCode.equals(request.gameCode())) {
            throw new BadRequestException("path gameCode must match request gameCode");
        }
        Game existing = gameMapper.findByCode(gameCode);
        if (existing == null) {
            throw new GameNotFoundException(gameCode);
        }
        validateReviewDistribution(request);
        Game game = toGame(request, existing.getId());
        gameMapper.update(game);
        replaceRelations(game.getId(), request.platforms(), request.tags());
        return gameService.getGame(gameCode);
    }

    @Transactional
    @CacheEvict(value = OVERVIEW_CACHE, allEntries = true)
    public AdminDeleteResponse delete(String gameCode) {
        Game existing = gameMapper.findByCode(gameCode);
        if (existing == null) {
            throw new GameNotFoundException(gameCode);
        }
        gameMapper.delete(existing.getId());
        return new AdminDeleteResponse(gameCode, true);
    }

    private Game toGame(AdminGameRequest request, Long id) {
        Game game = new Game();
        game.setId(id);
        game.setGameCode(request.gameCode());
        game.setName(request.name().trim());
        game.setGenreId(findOrCreateGenre(request.genre().trim()));
        game.setPrice(request.price());
        game.setRating(request.rating());
        game.setGoodReviewPercent(request.reviewDistribution().good());
        game.setMediumReviewPercent(request.reviewDistribution().medium());
        game.setPoorReviewPercent(request.reviewDistribution().poor());
        game.setReleaseDate(request.releaseDate());
        game.setDeveloper(request.developer().trim());
        game.setDescription(request.description().trim());
        return game;
    }

    private void replaceRelations(long gameId, List<String> platforms, List<String> tags) {
        gamePlatformMapper.deleteByGameId(gameId);
        gameTagMapper.deleteByGameId(gameId);
        normalizeNames(platforms).forEach(name ->
                gamePlatformMapper.insert(gameId, findOrCreatePlatform(name)));
        normalizeNames(tags).forEach(name ->
                gameTagMapper.insert(gameId, findOrCreateTag(name)));
    }

    private List<String> normalizeNames(List<String> names) {
        return new LinkedHashSet<>(names.stream().map(String::trim).toList()).stream().toList();
    }

    private long findOrCreateGenre(String name) {
        Long id = genreMapper.findIdByName(name);
        if (id != null) {
            return id;
        }
        NamedEntity genre = new NamedEntity(name);
        genreMapper.insert(genre);
        return genre.getId();
    }

    private long findOrCreatePlatform(String name) {
        Long id = platformMapper.findIdByName(name);
        if (id != null) {
            return id;
        }
        NamedEntity platform = new NamedEntity(name);
        platformMapper.insert(platform);
        return platform.getId();
    }

    private long findOrCreateTag(String name) {
        Long id = tagMapper.findIdByName(name);
        if (id != null) {
            return id;
        }
        NamedEntity tag = new NamedEntity(name);
        tagMapper.insert(tag);
        return tag.getId();
    }

    private void validateReviewDistribution(AdminGameRequest request) {
        int total = request.reviewDistribution().good()
                + request.reviewDistribution().medium()
                + request.reviewDistribution().poor();
        if (total != 100) {
            throw new BadRequestException("review distribution must total 100");
        }
    }
}
