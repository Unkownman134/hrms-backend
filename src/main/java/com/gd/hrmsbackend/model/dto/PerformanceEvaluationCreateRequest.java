package com.gd.hrmsbackend.model.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * R18-2: 创建绩效评估结果的请求体
 */
@Data
public class PerformanceEvaluationCreateRequest {

    @NotNull(message = "绩效目标ID不能为空")
    private Integer goalId;

    @NotNull(message = "评估人ID不能为空")
    private Integer managerId;

    @NotBlank(message = "最终等级不能为空")
    @Pattern(regexp = "^[A-D]$", message = "最终等级必须是A, B, C, D之一") // 强制校验等级
    private String finalRating;

    @NotBlank(message = "评估文本不能为空")
    private String evaluationText;
}