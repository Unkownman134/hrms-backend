package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ApprovalRequestMapper;
import com.gd.hrmsbackend.model.dto.ApprovalRequestSubmitRequest;
import com.gd.hrmsbackend.model.entity.ApprovalConfig;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import com.gd.hrmsbackend.model.entity.Employee;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * R15: 员工申请单的业务逻辑层
 * 包含提交时的流程配置和审批人分配逻辑。
 */
@Service
public class ApprovalRequestService extends ServiceImpl<ApprovalRequestMapper, ApprovalRequest> {

    private final EmployeeService employeeService; // 假设 EmployeeService 存在
    private final ApprovalConfigService configService; // 刚才创建的

    public ApprovalRequestService(EmployeeService employeeService, ApprovalConfigService configService) {
        this.employeeService = employeeService;
        this.configService = configService;
    }

    /**
     * R15 核心逻辑：提交申请单
     * 自动确定 ConfigID 和 CurrentApproverID。
     */
    public ApprovalRequest submitRequest(ApprovalRequestSubmitRequest submitRequest) throws Exception {

        // --- 1. 业务校验和数据准备 ---
        if (submitRequest.getStartDate().isAfter(submitRequest.getEndDate())) {
            throw new Exception("开始日期不能晚于结束日期。");
        }

        // 获取发起人信息 (用于获取 DeptID)
        Employee submitter = employeeService.getById(submitRequest.getEmpId());
        if (submitter == null) {
            throw new Exception("发起人EmpID [" + submitRequest.getEmpId() + "] 不存在。");
        }
        Integer submitterDeptId = submitter.getDeptId(); // 假设 Employee 实体有 DeptID 字段

        // --- 2. 规则 1: 确定流程配置 (ConfigID) ---
        ApprovalConfig config = configService.getConfigByProcessTypeAndDept(
                submitRequest.getRequestType(),
                submitterDeptId
        );

        if (config == null) {
            throw new Exception("部门 [" + submitterDeptId + "] 尚未配置 [" + submitRequest.getRequestType() + "] 流程。无法提交！");
        }

        // --- 3. 规则 2: 确定当前审批人 (CurrentApproverID) ---
        Integer approverPositionId = config.getApproverPositionId();

        // 查找所有符合 '审批职位ID' 的员工 (假设 employeeService 提供了此方法)
        List<Employee> potentialApprovers = employeeService.findEmployeesByPositionId(approverPositionId);

        if (potentialApprovers.isEmpty()) {
            throw new Exception("系统未找到职位ID [" + approverPositionId + "] 的审批人。请联系管理员配置审批流或员工职位。");
        }

        // 随机选择一个作为 CurrentApproverID
        Employee currentApprover = potentialApprovers.get(
                ThreadLocalRandom.current().nextInt(potentialApprovers.size())
        );

        // --- 4. 构建并保存申请单 ---
        ApprovalRequest newRequest = new ApprovalRequest();
        newRequest.setEmpId(submitRequest.getEmpId());
        newRequest.setRequestType(submitRequest.getRequestType());
        newRequest.setStartDate(submitRequest.getStartDate());
        newRequest.setEndDate(submitRequest.getEndDate());
        newRequest.setReason(submitRequest.getReason());

        newRequest.setSubmitTime(LocalDateTime.now());
        newRequest.setStatus("待审批"); // 初始状态
        newRequest.setConfigId(config.getConfigId());
        newRequest.setCurrentApproverId(currentApprover.getEmpId());

        if (save(newRequest)) {
            return newRequest;
        } else {
            throw new Exception("申请单保存到数据库失败。");
        }
    }

    // --- CRUD 和辅助方法 ---

    public ApprovalRequest getRequestById(Integer requestId) {
        return getById(requestId);
    }

    public List<ApprovalRequest> getRequestsByEmpId(Integer empId) {
        QueryWrapper<ApprovalRequest> wrapper = new QueryWrapper<>();
        wrapper.eq("EmpID", empId)
                .orderByDesc("SubmitTime");
        return list(wrapper);
    }

    public List<ApprovalRequest> getAllRequests() {
        return list();
    }

    public boolean deleteRequest(Integer requestId) {
        return removeById(requestId);
    }

    public boolean withdrawRequest(Integer requestId, Integer empId) throws Exception {
        ApprovalRequest existing = getById(requestId);
        if (existing == null) {
            throw new Exception("申请单ID不存在。");
        }
        if (!existing.getEmpId().equals(empId)) {
            throw new Exception("只有发起人才能撤销申请单。");
        }
        if (!"待审批".equals(existing.getStatus())) {
            throw new Exception("只有处于'待审批'状态的申请单才能撤销。");
        }

        existing.setStatus("已撤销");
        existing.setCurrentApproverId(null);
        return updateById(existing);
    }
}