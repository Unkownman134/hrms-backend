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
 * R6: 员工排班的管理接口 (严格遵循 RESTful 规范)
 * GET /api/schedules: 查询所有排班记录 (ALL)
 * GET /api/schedules/filter: 带过滤条件的查询
 */
@RestController
@RequestMapping("/api/schedules")
public class EmployeeScheduleController {

    private final EmployeeScheduleService employeeScheduleService;
    private final EmployeeService employeeService;
    private final ShiftRuleService shiftRuleService;

    public EmployeeScheduleController(EmployeeScheduleService employeeScheduleService, EmployeeService employeeService, ShiftRuleService shiftRuleService) {
        this.employeeScheduleService = employeeScheduleService;
        this.employeeService = employeeService;
        this.shiftRuleService = shiftRuleService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validateForeignKeys(EmployeeSchedule schedule) {
        if (schedule.getEmpId() == null || schedule.getScheduleDate() == null || schedule.getShiftRuleId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("员工ID、排班日期和班次规则ID不能为空！");
        }

        if (employeeService.getById(schedule.getEmpId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("员工ID [" + schedule.getEmpId() + "] 不存在！");
        }
        if (shiftRuleService.getById(schedule.getShiftRuleId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("班次规则ID [" + schedule.getShiftRuleId() + "] 不存在！");
        }
        return null;
    }

    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createSchedule(@RequestBody EmployeeSchedule schedule) {
        if (schedule.getScheduleId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增排班时，ScheduleID 必须为空。请使用 PUT 进行修改。");
        }
        ResponseEntity<String> validationResult = validateForeignKeys(schedule);
        if (validationResult != null) return validationResult;

        EmployeeSchedule conflict = employeeScheduleService.getScheduleByEmpIdAndDate(schedule.getEmpId(), schedule.getScheduleDate());
        if (conflict != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("员工 [" + schedule.getEmpId() + "] 在日期 [" + schedule.getScheduleDate() + "] 上的排班已存在 (ID: " + conflict.getScheduleId() + ")！");
        }

        try {
            if (employeeScheduleService.save(schedule)) {
                return ResponseEntity.status(HttpStatus.CREATED).body("排班记录新增成功！ScheduleID: " + schedule.getScheduleId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("排班记录新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("排班记录新增失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT) ---
    @PutMapping("/{scheduleId}")
    public ResponseEntity<String> updateSchedule(@PathVariable Integer scheduleId, @RequestBody EmployeeSchedule scheduleDetails) {
        scheduleDetails.setScheduleId(scheduleId);

        EmployeeSchedule existing = employeeScheduleService.getById(scheduleId);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到排班记录ID：" + scheduleId);
        }

        if ((scheduleDetails.getEmpId() != null && !scheduleDetails.getEmpId().equals(existing.getEmpId())) ||
                (scheduleDetails.getScheduleDate() != null && !scheduleDetails.getScheduleDate().equals(existing.getScheduleDate()))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("排班记录的员工ID或排班日期构成了唯一排班，不允许通过 PUT 接口修改。");
        }

        if (scheduleDetails.getShiftRuleId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("班次规则ID不能为空！");
        }
        if (shiftRuleService.getById(scheduleDetails.getShiftRuleId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("班次规则ID [" + scheduleDetails.getShiftRuleId() + "] 不存在！");
        }

        scheduleDetails.setEmpId(existing.getEmpId());
        scheduleDetails.setScheduleDate(existing.getScheduleDate());

        try {
            if (employeeScheduleService.updateById(scheduleDetails)) {
                return ResponseEntity.ok("排班记录更新成功！ScheduleID: " + scheduleId);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("排班记录更新失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("排班记录更新失败: " + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) - 严格 RESTful ---
    /**
     * GET /api/schedules
     * R6: 严格 RESTful 规范，查询所有排班记录集合 (仅限管理员使用)。
     */
    @GetMapping
    public ResponseEntity<List<EmployeeSchedule>> getAllSchedules() {
        // 🚨 警示：这个接口应由权限系统严格保护，防止对数据库造成压力。
        List<EmployeeSchedule> schedules = employeeScheduleService.list();
        return ResponseEntity.ok(schedules);
    }

    // --- 4. 查询过滤接口 (GET /filter) - 企业常用 ---
    /**
     * GET /api/schedules/filter?empId={...}&startDate={...}&endDate={...}
     * R6: 带有过滤条件的查询，适用于日常业务操作。
     */
    @GetMapping("/filter")
    public ResponseEntity<List<EmployeeSchedule>> getFilteredSchedules(
            @RequestParam Integer empId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        QueryWrapper<EmployeeSchedule> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .between("ScheduleDate", startDate, endDate)
                .orderByAsc("ScheduleDate");

        List<EmployeeSchedule> schedules = employeeScheduleService.list(wrapper);
        return ResponseEntity.ok(schedules);
    }

    // --- 5. 删除接口 (DELETE) ---
    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<String> deleteSchedule(@PathVariable Integer scheduleId) {
        if (employeeScheduleService.removeById(scheduleId)) {
            return ResponseEntity.ok("排班记录删除成功！ScheduleID: " + scheduleId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到排班记录ID：" + scheduleId);
        }
    }
}