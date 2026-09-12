package com.gameinsight.behavior.mapper;

import com.gameinsight.behavior.domain.UserBehavior;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BehaviorMapper {

    @Insert("""
            INSERT INTO user_behaviors (user_id, game_id, behavior_type)
            VALUES (#{userId}, #{gameId}, #{behaviorType})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(UserBehavior behavior);

    @Select("""
            SELECT b.id, b.user_id, b.game_id, b.behavior_type, b.created_at,
                   g.game_code, g.name AS game_name
            FROM user_behaviors b
            JOIN games g ON g.id = b.game_id
            WHERE b.user_id = #{userId}
            ORDER BY b.created_at DESC, b.id DESC
            LIMIT #{limit}
            """)
    List<UserBehavior> findRecentByUserId(@Param("userId") long userId, @Param("limit") int limit);
}
