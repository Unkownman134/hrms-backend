package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ClockRequest;
import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import com.gd.hrmsbackend.service.AttendanceRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * R13: 员工考勤打卡接口 (独立 Clock-In / Clock-Out 接口)
 * GET /api/attendance: 查询所有考勤记录 (管理员/HR)
 * GET /api/attendance/{empId}: 查询特定员工的考勤记录 (员工/HR)
 */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceRecordController {

    private final AttendanceRecordService attendanceRecordService;

    public AttendanceRecordController(AttendanceRecordService attendanceRecordService) {
        this.attendanceRecordService = attendanceRecordService;
    }

    private LocalTime getActualClockTime(ClockRequest request) {
        // 优先使用请求体中的时间，否则使用服务器当前时间
        return request.getClockTime() != null ? request.getClockTime() : LocalTime.now();
    }

    // --- 接口 1: 上班打卡 (Clock In) ---
    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceRecord> clockIn(@RequestBody ClockRequest request) {
        if (request.getEmpId() == null) {
            return ResponseEntity.badRequest().body(null);
        }

        LocalTime clockTime = getActualClockTime(request);
        LocalDate clockDate = LocalDate.now();

        try {
            AttendanceRecord record = attendanceRecordService.processClockIn(
                    request.getEmpId(),
                    clockTime,
                    clockDate
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(record);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new AttendanceRecord() {{
                setStatus("打卡失败: " + e.getMessage());
            }});
        }
    }

    // --- 接口 2: 下班打卡 (Clock Out) ---
    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceRecord> clockOut(@RequestBody ClockRequest request) {
        if (request.getEmpId() == null) {
            return ResponseEntity.badRequest().body(null);
        }

        LocalTime clockTime = getActualClockTime(request);
        LocalDate clockDate = LocalDate.now();

        try {
            AttendanceRecord record = attendanceRecordService.processClockOut(
                    request.getEmpId(),
                    clockTime,
                    clockDate
            );
            return ResponseEntity.ok(record); // 使用 200 OK 因为是更新操作

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new AttendanceRecord() {{
                setStatus("打卡失败: " + e.getMessage());
            }});
        }
    }

    // --- 接口 3: 查询所有考勤记录 (GET /api/attendance) ---
    /**
     * GET /api/attendance
     * R13: 查询所有员工的所有考勤记录 (管理员/HR 使用)。
     */
    @GetMapping
    public ResponseEntity<List<AttendanceRecord>> getAllAttendanceRecords() {
        // 🚨 注意：实际应用中需要添加权限校验，确保只有管理员才能访问此接口。
        List<AttendanceRecord> records = attendanceRecordService.getAllRecords();
        return ResponseEntity.ok(records);
    }

    // --- 接口 4: 查询特定员工考勤记录 (GET /api/attendance/{empId}) ---
    /**
     * GET /api/attendance/{empId}
     * R13: 查询特定员工的所有考勤记录 (员工自查或HR查询)。
     */
    @GetMapping("/{empId}")
    public ResponseEntity<List<AttendanceRecord>> getRecordsByEmpId(@PathVariable Integer empId) {
        List<AttendanceRecord> records = attendanceRecordService.getRecordsByEmpId(empId);
        if (records.isEmpty()) {
            // 即使为空也返回 200 OK 和空数组，表示查询成功
            return ResponseEntity.ok(records);
        }
        return ResponseEntity.ok(records);
    }
}