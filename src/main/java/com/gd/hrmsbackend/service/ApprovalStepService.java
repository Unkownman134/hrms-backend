package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.ApprovalStepMapper;
import com.gd.hrmsbackend.model.entity.ApprovalStep;
import org.springframework.stereotype.Service;

/**
 * R16: 审批流程步骤历史记录的业务逻辑层
 */
@Service
public class ApprovalStepService extends ServiceImpl<ApprovalStepMapper, ApprovalStep> {
    // 基础 CRUD 由 ServiceImpl 提供，无需额外方法
}