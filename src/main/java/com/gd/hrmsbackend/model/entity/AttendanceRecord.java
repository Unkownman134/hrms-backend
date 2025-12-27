package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@TableName("t_attendance_record")
public class AttendanceRecord {

    @TableId(value = "RecordID", type = IdType.AUTO)
    private Integer recordId;

    @TableField("EmpID")
    private Integer empId;

    @TableField("AttDate")
    private LocalDate attDate;

    @TableField("ClockInTime")
    private LocalTime clockInTime;

    @TableField("ClockOutTime")
    private LocalTime clockOutTime;

    @TableField("Status")
    private String status;

    @TableField("ShiftRuleID")
    private Integer shiftRuleId;
}