package com.lab.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.entity.Reservation;
import com.lab.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping("/list")
    public Result<List<Reservation>> list() {
        return Result.success(reservationService.getAllReservations());
    }

    @GetMapping("/page")
    public Result<Page<Reservation>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long laboratoryId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(reservationService.getReservationPage(pageNum, pageSize, laboratoryId, userId, status));
    }

    @GetMapping("/{id}")
    public Result<Reservation> getById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        return Result.success(reservation);
    }

    @PostMapping
    public Result<Boolean> create(@RequestBody Reservation reservation) {
        try {
            boolean result = reservationService.createReservation(reservation);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Boolean> update(@RequestBody Reservation reservation) {
        try {
            boolean result = reservationService.updateReservation(reservation);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    public Result<Boolean> cancel(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        try {
            boolean result = reservationService.cancelReservation(id, userId);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/by-date")
    public Result<List<Reservation>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(reservationService.getReservationsByDate(date));
    }

    @GetMapping("/by-lab-date")
    public Result<List<Reservation>> getByLabAndDate(
            @RequestParam Long laboratoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(reservationService.getReservationsByLabAndDate(laboratoryId, date));
    }

    @GetMapping("/check-conflict")
    public Result<Map<String, Object>> checkConflict(
            @RequestParam Long laboratoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reservationDate,
            @RequestParam String timeSlotStart,
            @RequestParam String timeSlotEnd,
            @RequestParam(required = false) Long excludeId) {
        return Result.success(reservationService.checkConflict(laboratoryId, reservationDate, timeSlotStart, timeSlotEnd, excludeId));
    }

    @GetMapping("/available-slots")
    public Result<List<Map<String, Object>>> getAvailableTimeSlots(
            @RequestParam Long laboratoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(reservationService.getAvailableTimeSlots(laboratoryId, date));
    }
}
