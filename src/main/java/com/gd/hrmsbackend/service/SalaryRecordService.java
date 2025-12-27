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

@Service
public class SalaryRecordService extends ServiceImpl<SalaryRecordMapper, SalaryRecord> {

    private final AttendanceRecordService attendanceService;
    private final SalaryStandardService standardService;
    private final EmployeeScheduleService scheduleService;

    public SalaryRecordService(AttendanceRecordService attendanceService,
                               SalaryStandardService standardService,
                               EmployeeScheduleService scheduleService) {
        this.attendanceService = attendanceService;
        this.standardService = standardService;
        this.scheduleService = scheduleService;
    }

    @Transactional(rollbackFor = Exception.class)
    public SalaryRecord calculateSalary(Integer empId, YearMonth yearMonth) throws Exception {

        SalaryStandard standard = standardService.list().stream().findFirst()
                .orElseThrow(() -> new Exception("系统里没有薪资标准，没法发工资！"));

        BigDecimal basicSalary = standard.getBasicSalary();
        BigDecimal mealAllowance = standard.getMealAllowance() != null ? standard.getMealAllowance() : BigDecimal.ZERO;
        BigDecimal otherAllowances = standard.getAllowances() != null ? standard.getAllowances() : BigDecimal.ZERO;

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        List<EmployeeSchedule> schedules = scheduleService.list(new QueryWrapper<EmployeeSchedule>()
                .eq("EmpID", empId)
                .between("ScheduleDate", startDate, endDate));

        List<AttendanceRecord> attendanceRecords = attendanceService.list(new QueryWrapper<AttendanceRecord>()
                .eq("EmpID", empId)
                .between("AttDate", startDate, endDate));

        Map<LocalDate, String> attendanceMap = attendanceRecords.stream()
                .collect(Collectors.toMap(AttendanceRecord::getAttDate, AttendanceRecord::getStatus, (s1, s2) -> s1));

        BigDecimal totalAttendanceDeduction = BigDecimal.ZERO;
        BigDecimal dailySalary = basicSalary.divide(new BigDecimal("21.75"), 2, RoundingMode.HALF_UP);

        for (EmployeeSchedule schedule : schedules) {
            LocalDate workDate = schedule.getScheduleDate();
            String status = attendanceMap.get(workDate);

            if (status == null || "缺勤".equals(status)) {
                totalAttendanceDeduction = totalAttendanceDeduction.add(dailySalary);
            } else if ("迟到/早退".equals(status)) {
                totalAttendanceDeduction = totalAttendanceDeduction.add(new BigDecimal("20.00"));
            } else if ("迟到".equals(status) || "早退".equals(status)) {
                totalAttendanceDeduction = totalAttendanceDeduction.add(new BigDecimal("10.00"));
            }
        }

        BigDecimal grossPay = basicSalary
                .add(mealAllowance)
                .add(otherAllowances)
                .subtract(totalAttendanceDeduction);

        if (grossPay.compareTo(BigDecimal.ZERO) < 0) {
            grossPay = BigDecimal.ZERO;
        }

        BigDecimal taxRate = new BigDecimal("0.10");
        BigDecimal taxDeduction = grossPay.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        BigDecimal netPay = grossPay.subtract(taxDeduction);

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