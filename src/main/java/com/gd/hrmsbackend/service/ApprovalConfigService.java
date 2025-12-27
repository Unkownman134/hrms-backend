package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ApprovalConfigMapper;
import com.gd.hrmsbackend.model.entity.ApprovalConfig;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApprovalConfigService extends ServiceImpl<ApprovalConfigMapper, ApprovalConfig> {

    private final DepartmentService departmentService;
    private final PositionService positionService;

    private static final List<String> VALID_PROCESS_TYPES = List.of("请假", "报销", "出差");

    public ApprovalConfigService(DepartmentService departmentService, PositionService positionService) {
        this.departmentService = departmentService;
        this.positionService = positionService;
    }

    public ApprovalConfig getConfigByProcessTypeAndDept(String processType, Integer deptId) {
        if (processType == null || processType.isEmpty() || deptId == null) return null;

        QueryWrapper<ApprovalConfig> wrapper = new QueryWrapper<>();
        wrapper.eq("ProcessType", processType)
                .eq("DeptID", deptId);
        return getOne(wrapper);
    }

    public boolean isDeptExists(Integer deptId) {
        return departmentService.getById(deptId) != null;
    }

    public boolean isPositionExists(Integer positionId) {
        return positionService.getById(positionId) != null;
    }

    public boolean isValidProcessType(String processType) {
        return VALID_PROCESS_TYPES.contains(processType);
    }

    public List<ApprovalConfig> getAllConfigs() {
        return list();
    }
}