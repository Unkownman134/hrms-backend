package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * R7: 部门表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
    // MyBatis-Plus 已经提供了基本的 CRUD 方法
}