package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.PerformanceGoalMapper;
import com.gd.hrmsbackend.model.dto.PerformanceGoalCreateRequest;
import com.gd.hrmsbackend.model.entity.PerformanceGoal;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * R18-1: 绩效目标 T_Performance_Goal 的业务逻辑层
 */
@Service
public class PerformanceGoalService extends ServiceImpl<PerformanceGoalMapper, PerformanceGoal> {

    /**
     * R18-1 核心逻辑：创建绩效目标
     * 包含对周期日期重叠的校验。
     */
    public PerformanceGoal createGoal(PerformanceGoalCreateRequest request) throws Exception {

        // 1. 业务校验：开始日期不能晚于结束日期
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new Exception("绩效目标的开始日期不能晚于结束日期。");
        }

        // 2. 日期重叠校验：同一员工不能有时间重叠的绩效目标 (核心逻辑)
        QueryWrapper<PerformanceGoal> conflictCheckWrapper = new QueryWrapper<>();
        conflictCheckWrapper
                .eq("EmpID", request.getEmpId())
                // 检查日期重叠：现有记录的 StartDate <= 新目标的 EndDate
                .le("StartDate", request.getEndDate())
                // 检查日期重叠：现有记录的 EndDate >= 新目标的 StartDate
                .ge("EndDate", request.getStartDate());

        if (count(conflictCheckWrapper) > 0) {
            throw new Exception("员工ID [" + request.getEmpId() + "] 提交的绩效目标日期与其他现有目标日期范围重叠，请修正。");
        }

        // 3. 构造实体并保存
        PerformanceGoal goal = new PerformanceGoal();
        goal.setEmpId(request.getEmpId());
        goal.setStartDate(request.getStartDate());
        goal.setEndDate(request.getEndDate());
        goal.setGoalScore(request.getGoalScore());

        if (save(goal)) {
            return goal;
        } else {
            throw new Exception("绩效目标保存失败。");
        }
    }

    // --- 辅助查询方法 (已更新为基于日期排序) ---

    public List<PerformanceGoal> getGoalsByEmpId(Integer empId) {
        QueryWrapper<PerformanceGoal> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId).orderByDesc("StartDate"); // 按开始日期倒序
        return list(wrapper);
    }

    public PerformanceGoal getGoalById(Integer goalId) {
        return getById(goalId);
    }
}