package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.ApprovalConfig;
import com.gd.hrmsbackend.service.ApprovalConfigService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * R14: 审批流程配置接口 (部门级/职位级)
 * 管理 (ProcessType, DeptID) 与 ApproverPositionID 的映射关系。
 */
@RestController
@RequestMapping("/api/approval-configs")
public class ApprovalConfigController {

    private final ApprovalConfigService configService;

    public ApprovalConfigController(ApprovalConfigService configService) {
        this.configService = configService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validateConfig(ApprovalConfig config) {
        if (config.getProcessType() == null || config.getProcessType().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("流程类型 ProcessType 不能为空。");
        }
        if (config.getDeptId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("部门ID DeptID 不能为空。");
        }
        if (config.getApproverPositionId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("审批职位ID ApproverPositionID 不能为空。");
        }

        // 1. 校验流程类型是否合法
        if (!configService.isValidProcessType(config.getProcessType())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("流程类型 [" + config.getProcessType() + "] 无效，必须是: 请假, 报销, 或 出差。");
        }

        // 2. 校验 DeptID 外键
        if (!configService.isDeptExists(config.getDeptId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("部门ID [" + config.getDeptId() + "] 不存在！");
        }

        // 3. 校验 ApproverPositionID 外键
        if (!configService.isPositionExists(config.getApproverPositionId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("审批职位ID [" + config.getApproverPositionId() + "] 不存在！");
        }

        return null;
    }

    // --- 1. 新增配置 (POST) ---
    @PostMapping
    public ResponseEntity<String> createConfig(@RequestBody ApprovalConfig config) {
        if (config.getConfigId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增配置时 ConfigID 必须为空。");
        }

        ResponseEntity<String> validationResult = validateConfig(config);
        if (validationResult != null) return validationResult;

        // 校验 (ProcessType, DeptID) 联合唯一性
        ApprovalConfig conflict = configService.getConfigByProcessTypeAndDept(config.getProcessType(), config.getDeptId());
        if (conflict != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("部门 [" + config.getDeptId() + "] 的 [" + config.getProcessType() + "] 流程配置已存在！");
        }

        try {
            if (configService.save(config)) {
                return ResponseEntity.status(HttpStatus.CREATED).body("审批配置新增成功！ConfigID: " + config.getConfigId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("审批配置新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("审批配置新增失败: " + e.getMessage());
        }
    }

    // --- 2. 查询所有配置 (GET) ---
    @GetMapping
    public ResponseEntity<List<ApprovalConfig>> getAllConfigs() {
        List<ApprovalConfig> configs = configService.getAllConfigs();
        return ResponseEntity.ok(configs);
    }

    // --- 3. 查询单个配置 (GET /{id}) ---
    @GetMapping("/{configId}")
    public ResponseEntity<ApprovalConfig> getConfigById(@PathVariable Integer configId) {
        ApprovalConfig config = configService.getById(configId);
        if (config == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(config);
    }

    // --- 4. 修改配置 (PUT) ---
    @PutMapping("/{configId}")
    public ResponseEntity<String> updateConfig(@PathVariable Integer configId, @RequestBody ApprovalConfig configDetails) {
        configDetails.setConfigId(configId);

        ApprovalConfig existing = configService.getById(configId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到配置ID：" + configId);
        }

        // 校验外键和必填项
        ResponseEntity<String> validationResult = validateConfig(configDetails);
        if (validationResult != null) return validationResult;

        // 校验 (ProcessType, DeptID) 联合唯一性：确保修改后不会与其它记录冲突
        if (!configDetails.getProcessType().equals(existing.getProcessType()) || !configDetails.getDeptId().equals(existing.getDeptId())) {
            ApprovalConfig conflict = configService.getConfigByProcessTypeAndDept(configDetails.getProcessType(), configDetails.getDeptId());
            if (conflict != null && !conflict.getConfigId().equals(configId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("流程类型 [" + configDetails.getProcessType() + "] 与部门 [" + configDetails.getDeptId() + "] 的配置已存在于其他记录中！");
            }
        }

        try {
            // 设置 DeptID 和 ProcessType 避免 MyBatis-Plus 默认更新空值
            configDetails.setProcessType(configDetails.getProcessType());
            configDetails.setDeptId(configDetails.getDeptId());

            if (configService.updateById(configDetails)) {
                return ResponseEntity.ok("审批配置更新成功！ConfigID: " + configId);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("审批配置更新失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("审批配置更新失败: " + e.getMessage());
        }
    }

    // --- 5. 删除配置 (DELETE) ---
    @DeleteMapping("/{configId}")
    public ResponseEntity<String> deleteConfig(@PathVariable Integer configId) {
        if (configService.removeById(configId)) {
            return ResponseEntity.ok("审批配置删除成功！ConfigID: " + configId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到配置ID：" + configId);
        }
    }
}