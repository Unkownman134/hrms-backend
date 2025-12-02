package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.EmployeeScheduleMapper;
import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * P1/R6: 员工排班的业务逻辑层
 * 提供查询员工当日排班的方法，供考勤服务使用。
 */
@Service
public class EmployeeScheduleService extends ServiceImpl<EmployeeScheduleMapper, EmployeeSchedule> {

    /**
     * P1: 查询员工某一天的排班记录
     * 用于在员工打卡时，确定其应遵守的 ShiftRuleID。
     */
    public EmployeeSchedule getScheduleByEmpIdAndDate(Integer empId, LocalDate date) {
        QueryWrapper<EmployeeSchedule> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("ScheduleDate", date);

        // 数据库有 UNIQUE (EmpID, ScheduleDate) 约束
        return getOne(wrapper);
    }
}