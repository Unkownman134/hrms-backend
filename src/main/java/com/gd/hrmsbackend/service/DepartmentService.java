package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.DepartmentMapper;
import com.gd.hrmsbackend.model.entity.Department;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService extends ServiceImpl<DepartmentMapper, Department> {

    public Department getDepartmentByName(String deptName) {
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("DeptName", deptName);
        return getOne(wrapper);
    }
}