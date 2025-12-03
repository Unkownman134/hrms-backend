package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ClockInRequest;
import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import com.gd.hrmsbackend.service.AttendanceRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * R13: 员工考勤打卡接口
 */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceRecordController {

    private final AttendanceRecordService attendanceRecordService;

    public AttendanceRecordController(AttendanceRecordService attendanceRecordService) {
        this.attendanceRecordService = attendanceRecordService;
    }

    /**
     * POST /api/attendance/clock
     * 员工打卡接口：第一次调用是上班，第二次调用是下班。
     */
    @PostMapping("/clock")
    public ResponseEntity<AttendanceRecord> clock(@RequestBody ClockInRequest request) {

        // 1. 基础校验
        if (request.getEmpId() == null) {
            return ResponseEntity.badRequest().body(null);
        }

        // 2. 获取当前时间/日期 (如果请求体中没有提供，则使用服务器时间)
        LocalTime clockTime = request.getClockTime() != null ? request.getClockTime() : LocalTime.now();
        LocalDate clockDate = LocalDate.now();

        try {
            // 3. 调用核心打卡逻辑
            AttendanceRecord record = attendanceRecordService.processClock(
                    request.getEmpId(),
                    clockTime,
                    clockDate
            );

            // 4. 返回成功响应
            return ResponseEntity.status(HttpStatus.CREATED).body(record);

        } catch (Exception e) {
            // 捕获业务逻辑异常
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new AttendanceRecord() {{
                setStatus("错误: " + e.getMessage());
            }});
        }
    }

    /**
     * GET /api/attendance/{empId}
     * 查询员工考勤记录
     */
    @GetMapping("/{empId}")
    public ResponseEntity<List<AttendanceRecord>> getRecordsByEmpId(@PathVariable Integer empId) {
        List<AttendanceRecord> records = attendanceRecordService.getRecordsByEmpId(empId);
        return ResponseEntity.ok(records);
    }
}