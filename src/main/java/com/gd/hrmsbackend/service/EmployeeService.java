package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.EmployeeMapper;
import com.gd.hrmsbackend.model.entity.Employee;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {

    public Employee getEmployeeByPhone(String phone) {
        if (phone == null) return null;
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("Phone", phone);
        return getOne(wrapper);
    }

    public Employee getEmployeeByEmail(String email) {
        if (email == null) return null;
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("Email", email);
        return getOne(wrapper);
    }

    public List<Employee> findEmployeesByPositionId(Integer positionId) {
        if (positionId == null) {
            return Collections.emptyList();
        }

        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("PosID", positionId);

        return list(wrapper);
    }
}