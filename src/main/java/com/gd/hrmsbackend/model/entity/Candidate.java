package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

/**
 * 候选人信息表 T_Candidate
 */
@Data
@TableName("t_candidate")
public class Candidate {

    // CandID: int, 主键, 自增 (候选人ID)
    @TableId(value = "CandID", type = IdType.AUTO)
    private Integer candId;

    // Name: varchar (姓名)
    @TableField("Name")
    private String name;

    // Phone: varchar, 唯一 (电话)
    @TableField("Phone")
    private String phone;

    @TableField("Gender")
    private String gender;

    // Email: varchar, 唯一 (邮箱)
    @TableField("Email")
    private String email;

    // ApplyPositionID: int, 外键 (申请职位ID)
    @TableField("ApplyPositionID")
    private Integer applyPositionId;

    // InterviewDate: date (面试日期)
    @TableField("InterviewDate")
    private LocalDate interviewDate;

    // Result: enum('录用', '淘汰', '待定') (面试结果)
    @TableField("Result")
    private String result;
}