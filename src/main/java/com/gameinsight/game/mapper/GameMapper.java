package com.gameinsight.game.mapper;

import com.gameinsight.game.domain.Game;
import com.gameinsight.game.dto.GameQueryRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface GameMapper {

    long countAll();

    long countByQuery(@Param("query") GameQueryRequest query);

    List<Game> findPage(
            @Param("query") GameQueryRequest query,
            @Param("offset") int offset
    );

    Game findByCode(@Param("gameCode") String gameCode);

    List<Game> findAll();

    @Insert("""
            INSERT INTO games (
                game_code, name, genre_id, price, rating,
                good_review_percent, medium_review_percent, poor_review_percent,
                release_date, developer, description
            ) VALUES (
                #{gameCode}, #{name}, #{genreId}, #{price}, #{rating},
                #{goodReviewPercent}, #{mediumReviewPercent}, #{poorReviewPercent},
                #{releaseDate}, #{developer}, #{description}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Game game);

    @Update("""
            UPDATE games SET
                name = #{name}, genre_id = #{genreId}, price = #{price}, rating = #{rating},
                good_review_percent = #{goodReviewPercent},
                medium_review_percent = #{mediumReviewPercent},
                poor_review_percent = #{poorReviewPercent},
                release_date = #{releaseDate}, developer = #{developer}, description = #{description},
                updated_at = CURRENT_TIMESTAMP
            WHERE id = #{id}
            """)
    void update(Game game);

    @Delete("DELETE FROM games WHERE id = #{id}")
    void delete(long id);
}
