package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.ApprovalStep;
import org.apache.ibatis.annotations.Mapper;

/**
 * R16: 审批流程步骤的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface ApprovalStepMapper extends BaseMapper<ApprovalStep> {
    // 基础 CRUD 由 BaseMapper 提供
}