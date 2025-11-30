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

    // 推荐使用构造器注入 (解决了上次的警告!)
    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * P7 核心逻辑：验证用户登录
     */
    public User login(String username, String rawPassword) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("Username", username);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return null; // 用户不存在
        }

        // 密码比对
        // 🚨 提醒：我们SQL中预置的密码Hash是BCrypt算法
        if (passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            return user; // 认证成功
        } else {
            return null; // 密码错误
        }
    }
}