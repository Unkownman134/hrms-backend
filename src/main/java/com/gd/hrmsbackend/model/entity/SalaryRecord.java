package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 💰 薪酬记录表 T_Salary_Record
 * 每一个月的工资条就是它啦！
 */
@Data
@TableName("t_salary_record")
public class SalaryRecord {

    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    // 发放月份 (记录为该月1号，如 2023-10-01)
    @TableField("SalaryMonth")
    private LocalDate salaryMonth;

    // 应发总额 (基本工资 + 补贴 + 绩效 - 考勤扣款)
    @TableField("GrossPay")
    private BigDecimal grossPay;

    // 扣税额
    @TableField("TaxDeduction")
    private BigDecimal taxDeduction;

    // 实发净额 (GrossPay - TaxDeduction)
    @TableField("NetPay")
    private BigDecimal netPay;

    // 发放日期 (实际点击计算/发放的那一天)
    @TableField("PayDate")
    private LocalDate payDate;

    // 员工外键
    @TableField("EmpID")
    private Integer empId;
}