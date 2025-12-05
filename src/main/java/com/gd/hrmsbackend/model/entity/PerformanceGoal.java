package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate; // 引入日期类型

/**
 * R18-1: 绩效目标 T_Performance_Goal
 * 对应数据库结构：GoalID, EmpID, StartDate, EndDate, GoalScore
 */
@Data
@TableName("t_performance_goal")
public class PerformanceGoal {

    @TableId(value = "GoalID", type = IdType.AUTO)
    private Integer goalId;

    @TableField("EmpID")
    private Integer empId;

    @TableField("StartDate")
    private LocalDate startDate; // 评估开始时间

    @TableField("EndDate")
    private LocalDate endDate; // 评估结束时间

    @TableField("GoalScore")
    private BigDecimal goalScore; // 目标分数
}