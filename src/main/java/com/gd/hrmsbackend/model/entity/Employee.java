package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("T_Employee") // 映射到 R3
public class Employee {

    @TableId(value = "EmpID", type = IdType.AUTO)
    private Integer empId;
    @TableField("EmpName")
    private String empName;
    @TableField("Gender")
    private String gender;
    @TableField("Phone")
    private String phone;
    @TableField("Email")
    private String email;
    @TableField("JoinDate")
    private LocalDate joinDate;
    @TableField("Status")
    private String status;
    @TableField("DeptID")
    private Integer deptId;
    @TableField("PosID")
    private Integer posId;
    @TableField("ManagerID")
    private Integer managerId;
}