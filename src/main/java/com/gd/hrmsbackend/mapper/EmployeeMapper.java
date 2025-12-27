package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}