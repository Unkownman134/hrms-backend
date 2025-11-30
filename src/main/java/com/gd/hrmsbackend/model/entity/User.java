package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("T_User") // 映射到 R4
public class User {

    @TableId(value = "UserID", type = IdType.AUTO)
    private Integer userId;

    @TableField("Username")
    private String username;

    @TableField("PasswordHash")
    private String passwordHash; // 敏感信息，通常不应该返回给前端

    @TableField("RoleID")
    private Integer roleId;

    @TableField("EmpID")
    private Integer empId;
}