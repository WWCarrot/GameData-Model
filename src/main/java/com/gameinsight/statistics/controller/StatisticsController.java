package com.gameinsight.statistics.controller;

import com.gameinsight.common.api.ApiResponse;
import com.gameinsight.statistics.service.StatisticsService;
import com.gameinsight.statistics.vo.OverviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "Statistics", description = "Public dashboard statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/overview")
    @Operation(summary = "Get dashboard overview")
    public ApiResponse<OverviewResponse> overview() {
        return ApiResponse.success(statisticsService.overview());
    }
}
