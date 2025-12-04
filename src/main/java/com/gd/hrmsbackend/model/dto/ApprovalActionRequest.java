package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * R17: 审批人提交 同意/拒绝 操作的请求体
 */
@Data
public class ApprovalActionRequest {

    @NotNull(message = "审批人EmpID不能为空")
    private Integer approverId;

    @NotBlank(message = "审批动作Action不能为空")
    @Pattern(regexp = "同意|拒绝", message = "审批动作必须是'同意'或'拒绝'")
    private String action;

    // 审批意见，对于拒绝操作通常是必填的，但此处简化为可选
    private String comments;
}