package com.gameinsight.game.mapper;

import com.gameinsight.game.domain.GameNamedRelation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface GamePlatformMapper {

    @Insert("INSERT INTO game_platforms (game_id, platform_id) VALUES (#{gameId}, #{platformId})")
    void insert(@Param("gameId") long gameId, @Param("platformId") long platformId);

    @Delete("DELETE FROM game_platforms WHERE game_id = #{gameId}")
    void deleteByGameId(long gameId);

    @Select("""
            <script>
            SELECT gp.game_id, p.name
            FROM game_platforms gp
            JOIN platforms p ON p.id = gp.platform_id
            WHERE gp.game_id IN
            <foreach collection="gameIds" item="gameId" open="(" separator="," close=")">
                #{gameId}
            </foreach>
            ORDER BY gp.game_id, p.id
            </script>
            """)
    List<GameNamedRelation> findNamesByGameIds(@Param("gameIds") List<Long> gameIds);
}
