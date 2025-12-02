package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * R7: 部门信息表 T_Department
 * 对应数据库结构：DeptID, DeptName, DeptDesc
 */
@Data
@TableName("t_department") // 对应数据库表名
public class Department {

    // DeptID: int, 主键, 自增 (部门编号)
    @TableId(value = "DeptID", type = IdType.AUTO)
    private Integer deptId;

    // DeptName: varchar, 唯一约束 (部门名称)
    @TableField("DeptName")
    private String deptName;

    // DeptDesc: varchar (部门描述)
    @TableField("DeptDesc")
    private String deptDesc;
}