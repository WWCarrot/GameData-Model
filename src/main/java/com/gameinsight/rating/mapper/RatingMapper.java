package com.gameinsight.rating.mapper;

import com.gameinsight.rating.domain.UserRating;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface RatingMapper {

    @Select("SELECT user_id, game_id, score, created_at, updated_at FROM user_ratings WHERE user_id = #{userId} AND game_id = #{gameId}")
    UserRating findOne(@Param("userId") long userId, @Param("gameId") long gameId);

    @Select("SELECT user_id, game_id, score, created_at, updated_at FROM user_ratings WHERE user_id = #{userId}")
    List<UserRating> findByUserId(long userId);

    @Insert("INSERT INTO user_ratings (user_id, game_id, score) VALUES (#{userId}, #{gameId}, #{score})")
    void insert(@Param("userId") long userId, @Param("gameId") long gameId, @Param("score") BigDecimal score);

    @Update("UPDATE user_ratings SET score = #{score}, updated_at = CURRENT_TIMESTAMP WHERE user_id = #{userId} AND game_id = #{gameId}")
    void update(@Param("userId") long userId, @Param("gameId") long gameId, @Param("score") BigDecimal score);
}
