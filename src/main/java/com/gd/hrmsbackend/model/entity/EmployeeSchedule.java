package com.gd.hrmsbackend.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("T_Employee_Schedule")
public class EmployeeSchedule {

    @TableId(value = "ScheduleID", type = IdType.AUTO)
    private Integer scheduleId;

    @TableField("EmpID")
    private Integer empId;

    @TableField("ShiftRuleID")
    private Integer shiftRuleId;

    @TableField("ScheduleDate")
    private LocalDate scheduleDate;
}