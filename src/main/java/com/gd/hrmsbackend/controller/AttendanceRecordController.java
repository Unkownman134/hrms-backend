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

@RestController
@RequestMapping("/api/attendance")
public class AttendanceRecordController {

    private final AttendanceRecordService attendanceRecordService;

    public AttendanceRecordController(AttendanceRecordService attendanceRecordService) {
        this.attendanceRecordService = attendanceRecordService;
    }

    private LocalTime getActualClockTime(ClockRequest request) {
        return request.getClockTime() != null ? request.getClockTime() : LocalTime.now();
    }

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
            return ResponseEntity.ok(record);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new AttendanceRecord() {{
                setStatus("打卡失败: " + e.getMessage());
            }});
        }
    }

    @GetMapping
    public ResponseEntity<List<AttendanceRecord>> getAllAttendanceRecords() {
        List<AttendanceRecord> records = attendanceRecordService.getAllRecords();
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{empId}")
    public ResponseEntity<List<AttendanceRecord>> getRecordsByEmpId(@PathVariable Integer empId) {
        List<AttendanceRecord> records = attendanceRecordService.getRecordsByEmpId(empId);
        if (records.isEmpty()) {
            return ResponseEntity.ok(records);
        }
        return ResponseEntity.ok(records);
    }
}