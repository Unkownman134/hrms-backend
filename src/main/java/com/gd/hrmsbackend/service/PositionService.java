package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.PositionMapper;
import com.gd.hrmsbackend.model.entity.Position;
import org.springframework.stereotype.Service;

/**
 * R9: 职位信息的业务逻辑层
 */
@Service
public class PositionService extends ServiceImpl<PositionMapper, Position> {

    /**
     * 根据职位名称查询职位，用于校验名称唯一性
     */
    public Position getPositionByName(String posName) {
        QueryWrapper<Position> wrapper = new QueryWrapper<>();
        wrapper.eq("PosName", posName);
        return getOne(wrapper);
    }
}