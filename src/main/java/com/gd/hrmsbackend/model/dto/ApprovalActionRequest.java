package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Data
public class ApprovalActionRequest {

    @NotNull(message = "审批人EmpID不能为空")
    private Integer approverId;

    @NotBlank(message = "审批动作Action不能为空")
    @Pattern(regexp = "同意|拒绝", message = "审批动作必须是'同意'或'拒绝'")
    private String action;

    private String comments;
}