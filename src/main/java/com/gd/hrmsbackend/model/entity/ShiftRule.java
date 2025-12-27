package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalTime;

@Data
@TableName("t_shift_rule")
public class ShiftRule {

    @TableId(value = "RuleID", type = IdType.AUTO)
    private Integer ruleId;

    @TableField("RuleName")
    private String ruleName;

    @TableField("WorkStartTime")
    private LocalTime workStartTime;

    @TableField("WorkEndTime")
    private LocalTime workEndTime;

    @TableField("LateToleranceMin")
    private Integer lateToleranceMin;
}