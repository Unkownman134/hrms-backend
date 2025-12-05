package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.HiringRecordMapper;
import com.gd.hrmsbackend.model.entity.HiringRecord;
import org.springframework.stereotype.Service;

/**
 * 员工录用记录表的业务逻辑层
 */
@Service
public class HiringRecordService extends ServiceImpl<HiringRecordMapper, HiringRecord> {
    // 基础的 save, update, removeById 等方法由 ServiceImpl 提供
}