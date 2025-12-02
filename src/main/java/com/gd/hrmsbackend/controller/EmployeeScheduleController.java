package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import com.gd.hrmsbackend.service.EmployeeScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

/**
 * P1/R6: 员工排班的管理接口
 * 供人事管理员设置员工的每日班次 (T_Employee_Schedule)。
 */
@RestController
@RequestMapping("/api/schedules")
public class EmployeeScheduleController {

    private final EmployeeScheduleService employeeScheduleService;

    public EmployeeScheduleController(EmployeeScheduleService employeeScheduleService) {
        this.employeeScheduleService = employeeScheduleService;
    }

    // --- 新增/修改接口 ---
    /**
     * POST /api/schedules (新增或修改)
     * R6: 新增或修改员工排班记录。
     * 核心：通过 (EmpID, ScheduleDate) 确定唯一性。
     */
    @PostMapping
    public ResponseEntity<String> saveOrUpdateSchedule(@RequestBody EmployeeSchedule schedule) {

        // 1. 检查关键字段是否为空（与原逻辑相同）
        if (schedule.getEmpId() == null || schedule.getScheduleDate() == null || schedule.getShiftRuleId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("员工ID、排班日期和班次规则ID不能为空！");
        }

        // 2. 核心修正点：根据 (EmpID, ScheduleDate) 检查记录是否存在
        EmployeeSchedule existingSchedule = employeeScheduleService
                .getScheduleByEmpIdAndDate(schedule.getEmpId(), schedule.getScheduleDate());

        boolean isNew = true; // 默认是新增

        if (existingSchedule != null) {
            // 如果记录存在，则这是【修改】操作
            isNew = false;
            // 关键：将数据库中的主键ID设置给传入的schedule对象，强制 saveOrUpdate 执行更新
            schedule.setScheduleId(existingSchedule.getScheduleId());
        }

        try {
            // 此时，如果 isNew=false，schedule对象带有主键ID，会触发更新
            if (employeeScheduleService.saveOrUpdate(schedule)) {
                return ResponseEntity.status(isNew ? HttpStatus.CREATED : HttpStatus.OK)
                        .body(isNew ? "排班记录新增成功！" : "排班记录更新成功！");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("排班记录操作失败。");
            }
        } catch (Exception e) {
            // 捕获其他数据库异常
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("排班操作失败: " + e.getMessage());
        }
    }

    // --- 查询接口 ---
    /**
     * GET /api/schedules?empId=1001&startDate=2025-12-01&endDate=2025-12-31
     * R6: 查询员工一段时间内的排班记录。
     */
    @GetMapping
    public ResponseEntity<List<EmployeeSchedule>> getEmployeeSchedules(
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

    // --- 删除接口 ---
    /**
     * DELETE /api/schedules
     * R6 修正：删除指定员工某一天的排班记录。
     * 参数：empId 和 date
     */
    @DeleteMapping
    public ResponseEntity<String> deleteEmployeeScheduleByDate(
            @RequestParam Integer empId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        // 1. 根据 EmpID 和 Date 查询出要删除的记录
        EmployeeSchedule scheduleToDelete = employeeScheduleService.getScheduleByEmpIdAndDate(empId, date);

        if (scheduleToDelete == null) {
            // 记录不存在，返回 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("未找到员工 " + empId + " 在 " + date + " 的排班记录。");
        }

        // 2. 使用主键 ScheduleID 进行删除
        if (employeeScheduleService.removeById(scheduleToDelete.getScheduleId())) {
            return ResponseEntity.ok("员工 " + empId + " 在 " + date + " 的排班记录删除成功！");
        } else {
            // 删除失败，返回 500
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("排班记录删除失败。");
        }
    }
}