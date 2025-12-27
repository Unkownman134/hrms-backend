package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.ShiftRule;
import com.gd.hrmsbackend.service.ShiftRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/shift/rules")
public class ShiftRuleController {

    private final ShiftRuleService shiftRuleService;

    public ShiftRuleController(ShiftRuleService shiftRuleService) {
        this.shiftRuleService = shiftRuleService;
    }

    private ResponseEntity<String> validateShiftRule(ShiftRule rule) {
        if (rule.getRuleName() == null || rule.getRuleName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("规则名称不能为空！");
        }
        if (rule.getWorkStartTime() == null || rule.getWorkEndTime() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上班时间和下班时间不能为空！");
        }

        if (rule.getWorkStartTime().isAfter(rule.getWorkEndTime()) || rule.getWorkStartTime().equals(rule.getWorkEndTime())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上班时间必须早于下班时间！");
        }

        if (rule.getLateToleranceMin() != null && rule.getLateToleranceMin() < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("迟到容忍分钟数不能为负数！");
        }

        if (rule.getLateToleranceMin() == null) {
            rule.setLateToleranceMin(0);
        }

        return null;
    }


    @PostMapping
    public ResponseEntity<String> createRule(@RequestBody ShiftRule rule) {
        if (rule.getRuleId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增班次规则时，规则ID (RuleID) 必须为空！");
        }

        ResponseEntity<String> validationResult = validateShiftRule(rule);
        if (validationResult != null) return validationResult;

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

    @PutMapping("/{ruleId}")
    public ResponseEntity<String> updateRule(@PathVariable Integer ruleId, @RequestBody ShiftRule ruleDetails) {
        ruleDetails.setRuleId(ruleId);
        ShiftRule existingRule = shiftRuleService.getById(ruleId);

        if (existingRule == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到班次规则ID：" + ruleId);
        }

        if (ruleDetails.getWorkStartTime() == null) ruleDetails.setWorkStartTime(existingRule.getWorkStartTime());
        if (ruleDetails.getWorkEndTime() == null) ruleDetails.setWorkEndTime(existingRule.getWorkEndTime());
        if (ruleDetails.getRuleName() == null) ruleDetails.setRuleName(existingRule.getRuleName());

        ResponseEntity<String> validationResult = validateShiftRule(ruleDetails);
        if (validationResult != null) return validationResult;

        ShiftRule conflictRule = shiftRuleService.getRuleByName(ruleDetails.getRuleName());
        if (conflictRule != null && !conflictRule.getRuleId().equals(ruleId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的规则名称 [" + ruleDetails.getRuleName() + "] 已被其他规则占用！");
        }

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

    @GetMapping
    public ResponseEntity<List<ShiftRule>> getAllRules() {
        List<ShiftRule> rules = shiftRuleService.list();
        return ResponseEntity.ok(rules);
    }

    @GetMapping("/{ruleId}")
    public ResponseEntity<ShiftRule> getRuleById(@PathVariable Integer ruleId) {
        ShiftRule rule = shiftRuleService.getById(ruleId);
        if (rule == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rule);
    }

    @DeleteMapping("/{ruleId}")
    public ResponseEntity<String> deleteRule(@PathVariable Integer ruleId) {
        if (shiftRuleService.removeById(ruleId)) {
            return ResponseEntity.ok("班次规则删除成功！RuleID: " + ruleId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到班次规则ID：" + ruleId);
        }
    }
}