package com.gd.hrmsbackend.model.dto;

import lombok.Data;

// P7 登录接口的请求体
@Data
public class LoginRequest {
    private String username;
    private String password;
}