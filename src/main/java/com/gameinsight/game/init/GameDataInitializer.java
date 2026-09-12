package com.gameinsight.game.init;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gameinsight.game.domain.Game;
import com.gameinsight.game.domain.NamedEntity;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.game.mapper.GamePlatformMapper;
import com.gameinsight.game.mapper.GameTagMapper;
import com.gameinsight.game.mapper.GenreMapper;
import com.gameinsight.game.mapper.PlatformMapper;
import com.gameinsight.game.mapper.TagMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@ConditionalOnProperty(
        prefix = "app.data-initialization",
        name = "enabled",
        havingValue = "true"
)
public class GameDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(GameDataInitializer.class);

    private final ObjectMapper objectMapper;
    private final GameMapper gameMapper;
    private final GenreMapper genreMapper;
    private final PlatformMapper platformMapper;
    private final TagMapper tagMapper;
    private final GamePlatformMapper gamePlatformMapper;
    private final GameTagMapper gameTagMapper;

    public GameDataInitializer(
            ObjectMapper objectMapper,
            GameMapper gameMapper,
            GenreMapper genreMapper,
            PlatformMapper platformMapper,
            TagMapper tagMapper,
            GamePlatformMapper gamePlatformMapper,
            GameTagMapper gameTagMapper
    ) {
        this.objectMapper = objectMapper;
        this.gameMapper = gameMapper;
        this.genreMapper = genreMapper;
        this.platformMapper = platformMapper;
        this.tagMapper = tagMapper;
        this.gamePlatformMapper = gamePlatformMapper;
        this.gameTagMapper = gameTagMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (gameMapper.countAll() > 0) {
            log.info("Game data already exists; JSON initialization skipped");
            return;
        }

        List<GameSeed> seeds = readSeeds();
        validateSeeds(seeds);
        for (GameSeed seed : seeds) {
            insertGame(seed);
        }
        log.info("Initialized {} games from data/games.json", seeds.size());
    }

    private List<GameSeed> readSeeds() throws IOException {
        ClassPathResource resource = new ClassPathResource("data/games.json");
        try (InputStream input = resource.getInputStream()) {
            return objectMapper.readValue(input, new TypeReference<>() {
            });
        }
    }

    private void validateSeeds(List<GameSeed> seeds) {
        if (seeds.isEmpty()) {
            throw new IllegalStateException("game seed data must not be empty");
        }

        Set<String> gameCodes = new HashSet<>();
        for (GameSeed seed : seeds) {
            if (isBlank(seed.id()) || isBlank(seed.name()) || isBlank(seed.genre())) {
                throw new IllegalStateException("game seed contains a blank required field");
            }
            if (!gameCodes.add(seed.id())) {
                throw new IllegalStateException("duplicate game code: " + seed.id());
            }
            if (seed.platforms() == null || seed.platforms().isEmpty()
                    || seed.tags() == null || seed.tags().isEmpty()) {
                throw new IllegalStateException("game must contain platforms and tags: " + seed.id());
            }
            if (seed.price() == null || seed.price().signum() < 0
                    || seed.rating() == null
                    || seed.rating().compareTo(BigDecimal.ZERO) < 0
                    || seed.rating().compareTo(BigDecimal.TEN) > 0) {
                throw new IllegalStateException("game price or rating is invalid: " + seed.id());
            }
            ReviewDistributionSeed distribution = seed.reviewDistribution();
            if (distribution == null
                    || distribution.good() + distribution.medium() + distribution.poor() != 100) {
                throw new IllegalStateException("review distribution must total 100: " + seed.id());
            }
        }
    }

    private void insertGame(GameSeed seed) {
        Game game = new Game();
        game.setGameCode(seed.id());
        game.setName(seed.name());
        game.setGenreId(findOrCreateGenre(seed.genre()));
        game.setPrice(seed.price());
        game.setRating(seed.rating());
        game.setGoodReviewPercent(seed.reviewDistribution().good());
        game.setMediumReviewPercent(seed.reviewDistribution().medium());
        game.setPoorReviewPercent(seed.reviewDistribution().poor());
        game.setReleaseDate(seed.releaseDate());
        game.setDeveloper(seed.developer());
        game.setDescription(seed.description());
        gameMapper.insert(game);

        for (String platform : seed.platforms()) {
            gamePlatformMapper.insert(game.getId(), findOrCreatePlatform(platform));
        }
        for (String tag : seed.tags()) {
            gameTagMapper.insert(game.getId(), findOrCreateTag(tag));
        }
    }

    private long findOrCreateGenre(String name) {
        Long id = genreMapper.findIdByName(name);
        if (id != null) {
            return id;
        }
        NamedEntity entity = new NamedEntity(name);
        genreMapper.insert(entity);
        return entity.getId();
    }

    private long findOrCreatePlatform(String name) {
        Long id = platformMapper.findIdByName(name);
        if (id != null) {
            return id;
        }
        NamedEntity entity = new NamedEntity(name);
        platformMapper.insert(entity);
        return entity.getId();
    }

    private long findOrCreateTag(String name) {
        Long id = tagMapper.findIdByName(name);
        if (id != null) {
            return id;
        }
        NamedEntity entity = new NamedEntity(name);
        tagMapper.insert(entity);
        return entity.getId();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private record GameSeed(
            String id,
            String name,
            List<String> platforms,
            String genre,
            BigDecimal price,
            BigDecimal rating,
            @JsonProperty("review_distribution") ReviewDistributionSeed reviewDistribution,
            List<String> tags,
            @JsonProperty("release_date") LocalDate releaseDate,
            String developer,
            String description
    ) {
    }

    private record ReviewDistributionSeed(int good, int medium, int poor) {
    }
}

