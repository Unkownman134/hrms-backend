package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

/**
 * 员工录用记录表 T_Hiring_Record
 */
@Data
@TableName("t_hiring_record")
public class HiringRecord {

    // RecordID: int, 主键, 自增
    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    // CandID: int, 外键
    @TableField("CandID")
    private Integer candId;

    // HireDate: date (录用日期)
    @TableField("HireDate")
    private LocalDate hireDate;
}