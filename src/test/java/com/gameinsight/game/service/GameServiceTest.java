package com.gameinsight.game.service;

import com.gameinsight.common.exception.BadRequestException;
import com.gameinsight.game.dto.GameQueryRequest;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.game.mapper.GamePlatformMapper;
import com.gameinsight.game.mapper.GameTagMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class GameServiceTest {

    @Test
    void shouldRejectReversedPriceRangeBeforeQueryingDatabase() {
        GameMapper gameMapper = mock(GameMapper.class);
        GamePlatformMapper platformMapper = mock(GamePlatformMapper.class);
        GameTagMapper tagMapper = mock(GameTagMapper.class);
        GameService service = new GameService(gameMapper, platformMapper, tagMapper);

        GameQueryRequest query = new GameQueryRequest();
        query.setPriceMin(new BigDecimal("200"));
        query.setPriceMax(new BigDecimal("100"));

        assertThrows(BadRequestException.class, () -> service.listGames(query));
        verifyNoInteractions(gameMapper, platformMapper, tagMapper);
    }
}

