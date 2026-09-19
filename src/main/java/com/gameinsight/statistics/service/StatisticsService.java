package com.gameinsight.statistics.service;

import com.gameinsight.statistics.domain.CatalogSummary;
import com.gameinsight.statistics.domain.NamedCount;
import com.gameinsight.statistics.mapper.StatisticsMapper;
import com.gameinsight.statistics.vo.NamedCountResponse;
import com.gameinsight.statistics.vo.OverviewResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsService {

    public static final String OVERVIEW_CACHE = "statistics-overview";

    private final StatisticsMapper statisticsMapper;

    public StatisticsService(StatisticsMapper statisticsMapper) {
        this.statisticsMapper = statisticsMapper;
    }

    @Cacheable(OVERVIEW_CACHE)
    public OverviewResponse overview() {
        CatalogSummary catalog = statisticsMapper.summarizeCatalog();
        return new OverviewResponse(
                catalog.getTotalGames(),
                catalog.getFreeGames(),
                catalog.getAverageRating(),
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
