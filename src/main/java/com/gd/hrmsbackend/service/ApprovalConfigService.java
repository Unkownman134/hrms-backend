package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ApprovalConfigMapper;
import com.gd.hrmsbackend.model.entity.ApprovalConfig;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * R14: 审批流程配置的业务逻辑层 (部门级)
 */
@Service
public class ApprovalConfigService extends ServiceImpl<ApprovalConfigMapper, ApprovalConfig> {

    // 假设存在 DepartmentService 和 PositionService 用于校验外键
    private final DepartmentService departmentService;
    private final PositionService positionService;

    // 定义常量，用于数据库 CHECK 约束的流程类型
    private static final List<String> VALID_PROCESS_TYPES = List.of("请假", "报销", "出差");

    public ApprovalConfigService(DepartmentService departmentService, PositionService positionService) {
        this.departmentService = departmentService;
        this.positionService = positionService;
    }

    /**
     * 根据流程类型和部门ID查询配置，用于校验联合唯一性
     */
    public ApprovalConfig getConfigByProcessTypeAndDept(String processType, Integer deptId) {
        if (processType == null || processType.isEmpty() || deptId == null) return null;

        QueryWrapper<ApprovalConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("ProcessType", processType)
                .eq("DeptID", deptId);
        return getOne(wrapper);
    }

    /**
     * 校验部门ID是否存在 (假设 T_Department 表有 DeptID)
     */
    public boolean isDeptExists(Integer deptId) {
        // 实际中调用 departmentService.getById(deptId) != null
        return departmentService.getById(deptId) != null;
    }

    /**
     * 校验审批职位ID是否存在 (假设 T_Position 表有 PositionID)
     */
    public boolean isPositionExists(Integer positionId) {
        // 实际中调用 positionService.getById(positionId) != null
        return positionService.getById(positionId) != null;
    }

    /**
     * 校验流程类型是否在 CHECK 约束范围内
     */
    public boolean isValidProcessType(String processType) {
        return VALID_PROCESS_TYPES.contains(processType);
    }

    /**
     * 查询所有配置
     */
    public List<ApprovalConfig> getAllConfigs() {
        return list();
    }
}