package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.dto.ResultRequest;
import com.gd.hrmsbackend.model.entity.Candidate;
import com.gd.hrmsbackend.service.CandidateService;
import com.gd.hrmsbackend.service.PositionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * RXX: 招聘流程中候选人信息管理接口
 */
@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;
    private final PositionService positionService; // 假设已存在

    // 数据库的检查约束值
    private static final List<String> RESULTS = Arrays.asList("录用", "淘汰", "待定");

    public CandidateController(CandidateService candidateService, PositionService positionService) {
        this.candidateService = candidateService;
        this.positionService = positionService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validateCandidateFields(Candidate cand) {
        // 必填字段校验
        if (cand.getName() == null || cand.getName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("候选人姓名不能为空！");
        }

        if (cand.getGender() == null || (!cand.getGender().equals("男") && !cand.getGender().equals("女"))) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("候选人性别必须为 '男' 或 '女'！");
        }

        if (cand.getPhone() == null || cand.getPhone().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("联系电话不能为空！");
        }

        if (cand.getResult() == null || !RESULTS.contains(cand.getResult())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("面试结果必须为 '录用', '淘汰' 或 '待定'！");
        }

        // 职位外键校验
        if (cand.getApplyPositionId() == null || positionService.getById(cand.getApplyPositionId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("申请职位ID [" + cand.getApplyPositionId() + "] 无效或不存在！");
        }

        return null;
    }


    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createCandidate(@RequestBody Candidate candidate) {
        if (candidate.getCandId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增候选人时，ID (CandID) 必须为空！");
        }

        // 1. 设置默认结果为“待定”
        candidate.setResult("待定");

        // 2. 校验必填字段和外键
        ResponseEntity<String> validationResult = validateCandidateFields(candidate);
        if (validationResult != null) return validationResult;

        // 3. 校验唯一性
        if (candidate.getPhone() != null && candidateService.getCandidateByPhone(candidate.getPhone()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("联系电话 [" + candidate.getPhone() + "] 已被占用！");
        }
        if (candidate.getEmail() != null && candidateService.getCandidateByEmail(candidate.getEmail()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("邮箱 [" + candidate.getEmail() + "] 已被占用！");
        }

        try {
            if (candidateService.save(candidate)) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("候选人档案新增成功！ID: " + candidate.getCandId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("候选人档案新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("候选人档案新增操作失败: " + e.getMessage());
        }
    }


    // --- 2. 决定面试结果接口 (PUT/PATCH) ---
    // 简化处理，只接收结果字段
    @PutMapping("/{candId}/result")
    public ResponseEntity<String> decideCandidateResult(@PathVariable Integer candId,
                                                        @RequestBody ResultRequest resultRequest) {
        String result = resultRequest.getResult();

        if (candId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("候选人ID不能为空！");
        }
        if (result == null || !RESULTS.contains(result)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("面试结果 [" + result + "] 无效，必须为 '录用', '淘汰' 或 '待定'！");
        }

        Candidate existingCandidate = candidateService.getById(candId);
        if (existingCandidate == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到候选人ID：" + candId);
        }

        try {
            // 使用 Service 层的事务方法进行处理
            if (candidateService.decideResult(candId, result)) {
                if ("录用".equals(result)) {
                    return ResponseEntity.ok("候选人面试结果更新成功！已录用，并创建录用记录。");
                } else if ("淘汰".equals(result)) {
                    return ResponseEntity.ok("候选人面试结果更新成功！已淘汰。");
                } else {
                    return ResponseEntity.ok("候选人面试结果更新成功！仍为待定。");
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("面试结果更新失败。");
            }
        } catch (RuntimeException e) {
            // 捕获 Service 层抛出的事务回滚异常
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("面试结果处理失败，已回滚：" + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) ---
    @GetMapping
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        List<Candidate> candidates = candidateService.list();
        return ResponseEntity.ok(candidates);
    }

    // --- 4. 按ID查询接口 (GET) ---
    @GetMapping("/{candId}")
    public ResponseEntity<Candidate> getCandidateById(@PathVariable Integer candId) {
        Candidate candidate = candidateService.getById(candId);
        if (candidate == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(candidate);
    }
}