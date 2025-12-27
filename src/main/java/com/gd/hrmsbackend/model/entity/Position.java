package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_position")
public class Position {

    @TableId(value = "PosID", type = IdType.AUTO)
    private Integer posId;

    @TableField("PosName")
    private String posName;

    @TableField("PosLevel")
    private String posLevel;

    @TableField("BaseSalaryLevel")
    private Integer baseSalaryLevel;
}