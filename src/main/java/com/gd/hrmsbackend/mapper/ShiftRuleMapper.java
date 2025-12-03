package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * R12: 班次规则表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface ShiftRuleMapper extends BaseMapper<ShiftRule> {
}