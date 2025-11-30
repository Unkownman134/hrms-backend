package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.Employee;
import com.gd.hrmsbackend.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * GET /api/employees
     * P5: 查询所有员工列表
     */
    @GetMapping
    public ResponseEntity<List<Employee>> listAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    /**
     * GET /api/employees/{id}
     * P5: 根据ID查询单个员工档案
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeDetails(@PathVariable Integer id) {
        Employee employee = employeeService.getEmployeeById(id);
        if (employee != null) {
            return ResponseEntity.ok(employee);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // --- 新增接口：P5 招聘入职处理 (录用) ---
    /**
     * POST /api/employees
     * P5: 新增员工档案
     * @param employee 员工信息 (EmpID 应为空，由数据库自增)
     */
    @PostMapping
    public ResponseEntity<String> addEmployee(@RequestBody Employee employee) {
        if (employeeService.addEmployee(employee)) {
            // 成功创建，返回 201 Created
            return ResponseEntity.status(HttpStatus.CREATED).body("员工档案创建成功！");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("员工档案创建失败。");
        }
    }

    // --- 修改接口：P5 员工信息维护 ---
    /**
     * PUT /api/employees/{id}
     * P5: 修改员工档案信息
     * @param id 员工ID
     * @param employee 更新后的员工信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateEmployee(@PathVariable Integer id, @RequestBody Employee employee) {
        // 确保路径中的 ID 和请求体中的 ID 一致
        employee.setEmpId(id);
        if (employeeService.updateEmployee(employee)) {
            return ResponseEntity.ok("员工档案更新成功！");
        } else {
            // 如果更新失败，可能是 ID 不存在
            return ResponseEntity.notFound().build();
        }
    }

    // --- 删除接口：P5 员工离职/删除 ---
    /**
     * DELETE /api/employees/{id}
     * P5: 删除员工档案
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Integer id) {
        if (employeeService.deleteEmployee(id)) {
            // 成功删除，返回 204 No Content
            return ResponseEntity.noContent().build();
        } else {
            // 如果删除失败，可能是 ID 不存在
            return ResponseEntity.notFound().build();
        }
    }
}