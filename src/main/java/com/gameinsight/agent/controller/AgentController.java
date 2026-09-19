package com.gameinsight.agent.controller;

import com.gameinsight.agent.dto.AgentChatRequest;
import com.gameinsight.agent.service.AgentService;
import com.gameinsight.agent.vo.AgentChatResponse;
import com.gameinsight.agent.vo.AgentMessageResponse;
import com.gameinsight.agent.vo.AgentStatusResponse;
import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
@Tag(name = "AI 游戏顾问", description = "结合用户偏好和游戏库的对话式推荐")
@SecurityRequirement(name = "bearerAuth")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @GetMapping("/status")
    @Operation(summary = "查看游戏顾问运行模式")
    public ApiResponse<AgentStatusResponse> status() {
        return ApiResponse.success(agentService.status());
    }

    @PostMapping("/chat")
    @Operation(summary = "向游戏顾问发送消息")
    public ApiResponse<AgentChatResponse> chat(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AgentChatRequest request
    ) {
        return ApiResponse.success(agentService.chat(user.id(), request));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    @Operation(summary = "读取当前用户的顾问会话记录")
    public ApiResponse<List<AgentMessageResponse>> messages(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable long conversationId
    ) {
        return ApiResponse.success(agentService.messages(user.id(), conversationId));
    }
}
