package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * R14: 审批流程配置表 T_Approval_Config (部门级/职位级)
 * 对应数据库结构：ConfigID, ProcessType, DeptID, ApproverPositionID
 */
@Data
@TableName("t_approval_config")
public class ApprovalConfig {

    // ConfigID: int, 主键, 自增 (配置ID)
    @TableId(value = "ConfigID", type = IdType.AUTO)
    private Integer configId;

    // ProcessType: varchar(50), 流程类型（请假/报销/出差）
    @TableField("ProcessType")
    private String processType;

    // DeptID: int, 部门外键 (提交人所属部门)
    @TableField("DeptID")
    private Integer deptId;

    // ApproverPositionID: int, 审批人职位外键
    @TableField("ApproverPositionID")
    private Integer approverPositionId;
}