package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * R15: 员工申请单 T_Approval_Request
 * 对应数据库结构：RequestID, RequestType, StartDate, EndDate, Reason, Status, SubmitTime, EmpID, ConfigID, CurrentApproverID
 */
@Data
@TableName("t_approval_request")
public class ApprovalRequest {

    // RequestID: int, 主键, 自增 (申请单ID)
    @TableId(value = "RequestID", type = IdType.AUTO)
    private Integer requestId;

    // RequestType: varchar(50), 申请类型 (例如: 请假, 报销)
    @TableField("RequestType")
    private String requestType;

    // StartDate: date, 开始日期
    @TableField("StartDate")
    private LocalDate startDate;

    // EndDate: date, 结束日期
    @TableField("EndDate")
    private LocalDate endDate;

    // Reason: varchar(255), 事由
    @TableField("Reason")
    private String reason;

    // Status: varchar(20), 状态 (待审批/已通过/已拒绝/已撤销)
    @TableField("Status")
    private String status;

    // SubmitTime: timestamp, 提交时间
    @TableField("SubmitTime")
    private LocalDateTime submitTime;

    // EmpID: int, 发起人外键
    @TableField("EmpID")
    private Integer empId;

    // ConfigID: int, 流程配置外键
    @TableField("ConfigID")
    private Integer configId;

    // CurrentApproverID: int, 当前审批人外键
    @TableField("CurrentApproverID")
    private Integer currentApproverId;
}