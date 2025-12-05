package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.PerformanceEvaluationMapper;
import com.gd.hrmsbackend.mapper.SalaryRecordMapper;
import com.gd.hrmsbackend.model.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * 🧮 薪资计算核心服务
 * 这里负责把考勤、绩效、基础薪资捏在一起，算出最终的数字！
 */
@Service
public class SalaryRecordService extends ServiceImpl<SalaryRecordMapper, SalaryRecord> {

    private final AttendanceRecordService attendanceService;
    private final SalaryStandardService standardService;
    private final PerformanceEvaluationMapper performanceMapper;
    // 注意：实际项目中还需要 EmployeeService 来获取员工绑定的薪资标准ID，这里暂时简化处理

    public SalaryRecordService(AttendanceRecordService attendanceService,
                               SalaryStandardService standardService,
                               PerformanceEvaluationMapper performanceMapper) {
        this.attendanceService = attendanceService;
        this.standardService = standardService;
        this.performanceMapper = performanceMapper;
    }

    /**
     * 核心魔法：计算某员工某月的工资 ✨
     * @param empId 员工ID
     * @param yearMonth 月份 (例如 2023-10)
     */
    @Transactional(rollbackFor = Exception.class)
    public SalaryRecord calculateSalary(Integer empId, YearMonth yearMonth) throws Exception {

        // 1. 获取基础薪资标准 💵
        // TODO: 实际应该通过 empId -> employee表 -> stdId -> standardService 获取。
        // 这里为了演示跑通，我先取数据库里第一个标准作为默认标准哦！
        SalaryStandard standard = standardService.list().stream().findFirst()
                .orElseThrow(() -> new Exception("系统里没有薪资标准，没法发工资啦！"));

        BigDecimal basicSalary = standard.getBasicSalary();
        BigDecimal mealAllowance = standard.getMealAllowance() != null ? standard.getMealAllowance() : BigDecimal.ZERO;
        BigDecimal otherAllowances = standard.getAllowances() != null ? standard.getAllowances() : BigDecimal.ZERO;

        // 2. 计算考勤扣款 ⏰
        // 获取当月该员工的所有打卡记录
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<AttendanceRecord> records = attendanceService.list(new QueryWrapper<AttendanceRecord>()
                .eq("EmpID", empId)
                .between("AttDate", startDate, endDate));

        // 统计异常状态
        long lateCount = records.stream().filter(r -> "迟到".equals(r.getStatus()) || "迟到/早退".equals(r.getStatus())).count();
        long earlyCount = records.stream().filter(r -> "早退".equals(r.getStatus()) || "迟到/早退".equals(r.getStatus())).count();
        long absentCount = records.stream().filter(r -> "缺勤".equals(r.getStatus())).count();

        // 定义扣款规则 (魔法数值可以提取到配置表里)
        BigDecimal deductionPerLate = new BigDecimal("50.00"); // 迟到一次扣50
        BigDecimal dailySalary = basicSalary.divide(new BigDecimal("21.75"), 2, RoundingMode.HALF_UP); // 日薪

        BigDecimal lateDeduction = deductionPerLate.multiply(new BigDecimal(lateCount + earlyCount));
        BigDecimal absentDeduction = dailySalary.multiply(new BigDecimal(absentCount));

        BigDecimal totalAttendanceDeduction = lateDeduction.add(absentDeduction);


        // 3. 计算绩效奖金 🏆
        // 调用你在 Mapper 里新加的那个 SQL 方法！
        String monthStr = yearMonth.toString(); // "2023-10"
        PerformanceEvaluation eval = performanceMapper.selectByEmpIdAndMonth(empId, monthStr);

        BigDecimal performanceBonus = BigDecimal.ZERO;
        if (eval != null && eval.getFinalRating() != null) {
            switch (eval.getFinalRating()) {
                case "A": performanceBonus = new BigDecimal("2000.00"); break; // A级起飞！
                case "B": performanceBonus = new BigDecimal("1000.00"); break; // B级也不错
                case "C": performanceBonus = BigDecimal.ZERO; break;           // C级无功无过
                case "D": performanceBonus = new BigDecimal("-500.00"); break; // D级要加油啦
            }
        }


        // 4. 汇总计算 (Gross Pay) 🔢
        // 公式：基本工资 + 餐补 + 补贴 + 绩效 - 考勤扣款
        BigDecimal grossPay = basicSalary
                .add(mealAllowance)
                .add(otherAllowances)
                .add(performanceBonus)
                .subtract(totalAttendanceDeduction);

        // 防止工资变成负数 (太残忍了)
        if (grossPay.compareTo(BigDecimal.ZERO) < 0) {
            grossPay = BigDecimal.ZERO;
        }

        // 5. 计算扣税 (Tax) 💸 (简单模拟10%)
        BigDecimal taxRate = new BigDecimal("0.10");
        BigDecimal taxDeduction = grossPay.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        // 6. 实发工资 (Net Pay) 💰
        BigDecimal netPay = grossPay.subtract(taxDeduction);


        // 7. 保存结果 📝
        // 先看看这个月是不是算过了，算过就覆盖更新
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
        record.setPayDate(LocalDate.now()); // 发放日期记为今天

        saveOrUpdate(record);
        return record;
    }
}