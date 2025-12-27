package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.PositionMapper;
import com.gd.hrmsbackend.model.entity.Position;
import org.springframework.stereotype.Service;

@Service
public class PositionService extends ServiceImpl<PositionMapper, Position> {

    public Position getPositionByName(String posName) {
        QueryWrapper<Position> wrapper = new QueryWrapper<>();
        wrapper.eq("PosName", posName);
        return getOne(wrapper);
    }
}