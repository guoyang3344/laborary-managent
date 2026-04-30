package com.lab.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.entity.Laboratory;
import com.lab.entity.Reservation;
import com.lab.mapper.ReservationMapper;
import com.lab.service.LaboratoryService;
import com.lab.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Autowired
    private LaboratoryService laboratoryService;

    @Override
    public List<Reservation> getAllReservations() {
        return baseMapper.selectListWithDetail();
    }

    @Override
    public Page<Reservation> getReservationPage(Integer pageNum, Integer pageSize, Long laboratoryId, Long userId, Integer status) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        if (laboratoryId != null) {
            wrapper.eq(Reservation::getLaboratoryId, laboratoryId);
        }
        if (userId != null) {
            wrapper.eq(Reservation::getUserId, userId);
        }
        if (status != null) {
            wrapper.eq(Reservation::getStatus, status);
        }
        wrapper.orderByDesc(Reservation::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public Reservation getReservationById(Long id) {
        return baseMapper.selectByIdWithDetail(id);
    }

    @Override
    public boolean createReservation(Reservation reservation) {
        Laboratory lab = laboratoryService.getById(reservation.getLaboratoryId());
        if (lab == null) {
            throw new RuntimeException("实验室不存在");
        }
        if (lab.getStatus() != 1) {
            throw new RuntimeException("实验室当前不可用");
        }

        if (reservation.getParticipants() != null && reservation.getParticipants() > lab.getCapacity()) {
            throw new RuntimeException("参与人数超过实验室容量");
        }

        validateTimeRange(reservation.getReservationDate(),
                reservation.getTimeSlotStart(),
                reservation.getTimeSlotEnd(),
                lab.getOpenTimeStart(),
                lab.getOpenTimeEnd());

        Map<String, Object> conflictCheck = checkConflict(
                reservation.getLaboratoryId(),
                reservation.getReservationDate(),
                reservation.getTimeSlotStart().toString(),
                reservation.getTimeSlotEnd().toString(),
                null
        );
        if ((boolean) conflictCheck.get("hasConflict")) {
            throw new RuntimeException("时间段与其他预约冲突");
        }

        reservation.setReservationNo("RES" + IdUtil.getSnowflakeNextIdStr());
        reservation.setStatus(0);
        return save(reservation);
    }

    @Override
    public boolean updateReservation(Reservation reservation) {
        Reservation existing = getById(reservation.getId());
        if (existing == null) {
            throw new RuntimeException("预约不存在");
        }
        if (existing.getStatus() != 0) {
            throw new RuntimeException("只有待审批的预约可以修改");
        }

        if (reservation.getLaboratoryId() != null && !reservation.getLaboratoryId().equals(existing.getLaboratoryId())) {
            Laboratory lab = laboratoryService.getById(reservation.getLaboratoryId());
            if (lab == null || lab.getStatus() != 1) {
                throw new RuntimeException("选择的实验室不可用");
            }
        }

        if (reservation.getReservationDate() != null ||
                reservation.getTimeSlotStart() != null ||
                reservation.getTimeSlotEnd() != null) {
            Long labId = reservation.getLaboratoryId() != null ? reservation.getLaboratoryId() : existing.getLaboratoryId();
            LocalDate date = reservation.getReservationDate() != null ? reservation.getReservationDate() : existing.getReservationDate();
            LocalTime start = reservation.getTimeSlotStart() != null ? reservation.getTimeSlotStart() : existing.getTimeSlotStart();
            LocalTime end = reservation.getTimeSlotEnd() != null ? reservation.getTimeSlotEnd() : existing.getTimeSlotEnd();

            Laboratory lab = laboratoryService.getById(labId);
            validateTimeRange(date, start, end, lab.getOpenTimeStart(), lab.getOpenTimeEnd());

            Map<String, Object> conflictCheck = checkConflict(labId, date, start.toString(), end.toString(), existing.getId());
            if ((boolean) conflictCheck.get("hasConflict")) {
                throw new RuntimeException("时间段与其他预约冲突");
            }
        }

        return updateById(reservation);
    }

    @Override
    public boolean cancelReservation(Long id, Long userId) {
        Reservation existing = getById(id);
        if (existing == null) {
            throw new RuntimeException("预约不存在");
        }
        if (existing.getStatus() == 3) {
            throw new RuntimeException("预约已取消");
        }
        if (existing.getStatus() == 4) {
            throw new RuntimeException("预约已完成，无法取消");
        }

        existing.setStatus(3);
        return updateById(existing);
    }

    @Override
    public List<Reservation> getReservationsByDate(LocalDate date) {
        return baseMapper.selectByDate(date);
    }

    @Override
    public List<Reservation> getReservationsByLabAndDate(Long laboratoryId, LocalDate date) {
        return baseMapper.selectByLabAndDate(laboratoryId, date);
    }

    @Override
    public Map<String, Object> checkConflict(Long laboratoryId, LocalDate reservationDate, String timeSlotStart, String timeSlotEnd, Long excludeId) {
        Map<String, Object> result = new HashMap<>();
        LocalTime start = LocalTime.parse(timeSlotStart);
        LocalTime end = LocalTime.parse(timeSlotEnd);

        List<Reservation> existingReservations = baseMapper.selectConflictingReservations(
                laboratoryId, reservationDate, excludeId == null ? -1L : excludeId
        );

        List<Map<String, Object>> conflicts = new ArrayList<>();
        for (Reservation res : existingReservations) {
            if (isTimeOverlap(start, end, res.getTimeSlotStart(), res.getTimeSlotEnd())) {
                Map<String, Object> conflict = new HashMap<>();
                conflict.put("id", res.getId());
                conflict.put("reservationNo", res.getReservationNo());
                conflict.put("timeSlotStart", res.getTimeSlotStart().toString());
                conflict.put("timeSlotEnd", res.getTimeSlotEnd().toString());
                conflict.put("status", res.getStatus());
                conflicts.add(conflict);
            }
        }

        result.put("hasConflict", !conflicts.isEmpty());
        result.put("conflicts", conflicts);
        return result;
    }

    @Override
    public List<Map<String, Object>> getAvailableTimeSlots(Long laboratoryId, LocalDate date) {
        Laboratory lab = laboratoryService.getById(laboratoryId);
        if (lab == null || lab.getStatus() != 1) {
            return new ArrayList<>();
        }

        List<Reservation> reservations = getReservationsByLabAndDate(laboratoryId, date);
        reservations.removeIf(r -> r.getStatus() == 2 || r.getStatus() == 3);

        List<Map<String, Object>> timeSlots = new ArrayList<>();
        LocalTime current = lab.getOpenTimeStart();
        LocalTime end = lab.getOpenTimeEnd();

        while (current.isBefore(end)) {
            LocalTime slotEnd = current.plusHours(1);
            if (slotEnd.isAfter(end)) {
                break;
            }

            boolean isAvailable = true;
            for (Reservation res : reservations) {
                if (isTimeOverlap(current, slotEnd, res.getTimeSlotStart(), res.getTimeSlotEnd())) {
                    isAvailable = false;
                    break;
                }
            }

            Map<String, Object> slot = new HashMap<>();
            slot.put("start", current.toString());
            slot.put("end", slotEnd.toString());
            slot.put("available", isAvailable);
            timeSlots.add(slot);

            current = slotEnd;
        }

        return timeSlots;
    }

    private boolean isTimeOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private void validateTimeRange(LocalDate date, LocalTime start, LocalTime end, LocalTime labStart, LocalTime labEnd) {
        if (date.isBefore(LocalDate.now())) {
            throw new RuntimeException("不能预约过去的日期");
        }
        if (start.isAfter(end) || start.equals(end)) {
            throw new RuntimeException("开始时间必须早于结束时间");
        }
        if (start.isBefore(labStart) || end.isAfter(labEnd)) {
            throw new RuntimeException("预约时间必须在实验室开放时间内: " + labStart + " - " + labEnd);
        }
    }
}
