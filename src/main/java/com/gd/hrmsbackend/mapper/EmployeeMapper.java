package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * R10: 员工信息表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}