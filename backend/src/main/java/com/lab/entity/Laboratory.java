package com.lab.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("lab_laboratory")
public class Laboratory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String labName;

    private String labCode;

    private String location;

    private Integer capacity;

    private LocalTime openTimeStart;

    private LocalTime openTimeEnd;

    private String description;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
