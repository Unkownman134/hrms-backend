package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.SalaryStandardMapper;
import com.gd.hrmsbackend.model.entity.SalaryStandard;
import org.springframework.stereotype.Service;

@Service
public class SalaryStandardService extends ServiceImpl<SalaryStandardMapper, SalaryStandard> {

    public SalaryStandard getStandardByName(String standardName) {
        QueryWrapper<SalaryStandard> wrapper = new QueryWrapper<>();
        wrapper.eq("StandardName", standardName);
        return getOne(wrapper);
    }
}   