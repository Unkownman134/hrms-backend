package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.UserMapper;
import com.gd.hrmsbackend.model.entity.User;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    public User getUserByUsername(String username) {
        if (username == null) return null;
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("Username", username);
        return getOne(wrapper);
    }

    public User getUserByEmpId(Integer empId) {
        if (empId == null) return null;
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId);
        return getOne(wrapper);
    }
}