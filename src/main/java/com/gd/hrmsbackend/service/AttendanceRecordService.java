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
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * R13: 考勤记录的业务逻辑层，包含打卡和状态计算的核心逻辑。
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
     * 根据员工ID和日期查询当天考勤记录
     */
    public AttendanceRecord getTodayRecord(Integer empId, LocalDate date) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("AttDate", date);
        return getOne(wrapper);
    }

    /**
     * P13: 员工打卡核心逻辑：上班打卡 (新增) 或 下班打卡 (更新并计算状态)
     * @param empId 员工ID
     * @param clockTime 打卡时间
     * @param clockDate 打卡日期
     * @return 考勤记录对象
     */
    public AttendanceRecord processClock(Integer empId, LocalTime clockTime, LocalDate clockDate) throws Exception {

        // 1. 员工ID校验
        if (employeeService.getById(empId) == null) {
            throw new Exception("员工ID不存在！");
        }

        AttendanceRecord existingRecord = getTodayRecord(empId, clockDate);

        if (existingRecord == null) {
            // --- 场景 1: 上班打卡 (Clock In) ---

            // 1.1 获取排班规则ID
            EmployeeSchedule schedule = employeeScheduleService.getScheduleByEmpIdAndDate(empId, clockDate);
            if (schedule == null || schedule.getShiftRuleId() == null) {
                // 如果当天没有排班，不允许打卡
                throw new Exception("员工 [" + empId + "] 当天没有排班安排，无法打卡！");
            }

            // 1.2 创建新记录
            AttendanceRecord newRecord = new AttendanceRecord();
            newRecord.setEmpId(empId);
            newRecord.setAttDate(clockDate);
            newRecord.setClockInTime(clockTime);
            newRecord.setShiftRuleId(schedule.getShiftRuleId());
            newRecord.setStatus("未计算"); // 初始状态

            save(newRecord);
            return newRecord;

        } else {
            // --- 场景 2: 下班打卡 (Clock Out) ---

            if (existingRecord.getClockInTime() == null) {
                throw new Exception("考勤记录异常：尚未进行上班打卡！");
            }
            if (existingRecord.getClockOutTime() != null) {
                // 通常前端会禁用，但后端也要校验防止重复打卡
                throw new Exception("今日已完成下班打卡，请勿重复操作！");
            }

            existingRecord.setClockOutTime(clockTime);

            // 2.1 计算考勤状态 (核心逻辑)
            String newStatus = calculateAttendanceStatus(existingRecord);
            existingRecord.setStatus(newStatus);

            // 2.2 执行更新
            updateById(existingRecord);
            return existingRecord;
        }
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

        // 2. 检查迟到
        // 容忍时间后的时间点
        LocalTime latestAllowedIn = standardIn.plusMinutes(tolerance);

        boolean isLate = actualIn.isAfter(latestAllowedIn);

        // 3. 检查早退 (早于标准下班时间)
        boolean isEarlyLeave = actualOut.isBefore(standardOut);

        // 4. 确定最终状态
        if (isLate && isEarlyLeave) {
            // 既迟到又早退，优先返回迟到（这取决于业务需求，这里设定迟到优先）
            return "迟到/早退";
        } else if (isLate) {
            return "迟到";
        } else if (isEarlyLeave) {
            return "早退";
        } else {
            // 正常打卡
            return "正常";
        }
    }

    // --- R13: 查询方法 ---
    public List<AttendanceRecord> getRecordsByEmpId(Integer empId) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .orderByDesc("AttDate");
        return list(wrapper);
    }
}