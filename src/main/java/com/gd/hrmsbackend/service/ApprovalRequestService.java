package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ApprovalRequestMapper;
import com.gd.hrmsbackend.model.dto.ApprovalActionRequest;
import com.gd.hrmsbackend.model.dto.ApprovalRequestSubmitRequest;
import com.gd.hrmsbackend.model.entity.ApprovalConfig;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import com.gd.hrmsbackend.model.entity.ApprovalStep;
import com.gd.hrmsbackend.model.entity.Employee;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ApprovalRequestService extends ServiceImpl<ApprovalRequestMapper, ApprovalRequest> {

    private final EmployeeService employeeService;
    private final ApprovalConfigService configService;
    private final ApprovalStepService stepService;

    public ApprovalRequestService(EmployeeService employeeService, ApprovalConfigService configService, ApprovalStepService stepService) {
        this.employeeService = employeeService;
        this.configService = configService;
        this.stepService = stepService;
    }

    public ApprovalRequest submitRequest(ApprovalRequestSubmitRequest submitRequest) throws Exception {

        Employee submitter = employeeService.getById(submitRequest.getEmpId());
        if (submitter == null) {
            throw new Exception("发起人EmpID [" + submitRequest.getEmpId() + "] 不存在。");
        }
        Integer submitterDeptId = submitter.getDeptId();

        if (submitRequest.getStartDate().isAfter(submitRequest.getEndDate())) {
            throw new Exception("开始日期不能晚于结束日期。");
        }

        QueryWrapper<ApprovalRequest> conflictCheckWrapper = new QueryWrapper<>();
        conflictCheckWrapper
                .eq("EmpID", submitRequest.getEmpId())
                .eq("RequestType", submitRequest.getRequestType())
                .in("Status", "待审批", "已通过")
                .le("StartDate", submitRequest.getEndDate())
                .ge("EndDate", submitRequest.getStartDate());

        if (count(conflictCheckWrapper) > 0) {
            throw new Exception("您有同类型申请在所选日期范围内存在冲突。请检查您已通过或正在审批中的申请单。");
        }

        ApprovalConfig config = configService.getConfigByProcessTypeAndDept(
                submitRequest.getRequestType(),
                submitterDeptId
        );

        if (config == null) {
            throw new Exception("部门 [" + submitterDeptId + "] 尚未配置 [" + submitRequest.getRequestType() + "] 流程。无法提交！");
        }

        Integer approverPositionId = config.getApproverPositionId();

        List<Employee> potentialApprovers = employeeService.findEmployeesByPositionId(approverPositionId);

        if (potentialApprovers.isEmpty()) {
            throw new Exception("系统未找到职位ID [" + approverPositionId + "] 的审批人。请联系管理员配置审批流或员工职位。");
        }

        Employee currentApprover = potentialApprovers.get(
                ThreadLocalRandom.current().nextInt(potentialApprovers.size())
        );

        ApprovalRequest newRequest = new ApprovalRequest();
        newRequest.setEmpId(submitRequest.getEmpId());
        newRequest.setRequestType(submitRequest.getRequestType());
        newRequest.setStartDate(submitRequest.getStartDate());
        newRequest.setEndDate(submitRequest.getEndDate());
        newRequest.setReason(submitRequest.getReason());

        newRequest.setSubmitTime(LocalDateTime.now());
        newRequest.setStatus("待审批");
        newRequest.setConfigId(config.getConfigId());
        newRequest.setCurrentApproverId(currentApprover.getEmpId());

        if (save(newRequest)) {
            return newRequest;
        } else {
            throw new Exception("申请单保存到数据库失败。");
        }
    }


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

    public ApprovalRequest processApprovalAction(Integer requestId, ApprovalActionRequest actionRequest) throws Exception {

        ApprovalRequest request = getById(requestId);
        Integer currentApproverId = actionRequest.getApproverId();

        if (request == null) {
            throw new Exception("申请单ID [" + requestId + "] 不存在。");
        }

        if (!"待审批".equals(request.getStatus())) {
            throw new Exception("申请单状态为 [" + request.getStatus() + "]，无法再次审批。");
        }
        if (!request.getCurrentApproverId().equals(currentApproverId)) {
            throw new Exception("您不是当前申请单的审批人，无权操作！");
        }

        String newStatus;
        if ("同意".equals(actionRequest.getAction())) {
            newStatus = "已通过";
        } else if ("拒绝".equals(actionRequest.getAction())) {
            newStatus = "已拒绝";
        } else {
            throw new Exception("无效的审批动作。");
        }

        ApprovalStep step = new ApprovalStep();
        step.setRequestId(requestId);
        step.setApproverId(currentApproverId);
        step.setAction(actionRequest.getAction());
        step.setComments(actionRequest.getComments());
        step.setActionTime(LocalDateTime.now());
        step.setStepOrder(1);

        stepService.save(step);

        request.setStatus(newStatus);
        request.setCurrentApproverId(null);

        if (!updateById(request)) {
            throw new Exception("更新申请单状态失败。");
        }

        return request;
    }
}