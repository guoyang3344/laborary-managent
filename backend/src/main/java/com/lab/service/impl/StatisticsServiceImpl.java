package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.dto.StatisticsDTO;
import com.lab.entity.Laboratory;
import com.lab.entity.Reservation;
import com.lab.entity.UsageRecord;
import com.lab.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UsageRecordService usageRecordService;

    @Autowired
    private LaboratoryService laboratoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private ViolationService violationService;

    @Override
    public Map<String, Object> getOverviewStatistics() {
        Map<String, Object> result = new HashMap<>();

        long totalLaboratories = laboratoryService.count();
        long totalUsers = userService.count();
        long totalReservations = reservationService.count();
        long pendingReservations = reservationService.count(
                new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 0)
        );
        long completedReservations = reservationService.count(
                new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 4)
        );
        long totalViolations = violationService.count();
        long pendingViolations = violationService.count(
                new LambdaQueryWrapper<com.lab.entity.Violation>().eq(com.lab.entity.Violation::getStatus, 0)
        );

        result.put("totalLaboratories", totalLaboratories);
        result.put("totalUsers", totalUsers);
        result.put("totalReservations", totalReservations);
        result.put("pendingReservations", pendingReservations);
        result.put("completedReservations", completedReservations);
        result.put("totalViolations", totalViolations);
        result.put("pendingViolations", pendingViolations);

        return result;
    }

    @Override
    public List<StatisticsDTO> getLaboratoryStatistics(Long laboratoryId, LocalDate startDate, LocalDate endDate) {
        List<StatisticsDTO> result = new ArrayList<>();

        List<Laboratory> laboratories;
        if (laboratoryId != null) {
            Laboratory lab = laboratoryService.getById(laboratoryId);
            laboratories = lab != null ? Collections.singletonList(lab) : new ArrayList<>();
        } else {
            laboratories = laboratoryService.getAllLaboratories();
        }

        for (Laboratory lab : laboratories) {
            StatisticsDTO dto = calculateLabStatistics(lab, startDate, endDate);
            result.add(dto);
        }

        return result;
    }

    @Override
    public List<StatisticsDTO> getMonthlyStatistics(Integer year, Integer month) {
        YearMonth yearMonth = YearMonth.of(year != null ? year : LocalDate.now().getYear(),
                month != null ? month : LocalDate.now().getMonthValue());
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<StatisticsDTO> result = new ArrayList<>();
        List<Laboratory> laboratories = laboratoryService.getAllLaboratories();

        for (Laboratory lab : laboratories) {
            StatisticsDTO dto = calculateLabStatistics(lab, startDate, endDate);
            dto.setPeriod(yearMonth.toString());
            result.add(dto);
        }

        return result;
    }

    @Override
    public Map<String, Object> getUtilizationRate(Long laboratoryId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new HashMap<>();

        Laboratory lab = laboratoryService.getById(laboratoryId);
        if (lab == null) {
            result.put("error", "实验室不存在");
            return result;
        }

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        long openMinutesPerDay = 0;
        if (lab.getOpenTimeStart() != null && lab.getOpenTimeEnd() != null) {
            openMinutesPerDay = ChronoUnit.MINUTES.between(lab.getOpenTimeStart(), lab.getOpenTimeEnd());
        }
        long totalOpenMinutes = days * openMinutesPerDay;

        List<UsageRecord> records = usageRecordService.list(
                new LambdaQueryWrapper<UsageRecord>()
                        .eq(UsageRecord::getLaboratoryId, laboratoryId)
                        .isNotNull(UsageRecord::getActualStartTime)
                        .isNotNull(UsageRecord::getActualEndTime)
        );

        long usedMinutes = 0;
        for (UsageRecord record : records) {
            if (record.getActualStartTime() != null && record.getActualEndTime() != null) {
                LocalDate recordDate = record.getActualStartTime().toLocalDate();
                if (!recordDate.isBefore(startDate) && !recordDate.isAfter(endDate)) {
                    usedMinutes += ChronoUnit.MINUTES.between(record.getActualStartTime(), record.getActualEndTime());
                }
            }
        }

        BigDecimal utilizationRate = BigDecimal.ZERO;
        if (totalOpenMinutes > 0) {
            utilizationRate = new BigDecimal(usedMinutes)
                    .multiply(new BigDecimal(100))
                    .divide(new BigDecimal(totalOpenMinutes), 2, RoundingMode.HALF_UP);
        }

        result.put("laboratoryId", laboratoryId);
        result.put("laboratoryName", lab.getLabName());
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        result.put("totalOpenMinutes", totalOpenMinutes);
        result.put("usedMinutes", usedMinutes);
        result.put("utilizationRate", utilizationRate);

        return result;
    }

    @Override
    public List<Map<String, Object>> getTopLaboratories(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        List<Map<String, Object>> result = new ArrayList<>();
        List<Laboratory> laboratories = laboratoryService.getAllLaboratories();

        for (Laboratory lab : laboratories) {
            long reservationCount = reservationService.count(
                    new LambdaQueryWrapper<Reservation>().eq(Reservation::getLaboratoryId, lab.getId())
            );

            Map<String, Object> item = new HashMap<>();
            item.put("laboratoryId", lab.getId());
            item.put("laboratoryName", lab.getLabName());
            item.put("reservationCount", reservationCount);
            result.add(item);
        }

        result.sort((a, b) -> Long.compare((Long) b.get("reservationCount"), (Long) a.get("reservationCount")));

        return result.size() > limit ? result.subList(0, limit) : result;
    }

    @Override
    public List<Map<String, Object>> getUserUsageStatistics(Long userId) {
        List<Map<String, Object>> result = new ArrayList<>();

        List<Reservation> reservations = reservationService.list(
                new LambdaQueryWrapper<Reservation>().eq(Reservation::getUserId, userId)
        );

        Map<Long, Long> labReservationCount = new HashMap<>();
        Map<Long, String> labNames = new HashMap<>();

        for (Reservation res : reservations) {
            labReservationCount.merge(res.getLaboratoryId(), 1L, Long::sum);
            if (!labNames.containsKey(res.getLaboratoryId())) {
                Laboratory lab = laboratoryService.getById(res.getLaboratoryId());
                if (lab != null) {
                    labNames.put(lab.getId(), lab.getLabName());
                }
            }
        }

        for (Map.Entry<Long, Long> entry : labReservationCount.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("laboratoryId", entry.getKey());
            item.put("laboratoryName", labNames.get(entry.getKey()));
            item.put("reservationCount", entry.getValue());
            result.add(item);
        }

        result.sort((a, b) -> Long.compare((Long) b.get("reservationCount"), (Long) a.get("reservationCount")));

        return result;
    }

    private StatisticsDTO calculateLabStatistics(Laboratory lab, LocalDate startDate, LocalDate endDate) {
        StatisticsDTO dto = new StatisticsDTO();
        dto.setLaboratoryId(lab.getId());
        dto.setLaboratoryName(lab.getLabName());

        LambdaQueryWrapper<Reservation> reservationWrapper = new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getLaboratoryId, lab.getId());

        if (startDate != null) {
            reservationWrapper.ge(Reservation::getReservationDate, startDate);
        }
        if (endDate != null) {
            reservationWrapper.le(Reservation::getReservationDate, endDate);
        }

        long total = reservationService.count(reservationWrapper);
        dto.setTotalReservations(total);

        long completed = reservationService.count(reservationWrapper.clone()
                .eq(Reservation::getStatus, 4));
        dto.setCompletedReservations(completed);

        long canceled = reservationService.count(reservationWrapper.clone()
                .eq(Reservation::getStatus, 3));
        dto.setCanceledReservations(canceled);

        BigDecimal totalHours = BigDecimal.ZERO;
        List<UsageRecord> records = usageRecordService.list(
                new LambdaQueryWrapper<UsageRecord>().eq(UsageRecord::getLaboratoryId, lab.getId())
        );
        for (UsageRecord record : records) {
            if (record.getUsageHours() != null) {
                totalHours = totalHours.add(record.getUsageHours());
            }
        }
        dto.setTotalUsageHours(totalHours);

        return dto;
    }
}
