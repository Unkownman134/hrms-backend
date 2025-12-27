package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ApprovalActionRequest;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import com.gd.hrmsbackend.service.ApprovalRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalRequestService requestService;

    public ApprovalController(ApprovalRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping("/{requestId}/action")
    public ResponseEntity<String> processApproval(@PathVariable Integer requestId,
                                                  @Valid @RequestBody ApprovalActionRequest request) {
        try {
            ApprovalRequest updatedRequest = requestService.processApprovalAction(requestId, request);

            String responseMessage = String.format("申请单 RequestID: %d 审批操作成功。Action: %s，新状态: %s",
                    requestId,
                    request.getAction(),
                    updatedRequest.getStatus()
            );

            return ResponseEntity.ok(responseMessage);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("审批操作失败: " + e.getMessage());
        }
    }
}