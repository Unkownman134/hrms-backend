package com.gd.hrmsbackend.model.dto;

import lombok.Data;

import java.time.LocalTime;
import java.time.LocalDate;

/**
 * P13: 打卡请求的DTO
 * 客户端只需要传入 EmpID，Controller 自动补充当前时间和日期。
 */
@Data
public class ClockInRequest {
    private Integer empId;

    // 允许前端传入打卡时间，但如果为空，Controller 应该使用当前时间
    private LocalTime clockTime;
}