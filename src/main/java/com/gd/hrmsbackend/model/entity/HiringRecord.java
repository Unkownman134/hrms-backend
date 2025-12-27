package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("t_hiring_record")
public class HiringRecord {

    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    @TableField("CandID")
    private Integer candId;

    @TableField("HireDate")
    private LocalDate hireDate;
}