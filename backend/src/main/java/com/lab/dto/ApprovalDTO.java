package com.lab.dto;

import lombok.Data;

@Data
public class ApprovalDTO {

    private Long reservationId;

    private Long approverId;

    private String approveRemark;

    private Integer action;
}
