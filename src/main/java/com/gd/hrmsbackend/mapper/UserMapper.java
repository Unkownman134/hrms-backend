package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * R11: 系统用户表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}