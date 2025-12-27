package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("t_salary_record")
public class SalaryRecord {

    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    @TableField("SalaryMonth")
    private LocalDate salaryMonth;

    @TableField("GrossPay")
    private BigDecimal grossPay;

    @TableField("TaxDeduction")
    private BigDecimal taxDeduction;

    @TableField("NetPay")
    private BigDecimal netPay;

    @TableField("PayDate")
    private LocalDate payDate;

    @TableField("EmpID")
    private Integer empId;
}