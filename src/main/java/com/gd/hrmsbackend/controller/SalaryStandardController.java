package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.SalaryStandard;
import com.gd.hrmsbackend.service.SalaryStandardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/salary/standards")
public class SalaryStandardController {

    private final SalaryStandardService standardService;

    public SalaryStandardController(SalaryStandardService standardService) {
        this.standardService = standardService;
    }

    private ResponseEntity<String> validateStandard(SalaryStandard standard) {
        if (standard.getStandardName() == null || standard.getStandardName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("薪酬标准名称不能为空！");
        }

        if (standard.getBasicSalary() != null && standard.getBasicSalary().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("基本工资必须大于零！");
        }

        if (standard.getMealAllowance() != null && standard.getMealAllowance().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("餐补不能为负数！");
        }
        if (standard.getAllowances() != null && standard.getAllowances().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("其他补贴不能为负数！");
        }

        return null;
    }


    @PostMapping
    public ResponseEntity<String> createStandard(@RequestBody SalaryStandard standard) {
        if (standard.getStdId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增标准时，标准ID (StdID) 必须为空！");
        }

        if (standard.getBasicSalary() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增标准时，基本工资 (BasicSalary) 不能为空！");
        }

        ResponseEntity<String> validationResult = validateStandard(standard);
        if (validationResult != null) return validationResult;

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

    @PutMapping("/{stdId}")
    public ResponseEntity<String> updateStandard(@PathVariable Integer stdId, @RequestBody SalaryStandard standardDetails) {
        standardDetails.setStdId(stdId);

        ResponseEntity<String> validationResult = validateStandard(standardDetails);
        if (validationResult != null) return validationResult;

        SalaryStandard conflictStandard = standardService.getStandardByName(standardDetails.getStandardName());
        if (conflictStandard != null && !conflictStandard.getStdId().equals(stdId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的薪酬标准名称 [" + standardDetails.getStandardName() + "] 已被其他标准占用！");
        }

        try {
            if (standardService.updateById(standardDetails)) {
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

    @GetMapping
    public ResponseEntity<List<SalaryStandard>> getAllStandards() {
        List<SalaryStandard> standards = standardService.list();
        return ResponseEntity.ok(standards);
    }

    @GetMapping("/{stdId}")
    public ResponseEntity<SalaryStandard> getStandardById(@PathVariable Integer stdId) {
        SalaryStandard standard = standardService.getById(stdId);
        if (standard == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(standard);
    }

    @DeleteMapping("/{stdId}")
    public ResponseEntity<String> deleteStandard(@PathVariable Integer stdId) {
        if (standardService.removeById(stdId)) {
            return ResponseEntity.ok("薪酬标准删除成功！ID: " + stdId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到薪酬标准ID：" + stdId);
        }
    }
}