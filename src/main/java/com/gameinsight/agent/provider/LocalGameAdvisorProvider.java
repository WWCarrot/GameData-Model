package com.gameinsight.agent.provider;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.agent.provider", havingValue = "local", matchIfMissing = true)
public class LocalGameAdvisorProvider implements AgentProvider {

    @Override
    public String name() {
        return "local-rule-engine";
    }

    @Override
    public boolean aiGenerated() {
        return false;
    }

    @Override
    public String description() {
        return "本地可解释推荐已启用；配置 DeepSeek API Key 后可切换为 AI 游戏顾问。";
    }

    @Override
    public AgentReply reply(AgentPrompt prompt) {
        String answer = "我已结合你的收藏、评分和浏览记录筛选候选游戏。"
                + "下面的推荐卡片来自项目自己的推荐算法，可查看匹配分和推荐理由。"
                + "当前使用本地规则引擎，因此不会生成数据之外的游戏信息。";
        return new AgentReply(answer, null);
    }
}
