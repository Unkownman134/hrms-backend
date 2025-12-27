package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_department")
public class Department {

    @TableId(value = "DeptID", type = IdType.AUTO)
    private Integer deptId;

    @TableField("DeptName")
    private String deptName;

    @TableField("DeptDesc")
    private String deptDesc;
}