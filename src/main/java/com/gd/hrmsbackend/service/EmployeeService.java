package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.EmployeeMapper;
import com.gd.hrmsbackend.model.entity.Employee;
import org.springframework.stereotype.Service;

/**
 * R10: 员工信息表的业务逻辑层
 */
@Service
public class EmployeeService extends ServiceImpl<EmployeeMapper, Employee> {

    /**
     * 根据手机号查询员工，用于校验唯一性
     */
    public Employee getEmployeeByPhone(String phone) {
        if (phone == null) return null;
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("Phone", phone);
        return getOne(wrapper);
    }

    /**
     * 根据邮箱查询员工，用于校验唯一性
     */
    public Employee getEmployeeByEmail(String email) {
        if (email == null) return null;
        QueryWrapper<Employee> wrapper = new QueryWrapper<>();
        wrapper.eq("Email", email);
        return getOne(wrapper);
    }
}