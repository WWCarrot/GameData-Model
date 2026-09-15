package com.gameinsight.statistics.service;

import com.gameinsight.game.domain.Game;
import com.gameinsight.game.mapper.GameMapper;
import com.gameinsight.statistics.domain.NamedCount;
import com.gameinsight.statistics.mapper.StatisticsMapper;
import com.gameinsight.statistics.vo.NamedCountResponse;
import com.gameinsight.statistics.vo.OverviewResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class StatisticsService {

    public static final String OVERVIEW_CACHE = "statistics-overview";

    private final GameMapper gameMapper;
    private final StatisticsMapper statisticsMapper;

    public StatisticsService(GameMapper gameMapper, StatisticsMapper statisticsMapper) {
        this.gameMapper = gameMapper;
        this.statisticsMapper = statisticsMapper;
    }

    @Cacheable(OVERVIEW_CACHE)
    public OverviewResponse overview() {
        List<Game> games = gameMapper.findAll();
        BigDecimal averageRating = games.stream()
                .map(Game::getRating)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(games.size(), 1)), 1, RoundingMode.HALF_UP);
        long freeGames = games.stream().filter(game -> game.getPrice().signum() == 0).count();
        return new OverviewResponse(
                games.size(),
                freeGames,
                averageRating,
                statisticsMapper.countUsers(),
                statisticsMapper.countFavorites(),
                statisticsMapper.countRatings(),
                statisticsMapper.countBehaviors(),
                toResponses(statisticsMapper.findTopGenres(5)),
                toResponses(statisticsMapper.findPopularGames(5))
        );
    }

    private List<NamedCountResponse> toResponses(List<NamedCount> counts) {
        return counts.stream().map(item -> new NamedCountResponse(item.getName(), item.getCount())).toList();
    }
}
