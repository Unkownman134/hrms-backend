package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * R11: 系统登录用户账号信息表 T_User
 * 对应数据库结构：UserID, Username, PasswordHash, RoleID, EmpID
 */
@Data
@TableName("t_user")
public class User {

    // UserID: int, 主键, 自增 (用户ID)
    @TableId(value = "UserID", type = IdType.AUTO)
    private Integer userId;

    // Username: varchar, 唯一 (登录名)
    @TableField("Username")
    private String username;

    // PasswordHash: varchar (加密密码) - 存储哈希值
    @TableField("PasswordHash")
    private String passwordHash;

    // ⚠️ 辅助字段：用于接收客户端传入的明文密码，不存入数据库
    @TableField(exist = false)
    private String rawPassword;

    // RoleID: int (角色ID) - 权限管理
    @TableField("RoleID")
    private Integer roleId;

    // EmpID: int, 外键, 唯一 (关联员工)
    @TableField("EmpID")
    private Integer empId;
}