package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

/**
 * R10: 员工基本档案信息表 T_Employee
 */
@Data
@TableName("t_employee")
public class Employee {

    // EmpID: int, 主键, 自增 (员工ID)
    @TableId(value = "EmpID", type = IdType.AUTO)
    private Integer empId;

    // EmpName: varchar (员工姓名)
    @TableField("EmpName")
    private String empName;

    // Gender: enum('男','女') (性别)
    @TableField("Gender")
    private String gender;

    // Phone: varchar, 唯一 (联系电话)
    @TableField("Phone")
    private String phone;

    // Email: varchar, 唯一 (邮箱)
    @TableField("Email")
    private String email;

    // JoinDate: date (入职日期)
    @TableField("JoinDate")
    private LocalDate joinDate;

    // Status: varchar (在职状态) - '在职', '离职', '休假'
    @TableField("Status")
    private String status;

    // DeptID: int, 外键 (所属部门)
    @TableField("DeptID")
    private Integer deptId;

    // PosID: int, 外键 (所属职位)
    @TableField("PosID")
    private Integer posId;

    // ManagerID: int, 外键 (上级经理ID) - 自引用
    @TableField("ManagerID")
    private Integer managerId;
}