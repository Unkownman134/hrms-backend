package com.gd.hrmsbackend.model.dto; // 假设放在 dto 包下

import lombok.Data;

/**
 * 用于接收面试结果的请求体
 */
@Data
public class ResultRequest {
    private String result;
}