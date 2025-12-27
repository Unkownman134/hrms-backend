package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.EmployeeScheduleMapper;
import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class EmployeeScheduleService extends ServiceImpl<EmployeeScheduleMapper, EmployeeSchedule> {

    public EmployeeSchedule getScheduleByEmpIdAndDate(Integer empId, LocalDate date) {
        QueryWrapper<EmployeeSchedule> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("ScheduleDate", date);

        return getOne(wrapper);
    }
}