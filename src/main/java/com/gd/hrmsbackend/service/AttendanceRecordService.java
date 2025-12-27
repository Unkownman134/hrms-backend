package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.AttendanceRecordMapper;
import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceRecordService extends ServiceImpl<AttendanceRecordMapper, AttendanceRecord> {

    private final EmployeeService employeeService;
    private final EmployeeScheduleService employeeScheduleService;
    private final ShiftRuleService shiftRuleService;

    public AttendanceRecordService(EmployeeService employeeService,
                                   EmployeeScheduleService employeeScheduleService,
                                   ShiftRuleService shiftRuleService) {
        this.employeeService = employeeService;
        this.employeeScheduleService = employeeScheduleService;
        this.shiftRuleService = shiftRuleService;
    }

    private AttendanceRecord getTodayRecord(Integer empId, LocalDate date) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("AttDate", date);
        return getOne(wrapper);
    }

    public AttendanceRecord processClockIn(Integer empId, LocalTime clockTime, LocalDate clockDate) throws Exception {

        if (employeeService.getById(empId) == null) {
            throw new Exception("员工ID不存在！");
        }

        AttendanceRecord existingRecord = getTodayRecord(empId, clockDate);
        if (existingRecord != null && existingRecord.getClockInTime() != null) {
            throw new Exception("今日已完成上班打卡，请勿重复操作！");
        }

        EmployeeSchedule schedule = employeeScheduleService.getScheduleByEmpIdAndDate(empId, clockDate);
        if (schedule == null || schedule.getShiftRuleId() == null) {
            throw new Exception("员工 [" + empId + "] 当天没有排班安排，无法打卡！");
        }

        AttendanceRecord newRecord = new AttendanceRecord();
        newRecord.setEmpId(empId);
        newRecord.setAttDate(clockDate);
        newRecord.setClockInTime(clockTime);
        newRecord.setShiftRuleId(schedule.getShiftRuleId());
        newRecord.setStatus("未计算");

        if (existingRecord != null) {
            newRecord.setRecordId(existingRecord.getRecordId());
            updateById(newRecord);
        } else {
            save(newRecord);
        }

        return newRecord;
    }

    public AttendanceRecord processClockOut(Integer empId, LocalTime clockTime, LocalDate clockDate) throws Exception {

        AttendanceRecord existingRecord = getTodayRecord(empId, clockDate);

        if (existingRecord == null || existingRecord.getClockInTime() == null) {
            throw new Exception("下班打卡失败：请先进行上班打卡！");
        }
        if (existingRecord.getClockOutTime() != null) {
            throw new Exception("今日已完成下班打卡，请勿重复操作！");
        }
        if (existingRecord.getClockInTime().isAfter(clockTime)) {
            throw new Exception("下班时间不能早于上班打卡时间！");
        }

        existingRecord.setClockOutTime(clockTime);

        String newStatus = calculateAttendanceStatus(existingRecord);
        existingRecord.setStatus(newStatus);

        updateById(existingRecord);
        return existingRecord;
    }

    private String calculateAttendanceStatus(AttendanceRecord record) throws Exception {
        ShiftRule rule = shiftRuleService.getById(record.getShiftRuleId());
        if (rule == null) {
            throw new Exception("排班规则ID [" + record.getShiftRuleId() + "] 未找到！");
        }

        LocalTime standardIn = rule.getWorkStartTime();
        LocalTime standardOut = rule.getWorkEndTime();
        int tolerance = rule.getLateToleranceMin() != null ? rule.getLateToleranceMin() : 0;

        LocalTime actualIn = record.getClockInTime();
        LocalTime actualOut = record.getClockOutTime();

        LocalTime latestAllowedIn = standardIn.plusMinutes(tolerance);

        boolean isLate = actualIn.isAfter(latestAllowedIn);
        boolean isEarlyLeave = actualOut.isBefore(standardOut);

        if (isLate && isEarlyLeave) {
            return "迟到/早退";
        } else if (isLate) {
            return "迟到";
        } else if (isEarlyLeave) {
            return "早退";
        } else {
            return "正常";
        }
    }

    public List<AttendanceRecord> getRecordsByEmpId(Integer empId) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .orderByDesc("AttDate");
        return list(wrapper);
    }

    public List<AttendanceRecord> getAllRecords() {
        return list();
    }
}