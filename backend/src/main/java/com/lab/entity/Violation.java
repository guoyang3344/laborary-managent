package com.lab.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lab_violation")
public class Violation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String violationNo;

    private Long userId;

    private Long laboratoryId;

    private Long reservationId;

    private String violationType;

    private LocalDateTime violationTime;

    private String description;

    private String handleRemark;

    private Integer status;

    private Long handlerId;

    private LocalDateTime handleTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String laboratoryName;

    @TableField(exist = false)
    private String handlerName;
}
