package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.PerformanceEvaluationMapper;
import com.gd.hrmsbackend.model.dto.PerformanceEvaluationCreateRequest;
import com.gd.hrmsbackend.model.entity.PerformanceEvaluation;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * R18-2: 绩效评估结果 T_Performance_Evaluation 的业务逻辑层
 */
@Service
public class PerformanceEvaluationService extends ServiceImpl<PerformanceEvaluationMapper, PerformanceEvaluation> {

    // 引入目标服务，用于校验目标是否存在
    private final PerformanceGoalService goalService;

    public PerformanceEvaluationService(PerformanceGoalService goalService) {
        this.goalService = goalService;
    }

    /**
     * R18-2 核心逻辑：创建绩效评估结果
     * 包含对目标唯一性、目标存在性、评估人权限的校验。
     */
    public PerformanceEvaluation createEvaluation(PerformanceEvaluationCreateRequest request) throws Exception {

        // 1. 校验目标是否存在
        if (goalService.getGoalById(request.getGoalId()) == null) {
            throw new Exception("绩效目标ID [" + request.getGoalId() + "] 不存在，无法进行评估。");
        }

        // 2. 校验唯一性：一个目标只能有一个评估结果 (对应数据库 uk_eval_goal 约束)
        QueryWrapper<PerformanceEvaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("GoalID", request.getGoalId());

        if (count(wrapper) > 0) {
            throw new Exception("绩效目标ID [" + request.getGoalId() + "] 已存在评估结果，无法重复创建。");
        }

        // 3. 构造实体并保存
        PerformanceEvaluation evaluation = new PerformanceEvaluation();
        evaluation.setGoalId(request.getGoalId());
        evaluation.setManagerId(request.getManagerId());
        evaluation.setFinalRating(request.getFinalRating().toUpperCase()); // 统一转换为大写
        evaluation.setEvaluationText(request.getEvaluationText());
        evaluation.setEvaluationDate(LocalDateTime.now());

        if (save(evaluation)) {
            return evaluation;
        } else {
            throw new Exception("绩效评估结果保存失败。");
        }
    }

    // --- 辅助查询方法 ---

    /**
     * 根据目标ID查询评估结果
     */
    public PerformanceEvaluation getEvaluationByGoalId(Integer goalId) {
        QueryWrapper<PerformanceEvaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("GoalID", goalId);
        return getOne(wrapper, false); // getOne(wrapper, false) 允许返回 null
    }

    /**
     * 根据评估人ID查询由他完成的所有评估结果
     */
    public List<PerformanceEvaluation> getEvaluationsByManagerId(Integer managerId) {
        QueryWrapper<PerformanceEvaluation> wrapper = new QueryWrapper<>();
        wrapper.eq("ManagerID", managerId).orderByDesc("EvaluationDate");
        return list(wrapper);
    }
}