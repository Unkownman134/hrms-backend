package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.AttendanceRecordMapper;
import com.gd.hrmsbackend.model.entity.AttendanceRecord;
import com.gd.hrmsbackend.model.entity.ShiftRule;
import com.gd.hrmsbackend.model.entity.EmployeeSchedule;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * P1/DS5: 考勤记录的业务逻辑层 (已集成排班逻辑)
 * 核心逻辑：打卡时，从排班表 T_Employee_Schedule 确定 ShiftRuleID。
 */
@Service
public class AttendanceRecordService extends ServiceImpl<AttendanceRecordMapper, AttendanceRecord> {

    private final ShiftRuleService shiftRuleService;
    // ⭐ 新增依赖
    private final EmployeeScheduleService employeeScheduleService;

    // 构造器注入
    public AttendanceRecordService(ShiftRuleService shiftRuleService, EmployeeScheduleService employeeScheduleService) {
        this.shiftRuleService = shiftRuleService;
        this.employeeScheduleService = employeeScheduleService;
    }

    /**
     * P1: 员工APP打卡 (ClockIn/ClockOut)
     * @param empId 员工ID
     * @param clockTime 实际打卡时间
     * @param isClockIn 是否为上班打卡 (true)
     * @return 更新或创建的考勤记录
     */
    public AttendanceRecord processClock(Integer empId, LocalTime clockTime, boolean isClockIn) {
        LocalDate today = LocalDate.now();

        // 1. 【核心逻辑】从 T_Employee_Schedule 查找员工今天的排班规则ID
        EmployeeSchedule schedule = employeeScheduleService.getScheduleByEmpIdAndDate(empId, today);
        if (schedule == null) {
            // 没有排班，视为非法打卡或排班未设置
            throw new IllegalArgumentException("员工 " + empId + " 今天没有排班记录，无法打卡。");
        }
        Integer scheduledShiftRuleId = schedule.getShiftRuleId();

        // 2. 尝试查找当天的考勤记录 (T_Attendance_Record)
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("AttDate", today);

        AttendanceRecord record = getOne(wrapper);

        // 3. 如果记录不存在，则创建新记录 (首次打卡 - 必须是 ClockIn)
        if (record == null) {
            if (!isClockIn) {
                // 不能在没有上班打卡的情况下直接下班打卡
                throw new IllegalStateException("请先完成上班打卡！");
            }

            record = new AttendanceRecord();
            record.setEmpId(empId);
            record.setAttDate(today);
            record.setShiftRuleId(scheduledShiftRuleId); // 使用排班查到的 RuleID
            record.setStatus("未计算"); // 需求：首次打卡，状态设置为 '未计算'

            record.setClockInTime(clockTime);

            save(record);
            return record;
        }

        // 4. 如果记录已存在，则更新 InTime 或 OutTime
        if (isClockIn) {
            // 上班打卡：记录最早的 ClockInTime
            if (record.getClockInTime() == null || clockTime.isBefore(record.getClockInTime())) {
                record.setClockInTime(clockTime);
            }
            // 状态保持 '未计算'
        } else {
            // 下班打卡：记录最晚的 ClockOutTime
            if (record.getClockOutTime() == null || clockTime.isAfter(record.getClockOutTime())) {
                record.setClockOutTime(clockTime);

                // 下班打卡后，自动计算并更新 Status
                String newStatus = calculateAttendanceStatus(record);
                record.setStatus(newStatus);
            }
        }

        // 确保 ShiftRuleID 在更新时也被设置 (以防旧记录中缺失或排班变动)
        if (record.getShiftRuleId() == null) {
            record.setShiftRuleId(scheduledShiftRuleId);
        }

        updateById(record);
        return record;
    }

    /**
     * P1/DS5: 自动计算考勤状态的私有方法
     * 依赖 ShiftRule 中的 WorkStartTime, WorkEndTime, LateToleranceMin 进行计算。
     */
    private String calculateAttendanceStatus(AttendanceRecord record) {
        // 1. 获取对应的排班规则 (ShiftRule) 实体
        Integer shiftRuleId = record.getShiftRuleId();
        if (shiftRuleId == null) {
            return "缺勤";
        }

        ShiftRule rule = shiftRuleService.getById(shiftRuleId);
        if (rule == null || rule.getWorkStartTime() == null || rule.getWorkEndTime() == null) {
            return "缺勤";
        }

        // 2. 获取标准时间和打卡时间
        LocalTime standardIn = rule.getWorkStartTime();
        LocalTime standardOut = rule.getWorkEndTime();
        Integer toleranceMin = rule.getLateToleranceMin() != null ? rule.getLateToleranceMin() : 0;

        LocalTime clockIn = record.getClockInTime();
        LocalTime clockOut = record.getClockOutTime();

        // 3. 检查打卡数据是否齐全
        if (clockIn == null || clockOut == null) {
            return "缺勤";
        }

        // 4. 计算迟到和早退
        // 迟到判定：打卡时间晚于 (标准上班时间 + 容忍分钟数)
        LocalTime allowedLateIn = standardIn.plusMinutes(toleranceMin);
        boolean isLate = clockIn.isAfter(allowedLateIn);

        // 早退判定：下班打卡时间早于 标准下班时间
        boolean isEarlyLeave = clockOut.isBefore(standardOut);

        // 5. 确定最终状态
        if (isLate && isEarlyLeave) {
            return "缺勤";
        } else if (isLate) {
            return "迟到";
        } else if (isEarlyLeave) {
            return "早退";
        } else {
            return "正常";
        }
    }

    // --- 查询接口 (不变) ---

    public AttendanceRecord getDailyAttendance(Integer empId, LocalDate date) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .eq("AttDate", date);
        return getOne(wrapper);
    }

    public List<AttendanceRecord> getMonthlyAttendance(Integer empId, LocalDate startDate, LocalDate endDate) {
        QueryWrapper<AttendanceRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .between("AttDate", startDate, endDate)
                .orderByAsc("AttDate");
        return list(wrapper);
    }
}