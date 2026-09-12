package com.gameinsight.game.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class GameMapperIntegrationTest {

    @Autowired
    private GameMapper gameMapper;

    @Test
    void shouldImportAllGamesFromJson() {
        assertEquals(60, gameMapper.countAll());
    }
}

