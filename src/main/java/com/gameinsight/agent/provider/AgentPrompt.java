package com.gameinsight.agent.provider;

public record AgentPrompt(
        String userMessage,
        String gameContext,
        String conversationContext
) {
}
