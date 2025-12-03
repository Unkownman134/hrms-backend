package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.ShiftRule;
import com.gd.hrmsbackend.service.ShiftRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

/**
 * R12: 标准班次规则管理接口
 */
@RestController
@RequestMapping("/api/shift/rules")
public class ShiftRuleController {

    private final ShiftRuleService shiftRuleService;

    public ShiftRuleController(ShiftRuleService shiftRuleService) {
        this.shiftRuleService = shiftRuleService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validateShiftRule(ShiftRule rule) {
        if (rule.getRuleName() == null || rule.getRuleName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("规则名称不能为空！");
        }
        if (rule.getWorkStartTime() == null || rule.getWorkEndTime() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上班时间和下班时间不能为空！");
        }

        // 约束 1: WorkStartTime 必须小于 WorkEndTime
        if (rule.getWorkStartTime().isAfter(rule.getWorkEndTime()) || rule.getWorkStartTime().equals(rule.getWorkEndTime())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上班时间必须早于下班时间！");
        }

        // 约束 2: LateToleranceMin 必须 >= 0
        if (rule.getLateToleranceMin() != null && rule.getLateToleranceMin() < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("迟到容忍分钟数不能为负数！");
        }

        // 默认值处理：如果未提供容忍时间，设置为 0
        if (rule.getLateToleranceMin() == null) {
            rule.setLateToleranceMin(0);
        }

        return null;
    }


    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createRule(@RequestBody ShiftRule rule) {
        if (rule.getRuleId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增班次规则时，规则ID (RuleID) 必须为空！");
        }

        // 1. 校验时间逻辑和必填字段
        ResponseEntity<String> validationResult = validateShiftRule(rule);
        if (validationResult != null) return validationResult;

        // 2. 校验名称唯一性
        if (shiftRuleService.getRuleByName(rule.getRuleName()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("班次规则名称 [" + rule.getRuleName() + "] 已存在！");
        }

        try {
            if (shiftRuleService.save(rule)) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("班次规则新增成功！RuleID: " + rule.getRuleId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("班次规则新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("班次规则新增操作失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT) ---
    @PutMapping("/{ruleId}")
    public ResponseEntity<String> updateRule(@PathVariable Integer ruleId, @RequestBody ShiftRule ruleDetails) {
        ruleDetails.setRuleId(ruleId);
        ShiftRule existingRule = shiftRuleService.getById(ruleId);

        if (existingRule == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到班次规则ID：" + ruleId);
        }

        // 1. **合并对象：** 确保在校验时间逻辑时，使用完整的数据（如果请求体只传 WorkStartTime，则需要旧的 WorkEndTime）
        if (ruleDetails.getWorkStartTime() == null) ruleDetails.setWorkStartTime(existingRule.getWorkStartTime());
        if (ruleDetails.getWorkEndTime() == null) ruleDetails.setWorkEndTime(existingRule.getWorkEndTime());
        if (ruleDetails.getRuleName() == null) ruleDetails.setRuleName(existingRule.getRuleName()); // 用于校验

        // 2. 校验时间逻辑和约束
        ResponseEntity<String> validationResult = validateShiftRule(ruleDetails);
        if (validationResult != null) return validationResult;

        // 3. 校验名称唯一性冲突
        ShiftRule conflictRule = shiftRuleService.getRuleByName(ruleDetails.getRuleName());
        if (conflictRule != null && !conflictRule.getRuleId().equals(ruleId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的规则名称 [" + ruleDetails.getRuleName() + "] 已被其他规则占用！");
        }

        // 4. 执行更新
        try {
            if (shiftRuleService.updateById(ruleDetails)) {
                return ResponseEntity.ok("班次规则信息更新成功！RuleID: " + ruleId);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("班次规则信息更新失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("班次规则信息更新失败: " + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) ---
    @GetMapping
    public ResponseEntity<List<ShiftRule>> getAllRules() {
        List<ShiftRule> rules = shiftRuleService.list();
        return ResponseEntity.ok(rules);
    }

    // --- 4. 按ID查询接口 (GET) ---
    @GetMapping("/{ruleId}")
    public ResponseEntity<ShiftRule> getRuleById(@PathVariable Integer ruleId) {
        ShiftRule rule = shiftRuleService.getById(ruleId);
        if (rule == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rule);
    }

    // --- 5. 删除接口 (DELETE) ---
    @DeleteMapping("/{ruleId}")
    public ResponseEntity<String> deleteRule(@PathVariable Integer ruleId) {
        // TODO: 实际业务中，需要检查是否有 T_Employee_Schedule 关联到此规则，如果有，应拒绝删除 (ON DELETE RESTRICT)。

        if (shiftRuleService.removeById(ruleId)) {
            return ResponseEntity.ok("班次规则删除成功！RuleID: " + ruleId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到班次规则ID：" + ruleId);
        }
    }
}