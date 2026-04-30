package com.lab.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("lab_reservation")
public class Reservation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String reservationNo;

    private Long laboratoryId;

    private Long userId;

    private LocalDate reservationDate;

    private LocalTime timeSlotStart;

    private LocalTime timeSlotEnd;

    private String purpose;

    private Integer participants;

    private Integer status;

    private Long approverId;

    private LocalDateTime approveTime;

    private String approveRemark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String laboratoryName;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String approverName;
}
