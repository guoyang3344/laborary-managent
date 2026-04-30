package com.lab.controller;

import com.lab.common.Result;
import com.lab.dto.StatisticsDTO;
import com.lab.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statisticsService.getOverviewStatistics());
    }

    @GetMapping("/laboratory")
    public Result<List<StatisticsDTO>> getLaboratoryStatistics(
            @RequestParam(required = false) Long laboratoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getLaboratoryStatistics(laboratoryId, startDate, endDate));
    }

    @GetMapping("/monthly")
    public Result<List<StatisticsDTO>> getMonthlyStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        return Result.success(statisticsService.getMonthlyStatistics(year, month));
    }

    @GetMapping("/utilization/{laboratoryId}")
    public Result<Map<String, Object>> getUtilizationRate(
            @PathVariable Long laboratoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getUtilizationRate(laboratoryId, startDate, endDate));
    }

    @GetMapping("/top-laboratories")
    public Result<List<Map<String, Object>>> getTopLaboratories(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getTopLaboratories(limit));
    }

    @GetMapping("/user-usage/{userId}")
    public Result<List<Map<String, Object>>> getUserUsageStatistics(@PathVariable Long userId) {
        return Result.success(statisticsService.getUserUsageStatistics(userId));
    }
}
