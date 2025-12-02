package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * R6: 员工排班表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface EmployeeScheduleMapper extends BaseMapper<EmployeeSchedule> {
    // MyBatis-Plus 已经提供了基本的 CRUD 方法
}