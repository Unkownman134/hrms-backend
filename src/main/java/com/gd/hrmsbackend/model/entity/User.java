package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("t_user")
public class User {

    @TableId(value = "UserID", type = IdType.AUTO)
    private Integer userId;

    @TableField("Username")
    private String username;

    @TableField("PasswordHash")
    private String passwordHash;

    @TableField(exist = false)
    private String rawPassword;

    @TableField("RoleID")
    private Integer roleId;

    @TableField("EmpID")
    private Integer empId;
}