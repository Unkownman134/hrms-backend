package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ApprovalRequestSubmitRequest;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import com.gd.hrmsbackend.service.ApprovalRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * R15: 员工申请单接口 (审批流发起/查询)
 */
@RestController
@RequestMapping("/api/approval-requests")
public class ApprovalRequestController {

    private final ApprovalRequestService requestService;

    public ApprovalRequestController(ApprovalRequestService requestService) {
        this.requestService = requestService;
    }

    // --- 1. 提交申请 (POST) - 核心功能 ---
    @PostMapping
    public ResponseEntity<String> submitRequest(@RequestBody ApprovalRequestSubmitRequest request) {
        try {
            // Service 层包含复杂的业务校验、流程配置和审批人分配逻辑
            ApprovalRequest newRequest = requestService.submitRequest(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    String.format("申请单提交成功！RequestID: %d，当前审批人EmpID: %d。状态: 待审批",
                            newRequest.getRequestId(),
                            newRequest.getCurrentApproverId()
                    )
            );
        } catch (Exception e) {
            // 捕获所有业务异常（如配置不存在、审批人未找到等）
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("申请提交失败: " + e.getMessage());
        }
    }

    // --- 2. 查询所有申请单 (GET) - 管理员/HR ---
    @GetMapping
    public ResponseEntity<List<ApprovalRequest>> getAllRequests() {
        List<ApprovalRequest> requests = requestService.getAllRequests();
        return ResponseEntity.ok(requests);
    }

    // --- 3. 查询单个申请单 (GET /{id}) ---
    @GetMapping("/{requestId}")
    public ResponseEntity<ApprovalRequest> getRequestById(@PathVariable Integer requestId) {
        ApprovalRequest request = requestService.getRequestById(requestId);
        if (request == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(request);
    }

    // --- 4. 查询员工发起的申请单 (GET /my/{empId}) - 员工自查 ---
    @GetMapping("/my/{empId}")
    public ResponseEntity<List<ApprovalRequest>> getMyRequests(@PathVariable Integer empId) {
        List<ApprovalRequest> requests = requestService.getRequestsByEmpId(empId);
        return ResponseEntity.ok(requests);
    }

    // --- 5. 员工撤销申请 (PUT /withdraw) ---
    @PutMapping("/{requestId}/withdraw")
    public ResponseEntity<String> withdrawRequest(@PathVariable Integer requestId, @RequestBody ApprovalRequestSubmitRequest request) {
        if (request.getEmpId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("发起人EmpID不能为空。");
        }

        try {
            if (requestService.withdrawRequest(requestId, request.getEmpId())) {
                return ResponseEntity.ok(String.format("申请单 RequestID: %d 撤销成功！", requestId));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("申请单撤销失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("撤销失败: " + e.getMessage());
        }
    }

    // --- 6. 删除申请 (DELETE) - 简化实现 ---
    @DeleteMapping("/{requestId}")
    public ResponseEntity<String> deleteRequest(@PathVariable Integer requestId) {
        if (requestService.deleteRequest(requestId)) {
            return ResponseEntity.ok("申请单删除成功！RequestID: " + requestId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到申请单ID：" + requestId);
        }
    }
}