package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ShiftRuleMapper;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import org.springframework.stereotype.Service;

@Service
public class ShiftRuleService extends ServiceImpl<ShiftRuleMapper, ShiftRule> {

    public ShiftRule getRuleByName(String ruleName) {
        if (ruleName == null) return null;
        QueryWrapper<ShiftRule> wrapper = new QueryWrapper<>();
        wrapper.eq("RuleName", ruleName);
        return getOne(wrapper);
    }
}