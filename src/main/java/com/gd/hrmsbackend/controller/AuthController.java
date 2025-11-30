package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.LoginRequest;
import com.gd.hrmsbackend.model.entity.User;
import com.gd.hrmsbackend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // 推荐使用构造器注入 (解决了上次的警告!)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/login
     * 处理用户登录请求 (P7)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // 核心逻辑：调用 Service 进行认证
        User user = authService.login(request.getUsername(), request.getPassword());

        if (user != null) {
            // 登录成功：返回用户信息 (注意脱敏：不返回密码Hash！)
            user.setPasswordHash(null);
            // 实际应用会返回一个 JWT Token
            return ResponseEntity.ok(user);
        } else {
            // 登录失败
            return ResponseEntity.status(401).body("用户名或密码错误");
        }
    }
}