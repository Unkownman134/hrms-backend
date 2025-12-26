package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.SalaryRecordMapper;
import com.gd.hrmsbackend.model.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 🧮 薪资计算核心服务
 * 逻辑：基础薪资 + 补贴 - (排班制考勤扣款) - 10%个税
 */
@Service
public class SalaryRecordService extends ServiceImpl<SalaryRecordMapper, SalaryRecord> {

    private final AttendanceRecordService attendanceService;
    private final SalaryStandardService standardService;
    private final EmployeeScheduleService scheduleService; // 注入排班服务

    public SalaryRecordService(AttendanceRecordService attendanceService,
                               SalaryStandardService standardService,
                               EmployeeScheduleService scheduleService) {
        this.attendanceService = attendanceService;
        this.standardService = standardService;
        this.scheduleService = scheduleService;
    }

    /**
     * 核心魔法：计算某员工某月的工资 ✨
     * @param empId 员工ID
     * @param yearMonth 月份 (例如 2023-10)
     */
    @Transactional(rollbackFor = Exception.class)
    public SalaryRecord calculateSalary(Integer empId, YearMonth yearMonth) throws Exception {

        // 1. 获取基础薪资标准 💵 (从 t_salary_standard 取值)
        SalaryStandard standard = standardService.list().stream().findFirst()
                .orElseThrow(() -> new Exception("系统里没有薪资标准，没法发工资啦！"));

        BigDecimal basicSalary = standard.getBasicSalary();
        BigDecimal mealAllowance = standard.getMealAllowance() != null ? standard.getMealAllowance() : BigDecimal.ZERO;
        BigDecimal otherAllowances = standard.getAllowances() != null ? standard.getAllowances() : BigDecimal.ZERO;

        // 2. 考勤扣款逻辑：比对排班表 ⏰
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // 获取当月该员工的所有排班日子 (t_employee_schedule)
        List<EmployeeSchedule> schedules = scheduleService.list(new QueryWrapper<EmployeeSchedule>()
                .eq("EmpID", empId)
                .between("ScheduleDate", startDate, endDate));

        // 获取当月该员工的所有打卡记录 (t_attendance_record)
        List<AttendanceRecord> attendanceRecords = attendanceService.list(new QueryWrapper<AttendanceRecord>()
                .eq("EmpID", empId)
                .between("AttDate", startDate, endDate));

        // 将打卡记录转为 Map 方便查询：Key 是日期, Value 是考勤状态
        Map<LocalDate, String> attendanceMap = attendanceRecords.stream()
                .collect(Collectors.toMap(AttendanceRecord::getAttDate, AttendanceRecord::getStatus, (s1, s2) -> s1));

        BigDecimal totalAttendanceDeduction = BigDecimal.ZERO;
        BigDecimal dailySalary = basicSalary.divide(new BigDecimal("21.75"), 2, RoundingMode.HALF_UP);

        // 遍历每一个排班日进行核算
        for (EmployeeSchedule schedule : schedules) {
            LocalDate workDate = schedule.getScheduleDate();
            String status = attendanceMap.get(workDate);

            if (status == null || "缺勤".equals(status)) {
                // 没打卡记录或状态为缺勤：扣一天工资
                totalAttendanceDeduction = totalAttendanceDeduction.add(dailySalary);
            } else if ("迟到/早退".equals(status)) {
                // 既迟到又早退：扣20元
                totalAttendanceDeduction = totalAttendanceDeduction.add(new BigDecimal("20.00"));
            } else if ("迟到".equals(status) || "早退".equals(status)) {
                // 单纯迟到或早退：扣10元
                totalAttendanceDeduction = totalAttendanceDeduction.add(new BigDecimal("10.00"));
            }
        }

        // 3. 汇总计算 (Gross Pay) 🔢
        // 公式：基本工资 + 固定补贴 - 考勤扣款
        BigDecimal grossPay = basicSalary
                .add(mealAllowance)
                .add(otherAllowances)
                .subtract(totalAttendanceDeduction);

        if (grossPay.compareTo(BigDecimal.ZERO) < 0) {
            grossPay = BigDecimal.ZERO;
        }

        // 4. 计算扣税 (Tax) 💸 (扣除10%个税)
        BigDecimal taxRate = new BigDecimal("0.10");
        BigDecimal taxDeduction = grossPay.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        // 5. 实发工资 (Net Pay) 💰
        BigDecimal netPay = grossPay.subtract(taxDeduction);

        // 6. 保存结果 📝
        SalaryRecord record = getOne(new QueryWrapper<SalaryRecord>()
                .eq("EmpID", empId)
                .eq("SalaryMonth", startDate));

        if (record == null) {
            record = new SalaryRecord();
            record.setEmpId(empId);
            record.setSalaryMonth(startDate);
        }

        record.setGrossPay(grossPay);
        record.setTaxDeduction(taxDeduction);
        record.setNetPay(netPay);
        record.setPayDate(LocalDate.now());

        saveOrUpdate(record);
        return record;
    }
}