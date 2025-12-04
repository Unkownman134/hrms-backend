package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * R16: 审批流程步骤历史记录 T_Approval_Step
 */
@Data
@TableName("t_approval_step")
public class ApprovalStep {

    @TableId(value = "StepID", type = IdType.AUTO)
    private Integer stepId;

    @TableField("RequestID")
    private Integer requestId;

    @TableField("ApproverID")
    private Integer approverId;

    @TableField("Action")
    private String action; // 同意, 拒绝, 撤销

    @TableField("ActionTime")
    private LocalDateTime actionTime;

    @TableField("Comments")
    private String comments;

    @TableField("StepOrder")
    private Integer stepOrder; // 简易流中恒定为 1
}