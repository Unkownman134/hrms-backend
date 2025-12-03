package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * R13: 员工每日的打卡和考勤结果表 T_Attendance_Record
 */
@Data
@TableName("t_attendance_record")
public class AttendanceRecord {

    // RecordID: int, 主键, 自增 (考勤记录ID)
    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    // EmpID: int, 外键 (员工外键)
    @TableField("EmpID")
    private Integer empId;

    // AttDate: date (打卡日期)
    @TableField("AttDate")
    private LocalDate attDate;

    // ClockInTime: time (上班打卡时间)
    @TableField("ClockInTime")
    private LocalTime clockInTime;

    // ClockOutTime: time (下班打卡时间)
    @TableField("ClockOutTime")
    private LocalTime clockOutTime;

    // Status: varchar (考勤状态) - 正常, 迟到, 早退, 缺勤, 请假, 加班, 未计算
    @TableField("Status")
    private String status;

    // ShiftRuleID: int, 外键 (排班规则外键)
    @TableField("ShiftRuleID")
    private Integer shiftRuleId;
}