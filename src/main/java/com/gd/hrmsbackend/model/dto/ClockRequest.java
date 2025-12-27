package com.gd.hrmsbackend.model.dto;

import lombok.Data;
import java.time.LocalTime;
import jakarta.validation.constraints.NotNull;

@Data
public class ClockRequest {
    @NotNull(message = "员工ID不能为空")
    private Integer empId;

    private LocalTime clockTime;
}