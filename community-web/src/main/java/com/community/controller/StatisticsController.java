package com.community.controller;

import com.community.common.result.Result;
import com.community.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> result = statisticsService.getOverviewStatistics();
        return Result.success(result);
    }

    @GetMapping("/venue-usage")
    public Result<List<Map<String, Object>>> getVenueUsage(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<Map<String, Object>> result = statisticsService.getVenueUsageStatistics(startDate, endDate);
        return Result.success(result);
    }

    @GetMapping("/activity-participation")
    public Result<Map<String, Object>> getActivityParticipation(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        Map<String, Object> result = statisticsService.getActivityParticipationStatistics(startDate, endDate);
        return Result.success(result);
    }

    @GetMapping("/activity-category")
    public Result<List<Map<String, Object>>> getActivityCategory() {
        List<Map<String, Object>> result = statisticsService.getActivityCategoryStatistics();
        return Result.success(result);
    }

    @GetMapping("/satisfaction-trend")
    public Result<List<Map<String, Object>>> getSatisfactionTrend(
            @RequestParam(required = false, defaultValue = "6") Integer months) {
        List<Map<String, Object>> result = statisticsService.getSatisfactionTrend(months);
        return Result.success(result);
    }
}
