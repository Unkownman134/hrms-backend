package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.Position;
import org.apache.ibatis.annotations.Mapper;

/**
 * R9: 职位表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface PositionMapper extends BaseMapper<Position> {
    // MyBatis-Plus 提供了基本的 CRUD 方法
}