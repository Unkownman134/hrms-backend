package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DS5: 原始打卡数据表 T_Attendance_Record
 * 员工经过APP打卡拿到原始打卡数据存进DS5。
 * 包含 RecordID, AttDate, ClockInTime, ClockOutTime, Status, EmpID, ShiftRuleID 属性。
 */
@Data
@TableName("T_Attendance_Record")
public class AttendanceRecord {

    // RecordID: int, 主键, 自增 (考勤记录ID)
    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    // EmpID: int, 外键 (员工外键)
    @TableField("EmpID")
    private Integer empId;

    // ShiftRuleID: int, 外键 (排班规则外键 - 用于计算)
    @TableField("ShiftRuleID")
    private Integer shiftRuleId;

    // AttDate: date, 打卡日期
    @TableField("AttDate")
    private LocalDate attDate;

    // ClockInTime: time, 上班打卡时间
    @TableField("ClockInTime")
    private LocalTime clockInTime;

    // ClockOutTime: time, 下班打卡时间
    @TableField("ClockOutTime")
    private LocalTime clockOutTime;

    // Status: varchar, 考勤状态 (如：正常/迟到/早退/请假)
    @TableField("Status")
    private String status;
}