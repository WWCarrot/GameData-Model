package com.gameinsight.favorite.mapper;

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

    @Delete("DELETE FROM user_favorites WHERE user_id = #{userId} AND game_id = #{gameId}")
    int delete(@Param("userId") long userId, @Param("gameId") long gameId);

    @Select("SELECT game_id FROM user_favorites WHERE user_id = #{userId} ORDER BY created_at DESC, game_id DESC")
    List<Long> findGameIdsByUserId(long userId);
}
