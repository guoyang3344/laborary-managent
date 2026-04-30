package com.lab.service;

import com.lab.dto.StatisticsDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsService {

    Map<String, Object> getOverviewStatistics();

    List<StatisticsDTO> getLaboratoryStatistics(Long laboratoryId, LocalDate startDate, LocalDate endDate);

    List<StatisticsDTO> getMonthlyStatistics(Integer year, Integer month);

    Map<String, Object> getUtilizationRate(Long laboratoryId, LocalDate startDate, LocalDate endDate);

    List<Map<String, Object>> getTopLaboratories(Integer limit);

    List<Map<String, Object>> getUserUsageStatistics(Long userId);
}
