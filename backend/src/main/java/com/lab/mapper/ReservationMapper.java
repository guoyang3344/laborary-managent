package com.lab.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    @Select("SELECT r.*, l.lab_name as laboratory_name, u.real_name as user_name, a.real_name as approver_name " +
            "FROM lab_reservation r " +
            "LEFT JOIN lab_laboratory l ON r.laboratory_id = l.id " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "LEFT JOIN sys_user a ON r.approver_id = a.id " +
            "WHERE r.deleted = 0 ORDER BY r.create_time DESC")
    List<Reservation> selectListWithDetail();

    @Select("SELECT r.*, l.lab_name as laboratory_name, u.real_name as user_name, a.real_name as approver_name " +
            "FROM lab_reservation r " +
            "LEFT JOIN lab_laboratory l ON r.laboratory_id = l.id " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "LEFT JOIN sys_user a ON r.approver_id = a.id " +
            "WHERE r.id = #{id} AND r.deleted = 0")
    Reservation selectByIdWithDetail(Long id);

    @Select("SELECT * FROM lab_reservation " +
            "WHERE laboratory_id = #{laboratoryId} " +
            "AND reservation_date = #{reservationDate} " +
            "AND status IN (0, 1, 4) " +
            "AND deleted = 0 " +
            "AND id != #{excludeId}")
    List<Reservation> selectConflictingReservations(
            @Param("laboratoryId") Long laboratoryId,
            @Param("reservationDate") LocalDate reservationDate,
            @Param("excludeId") Long excludeId);

    @Select("SELECT r.*, l.lab_name as laboratory_name " +
            "FROM lab_reservation r " +
            "LEFT JOIN lab_laboratory l ON r.laboratory_id = l.id " +
            "WHERE r.reservation_date = #{date} " +
            "AND r.deleted = 0 " +
            "ORDER BY r.time_slot_start")
    List<Reservation> selectByDate(@Param("date") LocalDate date);

    @Select("SELECT r.*, l.lab_name as laboratory_name " +
            "FROM lab_reservation r " +
            "LEFT JOIN lab_laboratory l ON r.laboratory_id = l.id " +
            "WHERE r.laboratory_id = #{laboratoryId} " +
            "AND r.reservation_date = #{date} " +
            "AND r.deleted = 0 " +
            "ORDER BY r.time_slot_start")
    List<Reservation> selectByLabAndDate(@Param("laboratoryId") Long laboratoryId, @Param("date") LocalDate date);
}
