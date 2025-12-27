package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("t_candidate")
public class Candidate {

    @TableId(value = "CandID", type = IdType.AUTO)
    private Integer candId;

    @TableField("Name")
    private String name;

    @TableField("Phone")
    private String phone;

    @TableField("Gender")
    private String gender;

    @TableField("Email")
    private String email;

    @TableField("ApplyPositionID")
    private Integer applyPositionId;

    @TableField("InterviewDate")
    private LocalDate interviewDate;

    @TableField("Result")
    private String result;
}