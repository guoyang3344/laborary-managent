package com.lab.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StatisticsDTO {

    private Long laboratoryId;

    private String laboratoryName;

    private Long totalReservations;

    private Long completedReservations;

    private Long canceledReservations;

    private BigDecimal totalUsageHours;

    private BigDecimal utilizationRate;

    private String period;
}
