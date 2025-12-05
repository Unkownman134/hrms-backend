package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.time.YearMonth;

/**
 * 薪资计算请求体 DTO
 * 接收 JSON: {"empId": 1, "month": "2023-10"}
 */
@Data
public class SalaryCalculateRequest {

    @NotNull(message = "员工ID不能为空")
    private Integer empId;

    @NotNull(message = "月份不能为空")
    @DateTimeFormat(pattern = "yyyy-MM") // 接收 "2023-10" 这样的字符串
    private YearMonth month;
}