package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.Position;
import com.gd.hrmsbackend.service.PositionService;
import com.gd.hrmsbackend.service.SalaryStandardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * R9: 职位信息管理接口
 * 负责职位的增、改(ID)、查、删(ID) 操作。
 */
@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final PositionService positionService;
    private final SalaryStandardService salaryStandardService; // 用于外键校验

    public PositionController(PositionService positionService, SalaryStandardService salaryStandardService) {
        this.positionService = positionService;
        this.salaryStandardService = salaryStandardService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validatePosition(Position position) {
        if (position.getPosName() == null || position.getPosName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("职位名称不能为空！");
        }
        if (position.getPosLevel() == null || position.getPosLevel().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("职位等级不能为空！");
        }
        if (position.getBaseSalaryLevel() == null || position.getBaseSalaryLevel() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("关联薪酬标准ID (BaseSalaryLevel) 必须设置且大于零！");
        }

        // **【外键校验】** 必须检查关联的薪酬标准是否存在
        if (salaryStandardService.getById(position.getBaseSalaryLevel()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("薪酬标准ID [" + position.getBaseSalaryLevel() + "] 不存在，无法关联！");
        }

        return null;
    }


    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createPosition(@RequestBody Position position) {
        if (position.getPosId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增职位时，职位ID (PosID) 必须为空！");
        }

        // 校验基本字段和外键
        ResponseEntity<String> validationResult = validatePosition(position);
        if (validationResult != null) return validationResult;

        // 校验职位名称唯一性
        if (positionService.getPositionByName(position.getPosName()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("职位名称 [" + position.getPosName() + "] 已存在！");
        }

        try {
            if (positionService.save(position)) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("职位新增成功！ID: " + position.getPosId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("职位新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("职位新增操作失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT) ---
    @PutMapping("/{posId}")
    public ResponseEntity<String> updatePosition(@PathVariable Integer posId, @RequestBody Position positionDetails) {
        positionDetails.setPosId(posId);

        // 校验基本字段和外键 (注意：validatePosition 假设所有字段都存在，但 PUT 可能只传部分)
        // 优化：我们只校验传入的字段，但外键和名称的唯一性必须保证。

        // 2. 校验名称唯一性 (新名称不能与除了自身以外的其他职位冲突)
        if (positionDetails.getPosName() != null) {
            ResponseEntity<String> validationResult = validatePositionNameConflict(positionDetails.getPosName(), posId);
            if (validationResult != null) return validationResult;
        }

        // 3. 校验外键存在性 (如果 BaseSalaryLevel 字段存在于请求体中)
        if (positionDetails.getBaseSalaryLevel() != null) {
            if (salaryStandardService.getById(positionDetails.getBaseSalaryLevel()) == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("薪酬标准ID [" + positionDetails.getBaseSalaryLevel() + "] 不存在，无法关联！");
            }
        }

        // 4. 确保 ID 存在
        if (positionService.getById(posId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到职位ID：" + posId);
        }

        try {
            if (positionService.updateById(positionDetails)) {
                return ResponseEntity.ok("职位信息更新成功！ID: " + posId);
            } else {
                // 通常只在数据库操作失败时到达
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("职位信息更新失败。");
            }
        } catch (Exception e) {
            // 捕获数据库级别错误 (如非空约束)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("职位信息更新失败: " + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) ---
    @GetMapping
    public ResponseEntity<List<Position>> getAllPositions() {
        List<Position> positions = positionService.list();
        return ResponseEntity.ok(positions);
    }

    // --- 4. 按ID查询接口 (GET) ---
    @GetMapping("/{posId}")
    public ResponseEntity<Position> getPositionById(@PathVariable Integer posId) {
        Position position = positionService.getById(posId);
        if (position == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(position);
    }

    // --- 5. 删除接口 (DELETE) ---
    @DeleteMapping("/{posId}")
    public ResponseEntity<String> deletePosition(@PathVariable Integer posId) {
        // TODO: 实际业务中：需要检查是否有员工关联到此职位，如果有，应拒绝删除。

        if (positionService.removeById(posId)) {
            return ResponseEntity.ok("职位删除成功！ID: " + posId);
        } else {
            // 未找到职位ID，返回 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到职位ID：" + posId);
        }
    }

    // --- 私有方法：校验名称冲突 ---
    private ResponseEntity<String> validatePositionNameConflict(String posName, Integer currentPosId) {
        Position conflictPosition = positionService.getPositionByName(posName);
        if (conflictPosition != null && !conflictPosition.getPosId().equals(currentPosId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的职位名称 [" + posName + "] 已被其他职位占用！");
        }
        return null;
    }
}