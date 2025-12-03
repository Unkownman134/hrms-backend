package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import java.time.LocalTime;
import jakarta.validation.constraints.NotNull;

/**
 * P13: 打卡请求的DTO
 */
@Data
public class ClockRequest {
    @NotNull(message = "员工ID不能为空")
    private Integer empId;

    // 允许前端传入打卡时间，如果为空，Controller 应该使用当前时间
    private LocalTime clockTime;
}