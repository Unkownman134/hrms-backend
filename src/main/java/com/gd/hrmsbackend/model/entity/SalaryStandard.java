package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_salary_standard")
public class SalaryStandard {

    @TableId(value = "StdID", type = IdType.AUTO)
    private Integer stdId;

    @TableField("StandardName")
    private String standardName;

    @TableField("BasicSalary")
    private BigDecimal basicSalary;

    @TableField("MealAllowance")
    private BigDecimal mealAllowance;

    @TableField("Allowances")
    private BigDecimal allowances;

    @TableField("UpdateTime")
    private LocalDateTime updateTime;
}