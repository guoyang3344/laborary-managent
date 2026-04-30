package com.lab.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.dto.ApprovalDTO;
import com.lab.dto.ReservationChangeDTO;
import com.lab.entity.Laboratory;
import com.lab.entity.Reservation;
import com.lab.mapper.ReservationMapper;
import com.lab.service.ApprovalService;
import com.lab.service.LaboratoryService;
import com.lab.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class ApprovalServiceImpl implements ApprovalService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private LaboratoryService laboratoryService;

    @Override
    public Page<Reservation> getPendingApprovals(Integer pageNum, Integer pageSize, Long approverRoleId) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getStatus, 0)
                .orderByDesc(Reservation::getCreateTime);
        return reservationService.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approve(ApprovalDTO dto) {
        Reservation reservation = reservationMapper.selectById(dto.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        if (reservation.getStatus() != 0) {
            throw new RuntimeException("只有待审批的预约可以审批");
        }

        reservation.setStatus(1);
        reservation.setApproverId(dto.getApproverId());
        reservation.setApproveTime(LocalDateTime.now());
        reservation.setApproveRemark(dto.getApproveRemark());
        return reservationMapper.updateById(reservation) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reject(ApprovalDTO dto) {
        Reservation reservation = reservationMapper.selectById(dto.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        if (reservation.getStatus() != 0) {
            throw new RuntimeException("只有待审批的预约可以审批");
        }

        reservation.setStatus(2);
        reservation.setApproverId(dto.getApproverId());
        reservation.setApproveTime(LocalDateTime.now());
        reservation.setApproveRemark(dto.getApproveRemark());
        return reservationMapper.updateById(reservation) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeReservation(ReservationChangeDTO dto) {
        Reservation reservation = reservationMapper.selectById(dto.getReservationId());
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }

        if (reservation.getStatus() == 2 || reservation.getStatus() == 3 || reservation.getStatus() == 4) {
            throw new RuntimeException("该预约无法变更");
        }

        Long labId = dto.getLaboratoryId() != null ? dto.getLaboratoryId() : reservation.getLaboratoryId();
        Laboratory lab = laboratoryService.getById(labId);
        if (lab == null || lab.getStatus() != 1) {
            throw new RuntimeException("实验室不存在或不可用");
        }

        Reservation newReservation = new Reservation();
        newReservation.setId(reservation.getId());

        if (dto.getLaboratoryId() != null) {
            newReservation.setLaboratoryId(dto.getLaboratoryId());
        }
        if (dto.getReservationDate() != null) {
            newReservation.setReservationDate(dto.getReservationDate());
        }
        if (dto.getTimeSlotStart() != null) {
            newReservation.setTimeSlotStart(dto.getTimeSlotStart());
        }
        if (dto.getTimeSlotEnd() != null) {
            newReservation.setTimeSlotEnd(dto.getTimeSlotEnd());
        }
        if (dto.getPurpose() != null) {
            newReservation.setPurpose(dto.getPurpose());
        }
        if (dto.getParticipants() != null) {
            newReservation.setParticipants(dto.getParticipants());
        }

        newReservation.setStatus(0);
        return reservationService.updateReservation(newReservation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeReservation(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        if (reservation.getStatus() != 1) {
            throw new RuntimeException("只有已通过的预约可以标记完成");
        }

        reservation.setStatus(4);
        return reservationMapper.updateById(reservation) > 0;
    }

    @Override
    public Page<Reservation> getMyReservations(Integer pageNum, Integer pageSize, Long userId, Integer status) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId);
        if (status != null) {
            wrapper.eq(Reservation::getStatus, status);
        }
        wrapper.orderByDesc(Reservation::getCreateTime);
        return reservationService.page(page, wrapper);
    }
}
