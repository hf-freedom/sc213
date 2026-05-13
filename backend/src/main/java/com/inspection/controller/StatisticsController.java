package com.inspection.controller;

import com.inspection.common.Result;
import com.inspection.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statisticsService.getOverview());
    }

    @GetMapping("/health-trend")
    public Result<Map<String, Object>> getDeviceHealthTrend() {
        return Result.success(statisticsService.getDeviceHealthTrend());
    }

    @GetMapping("/task-statistics")
    public Result<Map<String, Object>> getTaskStatistics() {
        return Result.success(statisticsService.getTaskStatistics());
    }
}