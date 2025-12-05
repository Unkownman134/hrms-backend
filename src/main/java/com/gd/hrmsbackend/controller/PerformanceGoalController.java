package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.PerformanceGoalCreateRequest;
import com.gd.hrmsbackend.model.entity.PerformanceGoal;
import com.gd.hrmsbackend.service.PerformanceGoalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * R18-1: 绩效目标管理接口
 */
@RestController
@RequestMapping("/api/performance/goals")
public class PerformanceGoalController {

    private final PerformanceGoalService goalService;

    public PerformanceGoalController(PerformanceGoalService goalService) {
        this.goalService = goalService;
    }

    // --- 1. 创建绩效目标 (POST) ---
    @PostMapping
    public ResponseEntity<?> createGoal(@Valid @RequestBody PerformanceGoalCreateRequest request) {
        try {
            PerformanceGoal newGoal = goalService.createGoal(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(newGoal);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("创建绩效目标失败: " + e.getMessage());
        }
    }

    // --- 2. 查询单个目标 (GET /{id}) ---
    @GetMapping("/{goalId}")
    public ResponseEntity<PerformanceGoal> getGoalById(@PathVariable Integer goalId) {
        PerformanceGoal goal = goalService.getGoalById(goalId);
        if (goal == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(goal);
    }

    // --- 3. 查询员工所有目标 (GET /employee/{empId}) ---
    @GetMapping("/employee/{empId}")
    public ResponseEntity<List<PerformanceGoal>> getGoalsByEmpId(@PathVariable Integer empId) {
        List<PerformanceGoal> goals = goalService.getGoalsByEmpId(empId);
        return ResponseEntity.ok(goals);
    }
}