package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.CandidateMapper;
import com.gd.hrmsbackend.model.entity.Candidate;
import com.gd.hrmsbackend.model.entity.HiringRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 候选人信息表的业务逻辑层
 */
@Service
public class CandidateService extends ServiceImpl<CandidateMapper, Candidate> {

    private final PositionService positionService; // 假设已存在，用于外键校验
    private final HiringRecordService hiringRecordService;

    public CandidateService(PositionService positionService, HiringRecordService hiringRecordService) {
        this.positionService = positionService;
        this.hiringRecordService = hiringRecordService;
    }

    /**
     * 根据手机号查询候选人，用于校验唯一性
     */
    public Candidate getCandidateByPhone(String phone) {
        if (phone == null) return null;
        QueryWrapper<Candidate> wrapper = new QueryWrapper<>();
        wrapper.eq("Phone", phone);
        return getOne(wrapper);
    }

    /**
     * 根据邮箱查询候选人，用于校验唯一性
     */
    public Candidate getCandidateByEmail(String email) {
        if (email == null) return null;
        QueryWrapper<Candidate> wrapper = new QueryWrapper<>();
        wrapper.eq("Email", email);
        return getOne(wrapper);
    }

    /**
     * 业务方法：决定候选人面试结果（录用/淘汰）
     * 必须是事务性的！
     */
    @Transactional
    public boolean decideResult(Integer candId, String result) {
        Candidate candidate = getById(candId);
        if (candidate == null) return false;

        // 1. 更新候选人表结果
        candidate.setResult(result);
        if (!updateById(candidate)) return false;

        // 2. 如果是 '录用'，则创建录用记录
        if ("录用".equals(result)) {
            HiringRecord record = new HiringRecord();
            record.setCandId(candId);
            record.setHireDate(LocalDate.now()); // 假设录用日期为今天

            if (!hiringRecordService.save(record)) {
                // 如果录用记录插入失败，抛出运行时异常，触发事务回滚
                throw new RuntimeException("录用记录创建失败，事务回滚！");
            }
        }
        // 如果是 '淘汰' 或 '待定'，则不做额外操作

        return true;
    }
}