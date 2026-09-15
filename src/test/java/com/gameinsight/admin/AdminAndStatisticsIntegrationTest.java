package com.gameinsight.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAndStatisticsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExposePublicStatistics() throws Exception {
        mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalGames").value(60))
                .andExpect(jsonPath("$.data.freeGames", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data.averageRating").isNumber())
                .andExpect(jsonPath("$.data.totalUsers", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data.topGenres").isArray());
    }

    @Test
    void shouldRejectNonAdminGameManagement() throws Exception {
        String userToken = registerAndGetToken("non_admin_user", "password123");
        mockMvc.perform(post("/api/admin/games")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gameJson("game-098", "无权限游戏", "9.0")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void shouldEvictStatisticsWhenFavoriteIsRemoved() throws Exception {
        String userToken = registerAndGetToken("favorite_stats_user", "password123");
        String authorization = "Bearer " + userToken;
        long initialFavorites = favoriteCount();

        mockMvc.perform(post("/api/favorites/game-001").header("Authorization", authorization))
                .andExpect(status().isCreated());
        org.assertj.core.api.Assertions.assertThat(favoriteCount()).isEqualTo(initialFavorites + 1);

        mockMvc.perform(delete("/api/favorites/game-001").header("Authorization", authorization))
                .andExpect(status().isOk());
        org.assertj.core.api.Assertions.assertThat(favoriteCount()).isEqualTo(initialFavorites);
    }

    @Test
    void shouldCreateUpdateDeleteGameAndEvictStatisticsCache() throws Exception {
        String adminToken = loginAndGetToken("test_admin", "test-admin-password");
        String authorization = "Bearer " + adminToken;

        mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalGames").value(60));

        mockMvc.perform(post("/api/admin/games")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gameJson("game-099", "验收测试游戏", "8.5")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value("game-099"))
                .andExpect(jsonPath("$.data.platforms", hasItems("电脑", "手机")))
                .andExpect(jsonPath("$.data.tags", hasItems("测试", "单人")));

        mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalGames").value(61));

        mockMvc.perform(put("/api/admin/games/game-099")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gameJson("game-099", "已更新测试游戏", "9.1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("已更新测试游戏"))
                .andExpect(jsonPath("$.data.rating").value(9.1));

        mockMvc.perform(delete("/api/admin/games/game-099")
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleted").value(true));

        mockMvc.perform(get("/api/games/game-099"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalGames").value(60));
    }

    private String registerAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(username, password)))
                .andExpect(status().isCreated())
                .andReturn();
        return tokenFrom(result);
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(username, password)))
                .andExpect(status().isOk())
                .andReturn();
        return tokenFrom(result);
    }

    private String credentials(String username, String password) throws Exception {
        return objectMapper.writeValueAsString(new Credentials(username, password));
    }

    private String tokenFrom(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    private long favoriteCount() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/statistics/overview"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("totalFavorites").asLong();
    }

    private String gameJson(String gameCode, String name, String rating) {
        return """
                {
                  "gameCode":"%s",
                  "name":"%s",
                  "platforms":["电脑","手机"],
                  "genre":"测试类型",
                  "price":99.00,
                  "rating":%s,
                  "reviewDistribution":{"good":80,"medium":15,"poor":5},
                  "tags":["测试","单人"],
                  "releaseDate":"2026-01-01",
                  "developer":"测试工作室",
                  "description":"用于验证管理员完整增删改查流程。"
                }
                """.formatted(gameCode, name, rating);
    }

    private record Credentials(String username, String password) {
    }
}
