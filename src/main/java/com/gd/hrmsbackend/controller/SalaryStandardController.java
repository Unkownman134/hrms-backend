package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.SalaryStandard;
import com.gd.hrmsbackend.service.SalaryStandardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * R8: 薪酬标准管理接口
 * 负责薪酬标准的增、改(ID)、查、删(ID) 操作。
 */
@RestController
@RequestMapping("/api/salary/standards")
public class SalaryStandardController {

    private final SalaryStandardService standardService;

    public SalaryStandardController(SalaryStandardService standardService) {
        this.standardService = standardService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validateStandard(SalaryStandard standard) {
        // 校验标准名称：在新增和修改时都必须提供，或者至少在修改时提供非空值。
        if (standard.getStandardName() == null || standard.getStandardName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("薪酬标准名称不能为空！");
        }

        // 校验基本工资：BasicSalary 是 NOT NULL 且 CHECK (BasicSalary > 0)
        // 注意：在修改 (PUT) 时，如果用户不传 BasicSalary，它在对象中是 null，我们应该允许其保留旧值。
        // 但如果用户传了，或者是在新增，则必须大于 0。

        // 我们只在新增时或在修改时明确传入 BasicSalary 字段时才进行 > 0 校验
        if (standard.getBasicSalary() != null && standard.getBasicSalary().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("基本工资必须大于零！");
        }

        // 校验餐补和津贴：由于数据库允许它们为 DEFAULT '0.00'，我们不需要强制要求 > 0，只需防止传入负数。
        if (standard.getMealAllowance() != null && standard.getMealAllowance().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("餐补不能为负数！");
        }
        if (standard.getAllowances() != null && standard.getAllowances().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("其他补贴不能为负数！");
        }

        return null;
    }


    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createStandard(@RequestBody SalaryStandard standard) {
        // ... (StdID为空校验不变)
        if (standard.getStdId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增标准时，标准ID (StdID) 必须为空！");
        }

        // 【关键校验】新增时，BasicSalary 必须有值且 > 0
        if (standard.getBasicSalary() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增标准时，基本工资 (BasicSalary) 不能为空！");
        }

        // 校验所有字段（包括名称唯一性）
        ResponseEntity<String> validationResult = validateStandard(standard);
        if (validationResult != null) return validationResult;

        // 校验名称唯一性 (新增)
        if (standardService.getStandardByName(standard.getStandardName()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("薪酬标准名称 [" + standard.getStandardName() + "] 已存在！");
        }

        try {
            if (standardService.save(standard)) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("薪酬标准新增成功！ID: " + standard.getStdId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("薪酬标准新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("薪酬标准新增操作失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT) ---
    @PutMapping("/{stdId}")
    public ResponseEntity<String> updateStandard(@PathVariable Integer stdId, @RequestBody SalaryStandard standardDetails) {
        // 1. 确保路径ID和请求体ID一致，并强制使用路径ID
        standardDetails.setStdId(stdId);

        // 2. 校验所有字段 (允许 BasicSalary/MealAllowance/Allowances 为 null，即不修改)
        ResponseEntity<String> validationResult = validateStandard(standardDetails);
        if (validationResult != null) return validationResult;

        // 3. 校验名称唯一性 (新名称不能与除了自身以外的其他标准冲突)
        SalaryStandard conflictStandard = standardService.getStandardByName(standardDetails.getStandardName());
        if (conflictStandard != null && !conflictStandard.getStdId().equals(stdId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的薪酬标准名称 [" + standardDetails.getStandardName() + "] 已被其他标准占用！");
        }

        try {
            if (standardService.updateById(standardDetails)) {
                // 检查 ID 是否存在
                if (standardService.getById(stdId) == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到薪酬标准ID：" + stdId);
                }
                return ResponseEntity.ok("薪酬标准信息更新成功！ID: " + stdId);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到薪酬标准ID：" + stdId);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("薪酬标准信息更新失败: " + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) ---
    // ... (代码不变) ...
    @GetMapping
    public ResponseEntity<List<SalaryStandard>> getAllStandards() {
        List<SalaryStandard> standards = standardService.list();
        return ResponseEntity.ok(standards);
    }

    // --- 4. 按ID查询接口 (GET) ---
    // ... (代码不变) ...
    @GetMapping("/{stdId}")
    public ResponseEntity<SalaryStandard> getStandardById(@PathVariable Integer stdId) {
        SalaryStandard standard = standardService.getById(stdId);
        if (standard == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(standard);
    }

    // --- 5. 删除接口 (DELETE) ---
    // ... (代码不变) ...
    @DeleteMapping("/{stdId}")
    public ResponseEntity<String> deleteStandard(@PathVariable Integer stdId) {
        if (standardService.removeById(stdId)) {
            return ResponseEntity.ok("薪酬标准删除成功！ID: " + stdId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到薪酬标准ID：" + stdId);
        }
    }
}