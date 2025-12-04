package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.ApprovalConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * R14: 审批流程配置的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface ApprovalConfigMapper extends BaseMapper<ApprovalConfig> {
    // MyBatis-Plus 提供了基础 CRUD
}