package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_approval_request")
public class ApprovalRequest {

    @TableId(value = "RequestID", type = IdType.AUTO)
    private Integer requestId;

    @TableField("RequestType")
    private String requestType;

    @TableField("StartDate")
    private LocalDate startDate;

    @TableField("EndDate")
    private LocalDate endDate;

    @TableField("Reason")
    private String reason;

    @TableField("Status")
    private String status;

    @TableField("SubmitTime")
    private LocalDateTime submitTime;

    @TableField("EmpID")
    private Integer empId;

    @TableField("ConfigID")
    private Integer configId;

    @TableField("CurrentApproverID")
    private Integer currentApproverId;
}