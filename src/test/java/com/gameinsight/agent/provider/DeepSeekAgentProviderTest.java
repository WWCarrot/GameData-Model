package com.gameinsight.agent.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DeepSeekAgentProviderTest {

    @Test
    void shouldCompleteValidatedRecommendationToolCall() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DeepSeekAgentProvider provider = new DeepSeekAgentProvider(
                builder,
                new ObjectMapper(),
                "test-key",
                "https://api.deepseek.test",
                "deepseek-flash"
        );

        server.expect(once(), requestTo("https://api.deepseek.test/responses"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(jsonPath("$.tool_choice.name").value("get_personalized_recommendations"))
                .andRespond(withSuccess("""
                        {
                          "id": "response-tool",
                          "status": "completed",
                          "output": [{
                            "type": "function_call",
                            "call_id": "call-1",
                            "name": "get_personalized_recommendations",
                            "arguments": "{}"
                          }]
                        }
                        """, MediaType.APPLICATION_JSON));

        server.expect(once(), requestTo("https://api.deepseek.test/responses"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.input[1].type").value("function_call"))
                .andExpect(jsonPath("$.input[2].type").value("function_call_output"))
                .andExpect(jsonPath("$.input[2].output").value("game-001 | 示例游戏 | rating 9.0"))
                .andRespond(withSuccess("""
                        {
                          "id": "response-answer",
                          "status": "completed",
                          "output": [{
                            "type": "message",
                            "content": [{"type": "output_text", "text": "推荐示例游戏。"}]
                          }]
                        }
                        """, MediaType.APPLICATION_JSON));

        AgentReply reply = provider.reply(new AgentPrompt(
                "推荐一款游戏",
                "game-001 | 示例游戏 | rating 9.0",
                ""
        ));

        assertThat(reply.answer()).isEqualTo("推荐示例游戏。");
        assertThat(reply.providerReferenceId()).isEqualTo("response-answer");
        server.verify();
    }
}
