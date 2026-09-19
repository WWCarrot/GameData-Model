package com.gameinsight.agent.vo;

import com.gameinsight.recommendation.vo.RecommendationResponse;

import java.util.List;

public record AgentChatResponse(
        long conversationId,
        String provider,
        boolean aiGenerated,
        String answer,
        List<RecommendationResponse> recommendations,
        long durationMs
) {
}
