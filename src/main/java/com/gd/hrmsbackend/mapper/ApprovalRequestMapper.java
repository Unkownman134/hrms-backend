package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.ApprovalRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * R15: 员工申请单的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface ApprovalRequestMapper extends BaseMapper<ApprovalRequest> {
    // 基础 CRUD 由 BaseMapper 提供
}