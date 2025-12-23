package com.gd.hrmsbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import com.gd.hrmsbackend.service.EmployeeScheduleService;
import com.gd.hrmsbackend.service.EmployeeService;
import com.gd.hrmsbackend.service.ShiftRuleService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * R6: 员工排班的管理接口
 * ✨ 修复版：支持带参数的过滤查询，防止数据重复返回
 */
@RestController
@RequestMapping("/api/schedules")
public class EmployeeScheduleController {

    private final EmployeeScheduleService employeeScheduleService;
    private final EmployeeService employeeService;
    private final ShiftRuleService shiftRuleService;

    public EmployeeScheduleController(EmployeeScheduleService employeeScheduleService,
                                      EmployeeService employeeService,
                                      ShiftRuleService shiftRuleService) {
        this.employeeScheduleService = employeeScheduleService;
        this.employeeService = employeeService;
        this.shiftRuleService = shiftRuleService;
    }

    /**
     * 🌟 修正后的主查询接口
     * GET /api/schedules?empId=1&startDate=2025-12-01&endDate=2025-12-31
     * 如果带了参数，就按条件查；如果不带参数，才查全部。
     */
    @GetMapping
    public ResponseEntity<List<EmployeeSchedule>> getSchedules(
            @RequestParam(required = false) Integer empId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        QueryWrapper<EmployeeSchedule> wrapper = new QueryWrapper<>();

        // 只有当参数不为空时，才增加查询条件
        if (empId != null) {
            wrapper.eq("EmpID", empId);
        }

        if (startDate != null && endDate != null) {
            wrapper.between("ScheduleDate", startDate, endDate);
        } else if (startDate != null) {
            wrapper.ge("ScheduleDate", startDate);
        } else if (endDate != null) {
            wrapper.le("ScheduleDate", endDate);
        }

        wrapper.orderByAsc("ScheduleDate");

        List<EmployeeSchedule> schedules = employeeScheduleService.list(wrapper);
        return ResponseEntity.ok(schedules);
    }

    /**
     * POST /api/schedules
     * 新增排班记录
     */
    @PostMapping
    public ResponseEntity<?> addSchedule(@RequestBody EmployeeSchedule schedule) {
        // 1. 校验外键是否存在
        if (employeeService.getById(schedule.getEmpId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("错误：员工ID " + schedule.getEmpId() + " 不存在");
        }
        if (shiftRuleService.getById(schedule.getShiftRuleId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("错误：班次规则ID " + schedule.getShiftRuleId() + " 不存在");
        }

        // 2. 检查是否重复排班 (同一人同一天只能有一个排班)
        QueryWrapper<EmployeeSchedule> existsWrapper = new QueryWrapper<>();
        existsWrapper.eq("EmpID", schedule.getEmpId())
                .eq("ScheduleDate", schedule.getScheduleDate());
        if (employeeScheduleService.getOne(existsWrapper) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("该员工在当天已有排班记录！");
        }

        if (employeeScheduleService.save(schedule)) {
            return ResponseEntity.status(HttpStatus.CREATED).body(schedule);
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("排班保存失败");
    }

    /**
     * DELETE /api/schedules/{scheduleId}
     * 删除排班
     */
    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<String> deleteSchedule(@PathVariable Integer scheduleId) {
        if (employeeScheduleService.removeById(scheduleId)) {
            return ResponseEntity.ok("排班记录删除成功！ID: " + scheduleId);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到该排班记录");
    }

    // --- 移除原有的 /filter 接口，直接合并到主路径中 ---
}