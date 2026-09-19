package com.gameinsight.agent.provider;

public interface AgentProvider {

    String name();

    boolean aiGenerated();

    String description();

    AgentReply reply(AgentPrompt prompt);
}
