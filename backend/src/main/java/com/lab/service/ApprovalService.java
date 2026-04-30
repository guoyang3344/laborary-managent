package com.lab.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.dto.ApprovalDTO;
import com.lab.dto.ReservationChangeDTO;
import com.lab.entity.Reservation;

public interface ApprovalService {

    Page<Reservation> getPendingApprovals(Integer pageNum, Integer pageSize, Long approverRoleId);

    boolean approve(ApprovalDTO dto);

    boolean reject(ApprovalDTO dto);

    boolean changeReservation(ReservationChangeDTO dto);

    boolean completeReservation(Long id);

    Page<Reservation> getMyReservations(Integer pageNum, Integer pageSize, Long userId, Integer status);
}
