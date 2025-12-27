package com.gd.hrmsbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gd.hrmsbackend.model.dto.SalaryCalculateRequest;
import com.gd.hrmsbackend.model.entity.SalaryRecord;
import com.gd.hrmsbackend.service.SalaryRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/salary")
public class SalaryRecordController {

    private final SalaryRecordService salaryService;

    public SalaryRecordController(SalaryRecordService salaryService) {
        this.salaryService = salaryService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<?> calculateSalary(@RequestBody @Valid SalaryCalculateRequest request) {
        try {
            SalaryRecord record = salaryService.calculateSalary(request.getEmpId(), request.getMonth());
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("工资计算失败: " + e.getMessage());
        }
    }

    @GetMapping("/history/{empId}")
    public ResponseEntity<List<SalaryRecord>> getSalaryHistory(@PathVariable Integer empId) {
        List<SalaryRecord> list = salaryService.list(new QueryWrapper<SalaryRecord>()
                .eq("EmpID", empId)
                .orderByDesc("SalaryMonth"));
        return ResponseEntity.ok(list);
    }

    @GetMapping("/all")
    public ResponseEntity<List<SalaryRecord>> getAllSalaryRecords() {
        List<SalaryRecord> list = salaryService.list(new QueryWrapper<SalaryRecord>()
                .orderByDesc("SalaryMonth")
                .orderByDesc("EmpID"));
        return ResponseEntity.ok(list);
    }
}