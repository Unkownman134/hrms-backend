package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalTime;

/**
 * DS12: 班次规则表 T_Shift_Rule
 * 对应用户提供的实际数据库结构：RuleID, RuleName, WorkStartTime, WorkEndTime, LateToleranceMin。
 * 人事管理员能设置DS12。
 */
@Data
@TableName("T_Shift_Rule")
public class ShiftRule {

    // RuleID: int, 主键, 自增 (班次规则ID)
    @TableId(value = "RuleID", type = IdType.AUTO)
    private Integer ruleId;

    // RuleName: varchar, 规则名称
    @TableField("RuleName")
    private String ruleName;

    // WorkStartTime: time, 标准上班时间
    @TableField("WorkStartTime")
    private LocalTime workStartTime;

    // WorkEndTime: time, 标准下班时间
    @TableField("WorkEndTime")
    private LocalTime workEndTime;

    // LateToleranceMin: int, 迟到容忍分钟数
    @TableField("LateToleranceMin")
    private Integer lateToleranceMin;
}