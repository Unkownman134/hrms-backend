package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.UserMapper;
import com.gd.hrmsbackend.model.entity.User;
import org.springframework.stereotype.Service;

/**
 * R11: 系统用户表的业务逻辑层
 */
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    /**
     * 根据登录名查询用户，用于校验唯一性
     */
    public User getUserByUsername(String username) {
        if (username == null) return null;
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("Username", username);
        return getOne(wrapper);
    }

    /**
     * 根据员工ID查询用户，用于校验 1:1 关系
     */
    public User getUserByEmpId(Integer empId) {
        if (empId == null) return null;
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId);
        return getOne(wrapper);
    }
}