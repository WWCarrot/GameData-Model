package com.gameinsight.agent.vo;

import java.time.LocalDateTime;

public record AgentMessageResponse(
        long id,
        String role,
        String content,
        LocalDateTime createdAt
) {
}
