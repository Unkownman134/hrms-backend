package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import com.gd.hrmsbackend.service.AttendanceRecordService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * P1/DS5: 考勤记录的管理接口
 * 供员工APP打卡、员工和部门经理查询。
 */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceRecordController {

    private final AttendanceRecordService attendanceRecordService;

    public AttendanceRecordController(AttendanceRecordService attendanceRecordService) {
        this.attendanceRecordService = attendanceRecordService;
    }

    // --- 打卡接口：员工APP打卡 ---\r\n
    /**
     * POST /api/attendance/clock-in
     * P1: 员工上班打卡 (APP)
     * 注意：RequestBody 中不再需要 ShiftRuleID。
     */
    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceRecord> clockIn(@RequestBody AttendanceRecord record) {
        // 假设 record 中至少有 EmpID, ClockInTime
        LocalTime clockTime = record.getClockInTime() != null ? record.getClockInTime() : LocalTime.now();
        AttendanceRecord updatedRecord = attendanceRecordService.processClock(
                record.getEmpId(),
                clockTime,
                true // isClockIn = true
        );
        return ResponseEntity.ok(updatedRecord);
    }

    /**
     * POST /api/attendance/clock-out
     * P1: 员工下班打卡 (APP)
     * 注意：RequestBody 中不再需要 ShiftRuleID。
     */
    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceRecord> clockOut(@RequestBody AttendanceRecord record) {
        // 假设 record 中至少有 EmpID, ClockOutTime
        LocalTime clockTime = record.getClockOutTime() != null ? record.getClockOutTime() : LocalTime.now();
        AttendanceRecord updatedRecord = attendanceRecordService.processClock(
                record.getEmpId(),
                clockTime,
                false // isClockIn = false
        );
        return ResponseEntity.ok(updatedRecord);
    }

    // --- 查询接口：当日打卡报告 ---
    /**
     * GET /api/attendance/daily?empId=1&date=2025-11-30
     * P1: 查询员工当日打卡报告 (供员工/部门经理查看)
     */
    @GetMapping("/daily")
    public ResponseEntity<AttendanceRecord> getDailyAttendance(
            @RequestParam Integer empId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        AttendanceRecord record = attendanceRecordService.getDailyAttendance(empId, date);
        if (record != null) {
            return ResponseEntity.ok(record);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}