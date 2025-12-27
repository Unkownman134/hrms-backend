package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.Position;
import com.gd.hrmsbackend.service.PositionService;
import com.gd.hrmsbackend.service.SalaryStandardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final PositionService positionService;
    private final SalaryStandardService salaryStandardService;

    public PositionController(PositionService positionService, SalaryStandardService salaryStandardService) {
        this.positionService = positionService;
        this.salaryStandardService = salaryStandardService;
    }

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

        if (salaryStandardService.getById(position.getBaseSalaryLevel()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("薪酬标准ID [" + position.getBaseSalaryLevel() + "] 不存在，无法关联！");
        }

        return null;
    }


    @PostMapping
    public ResponseEntity<String> createPosition(@RequestBody Position position) {
        if (position.getPosId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增职位时，职位ID (PosID) 必须为空！");
        }

        ResponseEntity<String> validationResult = validatePosition(position);
        if (validationResult != null) return validationResult;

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

    @PutMapping("/{posId}")
    public ResponseEntity<String> updatePosition(@PathVariable Integer posId, @RequestBody Position positionDetails) {
        positionDetails.setPosId(posId);

        if (positionDetails.getPosName() != null) {
            ResponseEntity<String> validationResult = validatePositionNameConflict(positionDetails.getPosName(), posId);
            if (validationResult != null) return validationResult;
        }

        if (positionDetails.getBaseSalaryLevel() != null) {
            if (salaryStandardService.getById(positionDetails.getBaseSalaryLevel()) == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("薪酬标准ID [" + positionDetails.getBaseSalaryLevel() + "] 不存在，无法关联！");
            }
        }

        if (positionService.getById(posId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到职位ID：" + posId);
        }

        try {
            if (positionService.updateById(positionDetails)) {
                return ResponseEntity.ok("职位信息更新成功！ID: " + posId);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("职位信息更新失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("职位信息更新失败: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Position>> getAllPositions() {
        List<Position> positions = positionService.list();
        return ResponseEntity.ok(positions);
    }

    @GetMapping("/{posId}")
    public ResponseEntity<Position> getPositionById(@PathVariable Integer posId) {
        Position position = positionService.getById(posId);
        if (position == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(position);
    }

    @DeleteMapping("/{posId}")
    public ResponseEntity<String> deletePosition(@PathVariable Integer posId) {
        if (positionService.removeById(posId)) {
            return ResponseEntity.ok("职位删除成功！ID: " + posId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到职位ID：" + posId);
        }
    }

    private ResponseEntity<String> validatePositionNameConflict(String posName, Integer currentPosId) {
        Position conflictPosition = positionService.getPositionByName(posName);
        if (conflictPosition != null && !conflictPosition.getPosId().equals(currentPosId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的职位名称 [" + posName + "] 已被其他职位占用！");
        }
        return null;
    }
}