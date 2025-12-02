package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * P1/DS12: 班次规则表 T_Shift_Rule 的持久层接口
 * 负责CRUD操作，供人事管理员设置规则。
 */
@Mapper
public interface ShiftRuleMapper extends BaseMapper<ShiftRule> {
    // MyBatis-Plus 提供了基础的CRUD方法
}