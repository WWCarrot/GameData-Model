package com.gameinsight.game.mapper;

import com.gameinsight.game.domain.GameNamedRelation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface GameTagMapper {

    @Insert("INSERT INTO game_tags (game_id, tag_id) VALUES (#{gameId}, #{tagId})")
    void insert(@Param("gameId") long gameId, @Param("tagId") long tagId);

    @Delete("DELETE FROM game_tags WHERE game_id = #{gameId}")
    void deleteByGameId(long gameId);

    @Select("""
            <script>
            SELECT gt.game_id, t.name
            FROM game_tags gt
            JOIN tags t ON t.id = gt.tag_id
            WHERE gt.game_id IN
            <foreach collection="gameIds" item="gameId" open="(" separator="," close=")">
                #{gameId}
            </foreach>
            ORDER BY gt.game_id, t.id
            </script>
            """)
    List<GameNamedRelation> findNamesByGameIds(@Param("gameIds") List<Long> gameIds);
}
