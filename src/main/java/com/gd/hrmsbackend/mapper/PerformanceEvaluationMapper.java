package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.PerformanceEvaluation;
import org.apache.ibatis.annotations.Mapper;

/**
 * R18-2: 绩效评估结果的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface PerformanceEvaluationMapper extends BaseMapper<PerformanceEvaluation> {
    // 基础 CRUD 由 BaseMapper 提供
}