package com.gameinsight.game.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GameControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnFirstPageSortedByRating() throws Exception {
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(60))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.items", hasSize(20)))
                .andExpect(jsonPath("$.data.items[0].rating").value(9.7));
    }

    @Test
    void shouldFilterByKeywordPlatformTagAndPrice() throws Exception {
        mockMvc.perform(get("/api/games")
                        .param("keyword", "科幻")
                        .param("platform", "电脑")
                        .param("tag", "单人")
                        .param("priceMax", "300")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[*].platforms", everyItem(hasItem("电脑"))))
                .andExpect(jsonPath("$.data.items[*].tags", everyItem(hasItem("单人"))))
                .andExpect(jsonPath("$.data.items[*].price", everyItem(lessThanOrEqualTo(300.0))));
    }

    @Test
    void shouldFindGameByStableCode() throws Exception {
        mockMvc.perform(get("/api/games/game-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("game-001"))
                .andExpect(jsonPath("$.data.name").isNotEmpty())
                .andExpect(jsonPath("$.data.platforms").isArray())
                .andExpect(jsonPath("$.data.review_distribution.good").isNumber());
    }

    @Test
    void shouldReturnNotFoundForUnknownGame() throws Exception {
        mockMvc.perform(get("/api/games/game-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void shouldRejectInvalidPaginationAndPriceRange() throws Exception {
        mockMvc.perform(get("/api/games").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(get("/api/games")
                        .param("priceMin", "200")
                        .param("priceMax", "100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("priceMin must not exceed priceMax"));
    }

    @Test
    void shouldRejectInvalidParameterTypeAndGameCode() throws Exception {
        mockMvc.perform(get("/api/games").param("page", "not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(get("/api/games/not-a-game-code"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void shouldExposeOpenApiDocument() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("GameInsight API"));
    }
}
