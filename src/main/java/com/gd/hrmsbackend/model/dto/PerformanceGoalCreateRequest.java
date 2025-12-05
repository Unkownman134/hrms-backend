package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate; // 引入日期类型

/**
 * R18-1: 创建绩效目标的请求体
 */
@Data
public class PerformanceGoalCreateRequest {

    @NotNull(message = "员工ID不能为空")
    private Integer empId;

    @NotNull(message = "评估开始时间不能为空")
    private LocalDate startDate;

    @NotNull(message = "评估结束时间不能为空")
    private LocalDate endDate;

    @NotNull(message = "目标分数不能为空")
    @DecimalMin(value = "0.00", message = "目标分数不能小于0")
    private BigDecimal goalScore;
}