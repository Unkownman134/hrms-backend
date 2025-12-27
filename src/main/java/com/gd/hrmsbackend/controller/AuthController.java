package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.LoginRequest;
import com.gd.hrmsbackend.model.entity.User;
import com.gd.hrmsbackend.security.JwtTokenProvider;
import com.gd.hrmsbackend.service.AuthService;
import com.gd.hrmsbackend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthService authService, UserService userService, JwtTokenProvider jwtTokenProvider) {
        this.authService = authService;
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = authService.login(request.getUsername(), request.getPassword());

        if (user != null) {
            String jwt = jwtTokenProvider.generateToken(user);
            return ResponseEntity.ok(jwt);
        } else {
            return ResponseEntity.status(401).body("用户名或密码错误。");
        }
    }

    @GetMapping("/user-details")
    public ResponseEntity<User> getUserDetails(
            @RequestHeader(value = "Authorization") String authorizationHeader) {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build();
        }

        try {
            String jwt = authorizationHeader.substring(7);

            String userIdStr = jwtTokenProvider.getUserIdFromJwt(jwt);
            Integer userId = Integer.parseInt(userIdStr);

            User user = userService.getById(userId);

            if (user != null) {
                user.setPasswordHash(null);
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.err.println("JWT 解析失败: " + e.getMessage());
            return ResponseEntity.status(403).build();
        }
    }
}