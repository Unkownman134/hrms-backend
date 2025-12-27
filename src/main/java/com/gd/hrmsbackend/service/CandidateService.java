package com.gd.hrmsbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gd.hrmsbackend.mapper.CandidateMapper;
import com.gd.hrmsbackend.model.entity.Candidate;
import com.gd.hrmsbackend.model.entity.HiringRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class CandidateService extends ServiceImpl<CandidateMapper, Candidate> {

    private final PositionService positionService;
    private final HiringRecordService hiringRecordService;

    public CandidateService(PositionService positionService, HiringRecordService hiringRecordService) {
        this.positionService = positionService;
        this.hiringRecordService = hiringRecordService;
    }

    public Candidate getCandidateByPhone(String phone) {
        if (phone == null) return null;
        QueryWrapper<Candidate> wrapper = new QueryWrapper<>();
        wrapper.eq("Phone", phone);
        return getOne(wrapper);
    }

    public Candidate getCandidateByEmail(String email) {
        if (email == null) return null;
        QueryWrapper<Candidate> wrapper = new QueryWrapper<>();
        wrapper.eq("Email", email);
        return getOne(wrapper);
    }

    @Transactional
    public boolean decideResult(Integer candId, String result) {
        Candidate candidate = getById(candId);
        if (candidate == null) return false;

        candidate.setResult(result);
        if (!updateById(candidate)) return false;

        if ("录用".equals(result)) {
            HiringRecord record = new HiringRecord();
            record.setCandId(candId);
            record.setHireDate(LocalDate.now());

            if (!hiringRecordService.save(record)) {
                throw new RuntimeException("录用记录创建失败，事务回滚！");
            }
        }

        return true;
    }
}