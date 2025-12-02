package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

/**
 * R6: 员工排班表 T_Employee_Schedule
 * 对应数据库结构：ScheduleID, ScheduleDate, EmpID, ShiftRuleID
 */
@Data
@TableName("T_Employee_Schedule")
public class EmployeeSchedule {

    // ScheduleID: int, 主键, 自增 (排班记录ID)
    @TableId(value = "ScheduleID", type = IdType.AUTO)
    private Integer scheduleId;

    // EmpID: int, 外键 (员工外键)
    @TableField("EmpID")
    private Integer empId;

    // ShiftRuleID: int, 外键 (班次规则外键)
    @TableField("ShiftRuleID")
    private Integer shiftRuleId;

    // ScheduleDate: date, 排班日期
    @TableField("ScheduleDate")
    private LocalDate scheduleDate;
}