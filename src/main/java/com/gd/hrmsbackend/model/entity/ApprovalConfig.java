package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_approval_config")
public class ApprovalConfig {

    @TableId(value = "ConfigID", type = IdType.AUTO)
    private Integer configId;

    @TableField("ProcessType")
    private String processType;

    @TableField("DeptID")
    private Integer deptId;

    @TableField("ApproverPositionID")
    private Integer approverPositionId;
}