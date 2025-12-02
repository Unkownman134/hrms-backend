package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.ShiftRule;
import com.gd.hrmsbackend.service.ShiftRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * P1/DS12: 班次规则的管理接口
 * 供人事管理员设置DS12。
 */
@RestController
@RequestMapping("/api/shift-rules")
public class ShiftRuleController {

    private final ShiftRuleService shiftRuleService;

    public ShiftRuleController(ShiftRuleService shiftRuleService) {
        this.shiftRuleService = shiftRuleService;
    }

    // --- 查询接口：人事管理员查看所有规则 ---
    /**
     * GET /api/shift-rules
     * P1: 获取所有班次规则
     */
    @GetMapping
    public ResponseEntity<List<ShiftRule>> getAllShiftRules() {
        List<ShiftRule> rules = shiftRuleService.getAllShiftRules();
        return ResponseEntity.ok(rules);
    }

    // --- 新增/修改接口：人事管理员设置规则 ---
    /**
     * POST /api/shift-rules (新增或修改)
     * P1: 新增或修改班次规则
     */
    @PostMapping
    public ResponseEntity<String> saveOrUpdateShiftRule(@RequestBody ShiftRule shiftRule) {
        // 由于 Mybatis-Plus 的 saveOrUpdate 依赖 ID 判断，这里统一用 POST
        boolean isNew = shiftRule.getRuleId() == null;
        if (shiftRuleService.saveOrUpdateShiftRule(shiftRule)) {
            return ResponseEntity.status(isNew ? HttpStatus.CREATED : HttpStatus.OK)
                    .body(isNew ? "班次规则新增成功！" : "班次规则更新成功！");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("班次规则操作失败。");
        }
    }

    // --- 删除接口：人事管理员删除规则 ---
    /**
     * DELETE /api/shift-rules/{id}
     * P1: 删除班次规则
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteShiftRule(@PathVariable Integer id) {
        if (shiftRuleService.deleteShiftRule(id)) {
            return ResponseEntity.ok("班次规则删除成功！");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}