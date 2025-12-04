package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ApprovalActionRequest;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import com.gd.hrmsbackend.service.ApprovalRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

/**
 * R17: 审批操作接口 (同意/拒绝)
 */
@RestController
@RequestMapping("/api/approvals") // 使用 /api/approvals 区分 /api/approval-requests
public class ApprovalController {

    private final ApprovalRequestService requestService;

    public ApprovalController(ApprovalRequestService requestService) {
        this.requestService = requestService;
    }

    // --- 1. 审批操作 (POST /{requestId}/action) ---
    /**
     * POST /api/approvals/{requestId}/action
     * R17: 审批人对申请单执行 同意/拒绝 操作。
     */
    @PostMapping("/{requestId}/action")
    public ResponseEntity<String> processApproval(@PathVariable Integer requestId,
                                                  @Valid @RequestBody ApprovalActionRequest request) {
        try {
            // 核心逻辑在 Service 层：校验权限、记录历史、更新主表状态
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