package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ApprovalRequestSubmitRequest;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import com.gd.hrmsbackend.service.ApprovalRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approval-requests")
public class ApprovalRequestController {

    private final ApprovalRequestService requestService;

    public ApprovalRequestController(ApprovalRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<String> submitRequest(@RequestBody ApprovalRequestSubmitRequest request) {
        try {
            ApprovalRequest newRequest = requestService.submitRequest(request);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    String.format("申请单提交成功！RequestID: %d，当前审批人EmpID: %d。状态: 待审批",
                            newRequest.getRequestId(),
                            newRequest.getCurrentApproverId()
                    )
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("申请提交失败: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<ApprovalRequest>> getAllRequests() {
        List<ApprovalRequest> requests = requestService.getAllRequests();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<ApprovalRequest> getRequestById(@PathVariable Integer requestId) {
        ApprovalRequest request = requestService.getRequestById(requestId);
        if (request == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(request);
    }

    @GetMapping("/my/{empId}")
    public ResponseEntity<List<ApprovalRequest>> getMyRequests(@PathVariable Integer empId) {
        List<ApprovalRequest> requests = requestService.getRequestsByEmpId(empId);
        return ResponseEntity.ok(requests);
    }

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

    @DeleteMapping("/{requestId}")
    public ResponseEntity<String> deleteRequest(@PathVariable Integer requestId) {
        if (requestService.deleteRequest(requestId)) {
            return ResponseEntity.ok("申请单删除成功！RequestID: " + requestId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到申请单ID：" + requestId);
        }
    }
}