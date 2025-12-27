package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gd.hrmsbackend.mapper.UserMapper;
import com.gd.hrmsbackend.model.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public User login(String username, String rawPassword) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("Username", username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return null;
        }

        if (passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            return user;
        } else {
            return null;
        }
    }
}