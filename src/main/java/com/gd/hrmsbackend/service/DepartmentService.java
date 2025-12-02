package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.DepartmentMapper;
import com.gd.hrmsbackend.model.entity.Department;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * R7: 部门信息表的业务逻辑层
 */
@Service
public class DepartmentService extends ServiceImpl<DepartmentMapper, Department> {

    /**
     * 根据部门名称查询部门，用于校验部门名称的唯一性
     */
    public Department getDepartmentByName(String deptName) {
        QueryWrapper<Department> wrapper = new QueryWrapper<>();
        wrapper.eq("DeptName", deptName);
        return getOne(wrapper);
    }
}