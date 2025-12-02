package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.Department;
import com.gd.hrmsbackend.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * R7: 部门信息管理接口 (最终修正：基于ID的CRUD)
 * 负责部门的增、改(ID)、删(ID)、查操作。
 */
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // --- 1. 新增接口 (POST /api/departments) ---
    /**
     * 新增部门。
     * 期望接收单个 JSON 对象 (非数组)。
     */
    @PostMapping
    public ResponseEntity<String> createDepartment(@RequestBody Department department) {
        // 1. 新增操作，必须确保 DeptID 为空
        if (department.getDeptId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增部门时，部门ID (DeptID) 必须为空！");
        }

        // 2. 校验必填字段
        if (department.getDeptName() == null || department.getDeptName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("部门名称不能为空！");
        }

        // 3. 校验部门名称唯一性
        if (departmentService.getDepartmentByName(department.getDeptName()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("部门名称 [" + department.getDeptName() + "] 已存在，请勿重复新增！");
        }

        try {
            if (departmentService.save(department)) {
                // 成功新增后，MyBatis-Plus 会回写 DeptID
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("部门新增成功！ID: " + department.getDeptId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("部门新增操作失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("部门新增操作失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT /api/departments/{deptId}) ---
    /**
     * 根据部门ID修改部门信息。
     * 必须是 PUT 方法，路径中包含 ID。
     */
    @PutMapping("/{deptId}")
    public ResponseEntity<String> updateDepartment(@PathVariable Integer deptId, @RequestBody Department departmentDetails) {
        // 1. 确保路径ID和请求体ID一致，并校验ID存在
        if (departmentDetails.getDeptId() != null && !departmentDetails.getDeptId().equals(deptId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("路径中的部门ID与请求体中的ID不一致！");
        }
        departmentDetails.setDeptId(deptId); // 强制使用路径中的ID

        // 2. 校验必填字段 (至少名称不为空)
        if (departmentDetails.getDeptName() == null || departmentDetails.getDeptName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("部门名称不能为空！");
        }

        // 3. 校验部门名称唯一性 (新名称不能与除了自身以外的其他部门冲突)
        Department conflictDept = departmentService.getDepartmentByName(departmentDetails.getDeptName());
        if (conflictDept != null && !conflictDept.getDeptId().equals(deptId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的部门名称 [" + departmentDetails.getDeptName() + "] 已被其他部门占用！");
        }

        try {
            if (departmentService.updateById(departmentDetails)) {
                // 4. 检查是否真的更新了记录（如果 ID 不存在，updateById 返回 false）
                if (departmentService.getById(deptId) == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到部门ID：" + deptId);
                }
                return ResponseEntity.ok("部门信息更新成功！ID: " + deptId);
            } else {
                // 5. 某些情况下 updateById 返回 true/false，但为了稳妥，我们再次检查 404
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到部门ID：" + deptId);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("部门信息更新操作失败: " + e.getMessage());
        }
    }


    // --- 3. 查询所有接口 (GET /api/departments) ---
    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        List<Department> departments = departmentService.list();
        return ResponseEntity.ok(departments);
    }

    // --- 4. 按ID查询接口 (GET /api/departments/{deptId}) ---
    @GetMapping("/{deptId}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Integer deptId) {
        Department department = departmentService.getById(deptId);
        if (department == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(department);
    }

    // --- 5. 删除接口 (DELETE /api/departments/{deptId}) ---
    @DeleteMapping("/{deptId}")
    public ResponseEntity<String> deleteDepartment(@PathVariable Integer deptId) {

        if (departmentService.removeById(deptId)) {
            return ResponseEntity.ok("部门删除成功！ID: " + deptId);
        } else {
            // 未找到部门ID，返回 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到部门ID：" + deptId);
        }
    }
}