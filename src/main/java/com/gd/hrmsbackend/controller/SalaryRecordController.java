package com.gd.hrmsbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
// 导入请求体 DTO
import com.gd.hrmsbackend.model.dto.SalaryCalculateRequest;
import com.gd.hrmsbackend.model.entity.SalaryRecord;
import com.gd.hrmsbackend.service.SalaryRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

/**
 * 💰 薪酬管理接口
 */
@RestController
@RequestMapping("/api/salary")
public class SalaryRecordController {

    private final SalaryRecordService salaryService;

    public SalaryRecordController(SalaryRecordService salaryService) {
        this.salaryService = salaryService;
    }

    // --- 1. 计算并生成工资条 (核心接口) ---
    /**
     * POST /api/salary/calculate
     * 接收 JSON 请求体: {"empId": 1, "month": "2023-10"}
     * 财务姐姐点一下这个按钮，工资就算好啦！
     */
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

    // --- 2. 查询某员工的历史工资单 ---
    @GetMapping("/history/{empId}")
    public ResponseEntity<List<SalaryRecord>> getSalaryHistory(@PathVariable Integer empId) {
        List<SalaryRecord> list = salaryService.list(new QueryWrapper<SalaryRecord>()
                .eq("EmpID", empId)
                .orderByDesc("SalaryMonth"));
        return ResponseEntity.ok(list);
    }

    // --- 3. 查看所有工资条 (新增接口！) ---
    /**
     * GET /api/salary/all
     * 管理员/财务姐姐查看系统内所有已生成的工资条
     * @return 所有的薪酬记录列表
     */
    @GetMapping("/all")
    public ResponseEntity<List<SalaryRecord>> getAllSalaryRecords() {
        // 调用 MyBatis-Plus 的 list() 方法获取全部数据，并按月份倒序排列
        List<SalaryRecord> list = salaryService.list(new QueryWrapper<SalaryRecord>()
                .orderByDesc("SalaryMonth")
                .orderByDesc("EmpID")); // 如果月份一样，就按员工ID排一下
        return ResponseEntity.ok(list);
    }
}