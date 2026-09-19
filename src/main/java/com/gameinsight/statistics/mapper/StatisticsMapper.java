package com.gameinsight.statistics.mapper;

import com.gameinsight.statistics.domain.CatalogSummary;
import com.gameinsight.statistics.domain.NamedCount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StatisticsMapper {

    @Select("""
            SELECT COUNT(*) AS total_games,
                   COALESCE(SUM(CASE WHEN price = 0 THEN 1 ELSE 0 END), 0) AS free_games,
                   COALESCE(ROUND(AVG(rating), 1), 0) AS average_rating
            FROM games
            """)
    CatalogSummary summarizeCatalog();

    @Select("SELECT COUNT(*) FROM app_users")
    long countUsers();

    @Select("SELECT COUNT(*) FROM user_favorites")
    long countFavorites();

    @Select("SELECT COUNT(*) FROM user_ratings")
    long countRatings();

    @Select("SELECT COUNT(*) FROM user_behaviors")
    long countBehaviors();

    @Select("""
            SELECT ge.name, COUNT(*) AS count
            FROM games g
            JOIN genres ge ON ge.id = g.genre_id
            GROUP BY ge.id, ge.name
            ORDER BY count DESC, ge.name ASC
            LIMIT #{limit}
            """)
    List<NamedCount> findTopGenres(@Param("limit") int limit);

    @Select("""
            SELECT g.name, COUNT(*) AS count
            FROM user_behaviors b
            JOIN games g ON g.id = b.game_id
            GROUP BY g.id, g.name
            ORDER BY count DESC, g.rating DESC, g.name ASC
            LIMIT #{limit}
            """)
    List<NamedCount> findPopularGames(@Param("limit") int limit);
}
