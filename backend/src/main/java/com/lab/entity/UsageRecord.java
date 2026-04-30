package com.lab.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("lab_usage_record")
public class UsageRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;

    private Long laboratoryId;

    private Long userId;

    private LocalDateTime actualStartTime;

    private LocalDateTime actualEndTime;

    private BigDecimal usageHours;

    private String equipmentUsed;

    private String remark;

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
}
