package com.gameinsight.agent.mapper;

import com.gameinsight.agent.domain.AgentConversation;
import com.gameinsight.agent.domain.AgentMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AgentMapper {

    @Insert("""
            INSERT INTO agent_conversations (user_id, title, provider)
            VALUES (#{userId}, #{title}, #{provider})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertConversation(AgentConversation conversation);

    @Select("""
            SELECT id, user_id, title, provider, provider_reference_id, created_at, updated_at
            FROM agent_conversations
            WHERE id = #{conversationId} AND user_id = #{userId}
            """)
    AgentConversation findConversation(
            @Param("conversationId") long conversationId,
            @Param("userId") long userId
    );

    @Update("""
            UPDATE agent_conversations
            SET provider_reference_id = #{providerReferenceId}, provider = #{provider}, updated_at = CURRENT_TIMESTAMP
            WHERE id = #{conversationId} AND user_id = #{userId}
            """)
    void updateProviderReference(
            @Param("conversationId") long conversationId,
            @Param("userId") long userId,
            @Param("provider") String provider,
            @Param("providerReferenceId") String providerReferenceId
    );

    @Insert("""
            INSERT INTO agent_messages (conversation_id, role, content)
            VALUES (#{conversationId}, #{role}, #{content})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertMessage(AgentMessage message);

    @Select("""
            SELECT m.id, m.conversation_id, m.role, m.content, m.created_at
            FROM agent_messages m
            JOIN agent_conversations c ON c.id = m.conversation_id
            WHERE m.conversation_id = #{conversationId} AND c.user_id = #{userId}
            ORDER BY m.created_at, m.id
            """)
    List<AgentMessage> findMessages(
            @Param("conversationId") long conversationId,
            @Param("userId") long userId
    );
}
