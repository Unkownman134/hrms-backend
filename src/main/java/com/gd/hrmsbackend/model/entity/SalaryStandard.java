package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * R8: 薪酬标准表 T_Salary_Standard
 * 对应数据库结构：StdID, StandardName, BasicSalary, MealAllowance, Allowances, UpdateTime
 */
@Data
@TableName("t_salary_standard")
public class SalaryStandard {

    // StdID: int, 主键, 自增 (标准ID)
    @TableId(value = "StdID", type = IdType.AUTO)
    private Integer stdId;

    // StandardName: varchar, 唯一约束 (标准名称)
    @TableField("StandardName")
    private String standardName;

    // BasicSalary: decimal (基本工资) - 必须大于 0
    @TableField("BasicSalary")
    private BigDecimal basicSalary;

    // MealAllowance: decimal (餐补)
    @TableField("MealAllowance")
    private BigDecimal mealAllowance;

    // Allowances: decimal (其他补贴总额)
    @TableField("Allowances")
    private BigDecimal allowances;

    // UpdateTime: timestamp (最后更新时间) - 数据库自动维护
    @TableField("UpdateTime")
    private LocalDateTime updateTime;
}