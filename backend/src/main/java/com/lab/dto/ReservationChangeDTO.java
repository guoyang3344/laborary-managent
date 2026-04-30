package com.lab.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationChangeDTO {

    private Long reservationId;

    private Long userId;

    private Long laboratoryId;

    private LocalDate reservationDate;

    private LocalTime timeSlotStart;

    private LocalTime timeSlotEnd;

    private String purpose;

    private Integer participants;

    private String changeReason;
}
