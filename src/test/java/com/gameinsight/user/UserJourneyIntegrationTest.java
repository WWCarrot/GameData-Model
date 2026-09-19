package com.gameinsight.user;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gameinsight.user.domain.User;
import com.gameinsight.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserJourneyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Test
    void shouldRegisterHashPasswordAndLogin() throws Exception {
        register("career_user", "password123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.username").value("career_user"));

        User saved = userMapper.findByUsername("career_user");
        assertThat(saved.getPasswordHash()).startsWith("$2");
        assertThat(saved.getPasswordHash()).doesNotContain("password123");

        register("career_user", "password123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));

        login("career_user", "wrong-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("invalid username or password"));

        login("CAREER_USER", "password123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    void shouldProtectPersonalEndpoints() throws Exception {
        mockMvc.perform(get("/api/favorites"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));

        mockMvc.perform(get("/api/recommendations").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCompleteFavoriteRatingBehaviorAndRecommendationJourney() throws Exception {
        String token = tokenFrom(register("feature_user", "password123")
                .andExpect(status().isCreated())
                .andReturn());
        String authorization = "Bearer " + token;

        mockMvc.perform(get("/api/recommendations").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(10)))
                .andExpect(jsonPath("$.data[0].reason").value("高评分热门游戏"));

        mockMvc.perform(post("/api/favorites/game-001").header("Authorization", authorization))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.favorite").value(true));

        mockMvc.perform(get("/api/favorites").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem("game-001")));

        mockMvc.perform(post("/api/games/game-002/ratings")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":9.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(9.5));

        mockMvc.perform(get("/api/games/game-003").header("Authorization", authorization))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/behaviors/views")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gameCode\":\"game-003\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/behaviors").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].type", containsInAnyOrder("FAVORITE", "RATING", "VIEW")));

        mockMvc.perform(get("/api/recommendations").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].game.id", not(hasItem("game-001"))))
                .andExpect(jsonPath("$.data[*].game.id", not(hasItem("game-002"))))
                .andExpect(jsonPath("$.data[0].reason").isNotEmpty());

        mockMvc.perform(delete("/api/favorites/game-001").header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.favorite").value(false));
    }

    @Test
    void shouldServeJavaDashboardAndValidateRating() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ok"));

        String token = tokenFrom(register("rating_user", "password123").andReturn());
        mockMvc.perform(post("/api/games/game-001/ratings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void shouldPersistGroundedAdvisorConversation() throws Exception {
        String authorization = "Bearer " + tokenFrom(register("advisor_user", "password123").andReturn());

        MvcResult result = mockMvc.perform(post("/api/agent/chat")
                        .header("Authorization", authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"推荐几款周末玩的游戏\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.provider").value("local-rule-engine"))
                .andExpect(jsonPath("$.data.aiGenerated").value(false))
                .andExpect(jsonPath("$.data.answer").isNotEmpty())
                .andExpect(jsonPath("$.data.recommendations", hasSize(5)))
                .andReturn();

        long conversationId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("conversationId").asLong();
        mockMvc.perform(get("/api/agent/conversations/{id}/messages", conversationId)
                        .header("Authorization", authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].role").value("USER"))
                .andExpect(jsonPath("$.data[1].role").value("ASSISTANT"));
    }

    @Test
    void shouldIsolatePersonalDataAndAdvisorConversationsBetweenUsers() throws Exception {
        String userAAuthorization = "Bearer "
                + tokenFrom(register("isolation_user_a", "password123").andReturn());
        String userBAuthorization = "Bearer "
                + tokenFrom(register("isolation_user_b", "password123").andReturn());

        JsonNode userBRecommendationsBefore = responseData(mockMvc.perform(get("/api/recommendations")
                        .header("Authorization", userBAuthorization))
                .andExpect(status().isOk())
                .andReturn());

        mockMvc.perform(post("/api/favorites/game-001").header("Authorization", userAAuthorization))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/games/game-002/ratings")
                        .header("Authorization", userAAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":9.5}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/behaviors/views")
                        .header("Authorization", userAAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"gameCode\":\"game-003\"}"))
                .andExpect(status().isCreated());

        MvcResult conversationResult = mockMvc.perform(post("/api/agent/chat")
                        .header("Authorization", userAAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"推荐适合用户A的游戏\"}"))
                .andExpect(status().isOk())
                .andReturn();
        long conversationId = responseData(conversationResult).path("conversationId").asLong();

        mockMvc.perform(get("/api/favorites").header("Authorization", userAAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem("game-001")));
        mockMvc.perform(get("/api/behaviors").header("Authorization", userAAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].type", containsInAnyOrder("FAVORITE", "RATING", "VIEW")));

        mockMvc.perform(get("/api/favorites").header("Authorization", userBAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
        mockMvc.perform(get("/api/behaviors").header("Authorization", userBAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        JsonNode userBRecommendationsAfter = responseData(mockMvc.perform(get("/api/recommendations")
                        .header("Authorization", userBAuthorization))
                .andExpect(status().isOk())
                .andReturn());
        assertThat(userBRecommendationsAfter).isEqualTo(userBRecommendationsBefore);

        mockMvc.perform(get("/api/agent/conversations/{id}/messages", conversationId)
                        .header("Authorization", userBAuthorization))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
        mockMvc.perform(post("/api/agent/chat")
                        .header("Authorization", userBAuthorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conversationId\":%d,\"message\":\"尝试写入用户A的会话\"}"
                                .formatted(conversationId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(get("/api/agent/conversations/{id}/messages", conversationId)
                        .header("Authorization", userAAuthorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].role").value("USER"))
                .andExpect(jsonPath("$.data[1].role").value("ASSISTANT"));
    }

    private org.springframework.test.web.servlet.ResultActions register(String username, String password)
            throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new Credentials(username, password))));
    }

    private org.springframework.test.web.servlet.ResultActions login(String username, String password)
            throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new Credentials(username, password))));
    }

    private String tokenFrom(MvcResult result) throws Exception {
        JsonNode payload = objectMapper.readTree(result.getResponse().getContentAsString());
        return payload.path("data").path("accessToken").asText();
    }

    private JsonNode responseData(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).path("data");
    }

    private record Credentials(String username, String password) {
    }
}
