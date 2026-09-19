package com.gameinsight.agent.service;

import com.gameinsight.agent.domain.AgentConversation;
import com.gameinsight.agent.domain.AgentMessage;
import com.gameinsight.agent.dto.AgentChatRequest;
import com.gameinsight.agent.mapper.AgentMapper;
import com.gameinsight.agent.provider.AgentPrompt;
import com.gameinsight.agent.provider.AgentProvider;
import com.gameinsight.agent.provider.AgentReply;
import com.gameinsight.agent.vo.AgentChatResponse;
import com.gameinsight.agent.vo.AgentMessageResponse;
import com.gameinsight.agent.vo.AgentStatusResponse;
import com.gameinsight.common.exception.BadRequestException;
import com.gameinsight.recommendation.service.RecommendationService;
import com.gameinsight.recommendation.vo.RecommendationResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgentService {

    private static final int MAX_CONTEXT_MESSAGES = 8;

    private final AgentMapper agentMapper;
    private final AgentProvider agentProvider;
    private final RecommendationService recommendationService;

    public AgentService(
            AgentMapper agentMapper,
            AgentProvider agentProvider,
            RecommendationService recommendationService
    ) {
        this.agentMapper = agentMapper;
        this.agentProvider = agentProvider;
        this.recommendationService = recommendationService;
    }

    public AgentStatusResponse status() {
        return new AgentStatusResponse(
                agentProvider.name(),
                agentProvider.aiGenerated(),
                agentProvider.description()
        );
    }

    public AgentChatResponse chat(long userId, AgentChatRequest request) {
        long startedAt = System.nanoTime();
        String message = request.message().trim();
        AgentConversation conversation = resolveConversation(userId, request.conversationId(), message);

        List<RecommendationResponse> recommendations = recommendationService.recommend(userId, 5);
        List<AgentMessage> history = agentMapper.findMessages(conversation.getId(), userId);
        AgentPrompt prompt = new AgentPrompt(
                message,
                buildGameContext(recommendations),
                buildConversationContext(history)
        );

        saveMessage(conversation.getId(), "USER", message);
        AgentReply reply = agentProvider.reply(prompt);
        saveMessage(conversation.getId(), "ASSISTANT", reply.answer());
        agentMapper.updateProviderReference(
                conversation.getId(),
                userId,
                agentProvider.name(),
                reply.providerReferenceId()
        );

        long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
        return new AgentChatResponse(
                conversation.getId(),
                agentProvider.name(),
                agentProvider.aiGenerated(),
                reply.answer(),
                recommendations,
                durationMs
        );
    }

    public List<AgentMessageResponse> messages(long userId, long conversationId) {
        requireConversation(userId, conversationId);
        return agentMapper.findMessages(conversationId, userId).stream()
                .map(message -> new AgentMessageResponse(
                        message.getId(),
                        message.getRole(),
                        message.getContent(),
                        message.getCreatedAt()
                ))
                .toList();
    }

    private AgentConversation resolveConversation(long userId, Long conversationId, String message) {
        if (conversationId != null) {
            return requireConversation(userId, conversationId);
        }
        AgentConversation conversation = new AgentConversation();
        conversation.setUserId(userId);
        conversation.setTitle(message.substring(0, Math.min(message.length(), 40)));
        conversation.setProvider(agentProvider.name());
        agentMapper.insertConversation(conversation);
        return conversation;
    }

    private AgentConversation requireConversation(long userId, long conversationId) {
        AgentConversation conversation = agentMapper.findConversation(conversationId, userId);
        if (conversation == null) {
            throw new BadRequestException("conversation does not exist or is not owned by the current user");
        }
        return conversation;
    }

    private void saveMessage(long conversationId, String role, String content) {
        AgentMessage message = new AgentMessage();
        message.setConversationId(conversationId);
        message.setRole(role);
        message.setContent(content);
        agentMapper.insertMessage(message);
    }

    private String buildGameContext(List<RecommendationResponse> recommendations) {
        if (recommendations.isEmpty()) {
            return "No recommendation candidates are currently available.";
        }
        return recommendations.stream()
                .map(item -> "%s | %s | rating %s | price %s | %s".formatted(
                        item.game().id(),
                        item.game().name(),
                        item.game().rating(),
                        item.game().price(),
                        item.reason()
                ))
                .reduce((left, right) -> left + "\n" + right)
                .orElseThrow();
    }

    private String buildConversationContext(List<AgentMessage> messages) {
        int start = Math.max(0, messages.size() - MAX_CONTEXT_MESSAGES);
        return messages.subList(start, messages.size()).stream()
                .map(message -> message.getRole() + ": " + message.getContent())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
    }
}
