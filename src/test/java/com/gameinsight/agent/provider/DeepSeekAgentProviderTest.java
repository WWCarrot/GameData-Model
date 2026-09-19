package com.gameinsight.agent.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gameinsight.common.exception.ExternalServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DeepSeekAgentProviderTest {

    @Test
    void shouldCompleteValidatedRecommendationToolCall() {
        ProviderFixture fixture = createFixture();

        expectValidToolCall(fixture.server());

        fixture.server().expect(once(), requestTo("https://api.deepseek.test/responses"))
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

        AgentReply reply = fixture.provider().reply(prompt());

        assertThat(reply.answer()).isEqualTo("推荐示例游戏。");
        assertThat(reply.providerReferenceId()).isEqualTo("response-answer");
        fixture.server().verify();
    }

    @Test
    void shouldWrapHttpFailureAsExternalServiceException() {
        ProviderFixture fixture = createFixture();
        fixture.server().expect(once(), requestTo("https://api.deepseek.test/responses"))
                .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> fixture.provider().reply(prompt()))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("DeepSeek API 调用失败（HTTP 429）");
        fixture.server().verify();
    }

    @Test
    void shouldRejectResponseWithoutRecommendationToolCall() {
        ProviderFixture fixture = createFixture();
        fixture.server().expect(once(), requestTo("https://api.deepseek.test/responses"))
                .andRespond(withSuccess("""
                        {
                          "id": "response-without-tool",
                          "status": "completed",
                          "output": []
                        }
                        """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> fixture.provider().reply(prompt()))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("DeepSeek 未请求推荐工具，无法生成可信回答");
        fixture.server().verify();
    }

    @Test
    void shouldRejectRecommendationToolCallWithArguments() {
        ProviderFixture fixture = createFixture();
        fixture.server().expect(once(), requestTo("https://api.deepseek.test/responses"))
                .andRespond(withSuccess("""
                        {
                          "id": "response-invalid-tool",
                          "status": "completed",
                          "output": [{
                            "type": "function_call",
                            "call_id": "call-1",
                            "name": "get_personalized_recommendations",
                            "arguments": "[]"
                          }]
                        }
                        """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> fixture.provider().reply(prompt()))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("DeepSeek 返回了无效的工具调用");
        fixture.server().verify();
    }

    @Test
    void shouldRejectFinalResponseWithoutText() {
        ProviderFixture fixture = createFixture();
        expectValidToolCall(fixture.server());
        fixture.server().expect(once(), requestTo("https://api.deepseek.test/responses"))
                .andRespond(withSuccess("""
                        {
                          "id": "response-without-text",
                          "status": "completed",
                          "output": [{"type": "message", "content": []}]
                        }
                        """, MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> fixture.provider().reply(prompt()))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("DeepSeek 未返回文本结果");
        fixture.server().verify();
    }

    private ProviderFixture createFixture() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        DeepSeekAgentProvider provider = new DeepSeekAgentProvider(
                builder,
                new ObjectMapper(),
                "test-key",
                "https://api.deepseek.test",
                "deepseek-flash"
        );
        return new ProviderFixture(provider, server);
    }

    private AgentPrompt prompt() {
        return new AgentPrompt(
                "推荐一款游戏",
                "game-001 | 示例游戏 | rating 9.0",
                ""
        );
    }

    private void expectValidToolCall(MockRestServiceServer server) {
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
    }

    private record ProviderFixture(
            DeepSeekAgentProvider provider,
            MockRestServiceServer server
    ) {
    }
}
