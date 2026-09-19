package com.gameinsight.agent.vo;

public record AgentStatusResponse(
        String provider,
        boolean aiEnabled,
        String description
) {
}
