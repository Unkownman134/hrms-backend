package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.time.YearMonth;

@Data
public class SalaryCalculateRequest {

    @NotNull(message = "员工ID不能为空")
    private Integer empId;

    @NotNull(message = "月份不能为空")
    @DateTimeFormat(pattern = "yyyy-MM")
    private YearMonth month;
}