package com.gameinsight.favorite.mapper;

import com.gameinsight.game.domain.Game;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Select("SELECT COUNT(*) FROM user_favorites WHERE user_id = #{userId} AND game_id = #{gameId}")
    int exists(@Param("userId") long userId, @Param("gameId") long gameId);

    @Insert("INSERT INTO user_favorites (user_id, game_id) VALUES (#{userId}, #{gameId})")
    void insert(@Param("userId") long userId, @Param("gameId") long gameId);

    @Select("""
            SELECT g.id, g.game_code, g.name, g.genre_id, ge.name AS genre_name,
                   g.price, g.rating, g.good_review_percent, g.medium_review_percent,
                   g.poor_review_percent, g.release_date, g.developer, g.description,
                   g.created_at, g.updated_at
            FROM user_favorites f
            JOIN games g ON g.id = f.game_id
            JOIN genres ge ON ge.id = g.genre_id
            WHERE f.user_id = #{userId}
            ORDER BY f.created_at DESC, f.game_id DESC
            """)
    List<Game> findGamesByUserId(long userId);

    @Delete("DELETE FROM user_favorites WHERE user_id = #{userId} AND game_id = #{gameId}")
    int delete(@Param("userId") long userId, @Param("gameId") long gameId);

    @Select("SELECT game_id FROM user_favorites WHERE user_id = #{userId} ORDER BY created_at DESC, game_id DESC")
    List<Long> findGameIdsByUserId(long userId);
}
