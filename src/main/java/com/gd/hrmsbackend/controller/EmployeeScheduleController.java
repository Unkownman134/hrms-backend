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

    @GetMapping
    public ResponseEntity<List<EmployeeSchedule>> getSchedules(
            @RequestParam(required = false) Integer empId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        QueryWrapper<EmployeeSchedule> wrapper = new QueryWrapper<>();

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

    @PostMapping
    public ResponseEntity<?> addSchedule(@RequestBody EmployeeSchedule schedule) {
        if (employeeService.getById(schedule.getEmpId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("错误：员工ID " + schedule.getEmpId() + " 不存在");
        }
        if (shiftRuleService.getById(schedule.getShiftRuleId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("错误：班次规则ID " + schedule.getShiftRuleId() + " 不存在");
        }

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

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<String> deleteSchedule(@PathVariable Integer scheduleId) {
        if (employeeScheduleService.removeById(scheduleId)) {
            return ResponseEntity.ok("排班记录删除成功！ID: " + scheduleId);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到该排班记录");
    }
}