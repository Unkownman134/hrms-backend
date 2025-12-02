package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.SalaryStandardMapper;
import com.gd.hrmsbackend.model.entity.SalaryStandard;
import org.springframework.stereotype.Service;

/**
 * R8: 薪酬标准表的业务逻辑层
 */
@Service
public class SalaryStandardService extends ServiceImpl<SalaryStandardMapper, SalaryStandard> {

    /**
     * 根据标准名称查询薪酬标准，用于校验名称唯一性
     */
    public SalaryStandard getStandardByName(String standardName) {
        QueryWrapper<SalaryStandard> wrapper = new QueryWrapper<>();
        wrapper.eq("StandardName", standardName);
        return getOne(wrapper);
    }
}   