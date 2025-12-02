package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ShiftRuleMapper;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * P1/DS12: 班次规则的业务逻辑层
 * 供人事管理员管理班次规则。
 */
@Service
public class ShiftRuleService extends ServiceImpl<ShiftRuleMapper, ShiftRule> {

    /**
     * P1: 人事管理员获取所有班次规则
     */
    public List<ShiftRule> getAllShiftRules() {
        return list();
    }

    /**
     * P1: 人事管理员新增/修改班次规则 (CRUD)
     */
    public boolean saveOrUpdateShiftRule(ShiftRule shiftRule) {
        // Mybatis-Plus 的 saveOrUpdate 方法可以根据是否有主键自动判断是新增还是修改
        return saveOrUpdate(shiftRule);
    }

    /**
     * P1: 人事管理员删除班次规则
     */
    public boolean deleteShiftRule(Integer ruleId) {
        return removeById(ruleId);
    }
}