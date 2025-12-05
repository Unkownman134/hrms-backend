package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.PerformanceEvaluationCreateRequest;
import com.gd.hrmsbackend.model.entity.PerformanceEvaluation;
import com.gd.hrmsbackend.service.PerformanceEvaluationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * R18-2: 绩效评估结果管理接口
 */
@RestController
@RequestMapping("/api/performance/evaluations")
public class PerformanceEvaluationController {

    private final PerformanceEvaluationService evaluationService;

    public PerformanceEvaluationController(PerformanceEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    // --- 1. 创建绩效评估结果 (POST) ---
    @PostMapping
    public ResponseEntity<?> createEvaluation(@Valid @RequestBody PerformanceEvaluationCreateRequest request) {
        try {
            PerformanceEvaluation newEvaluation = evaluationService.createEvaluation(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(newEvaluation);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("提交绩效评估失败: " + e.getMessage());
        }
    }

    // --- 2. 根据目标ID查询结果 (GET /goal/{goalId}) ---
    @GetMapping("/goal/{goalId}")
    public ResponseEntity<PerformanceEvaluation> getEvaluationByGoalId(@PathVariable Integer goalId) {
        PerformanceEvaluation evaluation = evaluationService.getEvaluationByGoalId(goalId);
        if (evaluation == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(evaluation);
    }

    // --- 3. 查询评估人完成的所有结果 (GET /manager/{managerId}) ---
    @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<PerformanceEvaluation>> getEvaluationsByManagerId(@PathVariable Integer managerId) {
        List<PerformanceEvaluation> evaluations = evaluationService.getEvaluationsByManagerId(managerId);
        return ResponseEntity.ok(evaluations);
    }
}