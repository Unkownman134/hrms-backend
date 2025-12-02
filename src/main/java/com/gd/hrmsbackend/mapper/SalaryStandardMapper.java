package com.gd.hrmsbackend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gd.hrmsbackend.model.entity.SalaryStandard;
import org.apache.ibatis.annotations.Mapper;

/**
 * R8: 薪酬标准表的 MyBatis-Plus Mapper 接口
 */
@Mapper
public interface SalaryStandardMapper extends BaseMapper<SalaryStandard> {
    // MyBatis-Plus 提供了基本的 CRUD 方法
}