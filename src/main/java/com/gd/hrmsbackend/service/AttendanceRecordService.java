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

/**
 * R13: 考勤记录的业务逻辑层，包含独立的上班/下班打卡和状态计算逻辑。
 */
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

    /**
     * 根据员工ID和日期查询当天考勤记录 (私有方法)
     */
    private AttendanceRecord getTodayRecord(Integer empId, LocalDate date) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("AttDate", date);
        return getOne(wrapper);
    }

    // --- 核心方法 1: 上班打卡 (Clock In) ---
    /**
     * P13: 员工上班打卡逻辑：新增一条记录。
     */
    public AttendanceRecord processClockIn(Integer empId, LocalTime clockTime, LocalDate clockDate) throws Exception {

        if (employeeService.getById(empId) == null) {
            throw new Exception("员工ID不存在！");
        }

        AttendanceRecord existingRecord = getTodayRecord(empId, clockDate);
        if (existingRecord != null && existingRecord.getClockInTime() != null) {
            throw new Exception("今日已完成上班打卡，请勿重复操作！");
        }

        // 1. 获取排班规则ID (打卡必须有排班)
        EmployeeSchedule schedule = employeeScheduleService.getScheduleByEmpIdAndDate(empId, clockDate);
        if (schedule == null || schedule.getShiftRuleId() == null) {
            throw new Exception("员工 [" + empId + "] 当天没有排班安排，无法打卡！");
        }

        // 2. 创建新记录
        AttendanceRecord newRecord = new AttendanceRecord();
        newRecord.setEmpId(empId);
        newRecord.setAttDate(clockDate);
        newRecord.setClockInTime(clockTime);
        newRecord.setShiftRuleId(schedule.getShiftRuleId());
        newRecord.setStatus("未计算"); // 初始状态

        // 如果记录已存在但 ClockInTime 为空 (可能是系统创建的缺勤占位记录)，则更新
        if (existingRecord != null) {
            newRecord.setRecordId(existingRecord.getRecordId());
            updateById(newRecord);
        } else {
            save(newRecord);
        }

        return newRecord;
    }

    // --- 核心方法 2: 下班打卡 (Clock Out) ---
    /**
     * P13: 员工下班打卡逻辑：更新记录并计算状态。
     */
    public AttendanceRecord processClockOut(Integer empId, LocalTime clockTime, LocalDate clockDate) throws Exception {

        AttendanceRecord existingRecord = getTodayRecord(empId, clockDate);

        if (existingRecord == null || existingRecord.getClockInTime() == null) {
            throw new Exception("下班打卡失败：请先进行上班打卡！");
        }
        if (existingRecord.getClockOutTime() != null) {
            throw new Exception("今日已完成下班打卡，请勿重复操作！");
        }
        if (existingRecord.getClockInTime().isAfter(clockTime)) {
            // 简单校验：下班时间不能早于上班时间
            throw new Exception("下班时间不能早于上班打卡时间！");
        }

        existingRecord.setClockOutTime(clockTime);

        // 1. 计算考勤状态 (核心逻辑)
        String newStatus = calculateAttendanceStatus(existingRecord);
        existingRecord.setStatus(newStatus);

        // 2. 执行更新
        updateById(existingRecord);
        return existingRecord;
    }

    /**
     * 核心计算方法：根据打卡时间和排班规则，确定考勤状态。
     */
    private String calculateAttendanceStatus(AttendanceRecord record) throws Exception {
        // 1. 获取班次规则
        ShiftRule rule = shiftRuleService.getById(record.getShiftRuleId());
        if (rule == null) {
            throw new Exception("排班规则ID [" + record.getShiftRuleId() + "] 未找到！");
        }

        LocalTime standardIn = rule.getWorkStartTime();
        LocalTime standardOut = rule.getWorkEndTime();
        int tolerance = rule.getLateToleranceMin() != null ? rule.getLateToleranceMin() : 0;

        LocalTime actualIn = record.getClockInTime();
        LocalTime actualOut = record.getClockOutTime();

        // 容忍时间后的时间点
        LocalTime latestAllowedIn = standardIn.plusMinutes(tolerance);

        boolean isLate = actualIn.isAfter(latestAllowedIn);
        boolean isEarlyLeave = actualOut.isBefore(standardOut);

        // 确定最终状态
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

    // --- R13: 查询方法 (保持不变) ---
    public List<AttendanceRecord> getRecordsByEmpId(Integer empId) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .orderByDesc("AttDate");
        return list(wrapper);
    }

    /**
     * R13: 查询所有考勤记录
     */
    public List<AttendanceRecord> getAllRecords() {
        // 没有 QueryWrapper，返回所有记录
        return list();
    }
}