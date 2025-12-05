package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.PerformanceGoal;
import org.apache.ibatis.annotations.Mapper;

/**
 * R18-1: 绩效目标的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface PerformanceGoalMapper extends BaseMapper<PerformanceGoal> {
    // 基础 CRUD 由 BaseMapper 提供
}