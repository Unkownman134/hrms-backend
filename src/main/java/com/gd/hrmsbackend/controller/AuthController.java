package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.LoginRequest;
import com.gd.hrmsbackend.model.entity.User;
import com.gd.hrmsbackend.security.JwtTokenProvider; // 🌟 导入 JWT 工具类
import com.gd.hrmsbackend.service.AuthService;
import com.gd.hrmsbackend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider; // 🌟 关键修正：新增 JWT 依赖

    // 推荐使用构造器注入
    public AuthController(AuthService authService, UserService userService, JwtTokenProvider jwtTokenProvider) { // 🌟 构造器新增 JWT
        this.authService = authService;
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider; // 🌟 赋值
    }

    /**
     * POST /api/auth/login
     * 处理用户登录请求 (P7)
     * 🌟 修正：登录成功后返回 JWT Token 字符串
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = authService.login(request.getUsername(), request.getPassword());

        if (user != null) {
            // 🌟 关键修正：登录成功后，生成 JWT Token
            String jwt = jwtTokenProvider.generateToken(user);
            // 直接返回 Token 字符串
            return ResponseEntity.ok(jwt);
        } else {
            return ResponseEntity.status(401).body("用户名或密码错误。");
        }
    }

    // ----------------------------------------------------
    // 🌟 新增：客户端调用的用户基础信息查询接口 (通过 JWT 解析)
    // ----------------------------------------------------
    /**
     * GET /api/auth/user-details
     * 客户端通过 Token 获取用户基础信息
     * 🌟 修正：通过解析 Authorization Header 中的 JWT 来获取用户 ID
     *
     * @param authorizationHeader 接收 Authorization: Bearer <JWT>
     */
    @GetMapping("/user-details")
    public ResponseEntity<User> getUserDetails(
            @RequestHeader(value = "Authorization") String authorizationHeader) {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build(); // 缺少 Token
        }

        try {
            // 1. 从 Header 中提取 JWT 字符串
            String jwt = authorizationHeader.substring(7);

            // 2. 验证并解析 Token，获取用户 ID
            String userIdStr = jwtTokenProvider.getUserIdFromJwt(jwt);
            Integer userId = Integer.parseInt(userIdStr);

            // 3. 查找用户
            User user = userService.getById(userId);

            if (user != null) {
                user.setPasswordHash(null); // 脱敏
                // 🌟 注意：我们在 JWT 里已经包含了 roleId 和 empId，
                // 但为了让客户端逻辑不变，这里仍返回完整的 User 对象。
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.notFound().build(); // 用户不存在
            }
        } catch (Exception e) {
            // Token 过期、签名错误等问题
            System.err.println("JWT 解析失败: " + e.getMessage());
            return ResponseEntity.status(403).build(); // Token 无效或过期
        }
    }
}