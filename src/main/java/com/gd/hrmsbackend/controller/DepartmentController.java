package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.Department;
import com.gd.hrmsbackend.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    public ResponseEntity<String> createDepartment(@RequestBody Department department) {
        if (department.getDeptId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增部门时，部门ID (DeptID) 必须为空！");
        }

        if (department.getDeptName() == null || department.getDeptName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("部门名称不能为空！");
        }

        if (departmentService.getDepartmentByName(department.getDeptName()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("部门名称 [" + department.getDeptName() + "] 已存在，请勿重复新增！");
        }

        try {
            if (departmentService.save(department)) {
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

    @PutMapping("/{deptId}")
    public ResponseEntity<String> updateDepartment(@PathVariable Integer deptId, @RequestBody Department departmentDetails) {
        if (departmentDetails.getDeptId() != null && !departmentDetails.getDeptId().equals(deptId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("路径中的部门ID与请求体中的ID不一致！");
        }
        departmentDetails.setDeptId(deptId);

        if (departmentDetails.getDeptName() == null || departmentDetails.getDeptName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("部门名称不能为空！");
        }

        Department conflictDept = departmentService.getDepartmentByName(departmentDetails.getDeptName());
        if (conflictDept != null && !conflictDept.getDeptId().equals(deptId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("新的部门名称 [" + departmentDetails.getDeptName() + "] 已被其他部门占用！");
        }

        try {
            if (departmentService.updateById(departmentDetails)) {
                if (departmentService.getById(deptId) == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到部门ID：" + deptId);
                }
                return ResponseEntity.ok("部门信息更新成功！ID: " + deptId);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到部门ID：" + deptId);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("部门信息更新操作失败: " + e.getMessage());
        }
    }


    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        List<Department> departments = departmentService.list();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{deptId}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Integer deptId) {
        Department department = departmentService.getById(deptId);
        if (department == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(department);
    }

    @DeleteMapping("/{deptId}")
    public ResponseEntity<String> deleteDepartment(@PathVariable Integer deptId) {

        if (departmentService.removeById(deptId)) {
            return ResponseEntity.ok("部门删除成功！ID: " + deptId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到部门ID：" + deptId);
        }
    }
}