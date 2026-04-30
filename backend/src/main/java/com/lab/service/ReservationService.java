package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.entity.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReservationService extends IService<Reservation> {

    List<Reservation> getAllReservations();

    Page<Reservation> getReservationPage(Integer pageNum, Integer pageSize, Long laboratoryId, Long userId, Integer status);

    Reservation getReservationById(Long id);

    boolean createReservation(Reservation reservation);

    boolean updateReservation(Reservation reservation);

    boolean cancelReservation(Long id, Long userId);

    List<Reservation> getReservationsByDate(LocalDate date);

    List<Reservation> getReservationsByLabAndDate(Long laboratoryId, LocalDate date);

    Map<String, Object> checkConflict(Long laboratoryId, LocalDate reservationDate, String timeSlotStart, String timeSlotEnd, Long excludeId);

    List<Map<String, Object>> getAvailableTimeSlots(Long laboratoryId, LocalDate date);
}
