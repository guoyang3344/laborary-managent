package com.lab.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.common.Result;
import com.lab.dto.ApprovalDTO;
import com.lab.dto.ReservationChangeDTO;
import com.lab.entity.Reservation;
import com.lab.service.ApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    @GetMapping("/pending")
    public Result<Page<Reservation>> getPendingApprovals(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long approverRoleId) {
        return Result.success(approvalService.getPendingApprovals(pageNum, pageSize, approverRoleId));
    }

    @PostMapping("/approve")
    public Result<Boolean> approve(@RequestBody ApprovalDTO dto) {
        try {
            boolean result = approvalService.approve(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/reject")
    public Result<Boolean> reject(@RequestBody ApprovalDTO dto) {
        try {
            boolean result = approvalService.reject(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/change")
    public Result<Boolean> changeReservation(@RequestBody ReservationChangeDTO dto) {
        try {
            boolean result = approvalService.changeReservation(dto);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/complete/{id}")
    public Result<Boolean> completeReservation(@PathVariable Long id) {
        try {
            boolean result = approvalService.completeReservation(id);
            return Result.success(result);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/my-reservations")
    public Result<Page<Reservation>> getMyReservations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(approvalService.getMyReservations(pageNum, pageSize, userId, status));
    }
}
