package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ShiftRuleMapper;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import org.springframework.stereotype.Service;

/**
 * R12: 班次规则的业务逻辑层
 */
@Service
public class ShiftRuleService extends ServiceImpl<ShiftRuleMapper, ShiftRule> {

    /**
     * 根据规则名称查询班次规则，用于校验名称唯一性
     */
    public ShiftRule getRuleByName(String ruleName) {
        if (ruleName == null) return null;
        QueryWrapper<ShiftRule> wrapper = new QueryWrapper<>();
        wrapper.eq("RuleName", ruleName);
        return getOne(wrapper);
    }
}