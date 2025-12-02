package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.Employee;
import com.gd.hrmsbackend.service.DepartmentService;
import com.gd.hrmsbackend.service.EmployeeService;
import com.gd.hrmsbackend.service.PositionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * R10: 员工基本档案信息管理接口
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService; // 假设已存在
    private final PositionService positionService; // 假设已存在

    // 数据库的检查约束值
    private static final List<String> GENDERS = Arrays.asList("男", "女");
    private static final List<String> STATUSES = Arrays.asList("在职", "离职", "休假");

    public EmployeeController(EmployeeService employeeService,
                              DepartmentService departmentService,
                              PositionService positionService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.positionService = positionService;
    }

    // --- 辅助校验方法 ---
    private ResponseEntity<String> validateEmployeeFields(Employee emp) {
        // 必填字段校验
        if (emp.getEmpName() == null || emp.getEmpName().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("员工姓名不能为空！");
        }
        if (emp.getGender() == null || !GENDERS.contains(emp.getGender())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("性别必须为 '男' 或 '女'！");
        }
        if (emp.getJoinDate() == null || emp.getJoinDate().isAfter(LocalDate.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("入职日期不能为空且不能晚于今天！");
        }
        if (emp.getStatus() == null || !STATUSES.contains(emp.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("在职状态必须为 '在职', '离职' 或 '休假'！");
        }

        // 部门外键校验
        if (emp.getDeptId() == null || departmentService.getById(emp.getDeptId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("所属部门ID [" + emp.getDeptId() + "] 无效或不存在！");
        }

        // 职位外键校验
        if (emp.getPosId() == null || positionService.getById(emp.getPosId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("所属职位ID [" + emp.getPosId() + "] 无效或不存在！");
        }

        // 上级经理自引用校验 (如果 ManagerID 存在)
        if (emp.getManagerId() != null) {
            if (employeeService.getById(emp.getManagerId()) == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上级经理ID [" + emp.getManagerId() + "] 不存在！");
            }
        }

        return null;
    }


    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createEmployee(@RequestBody Employee employee) {
        if (employee.getEmpId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增员工时，员工ID (EmpID) 必须为空！");
        }

        // 1. 校验必填字段和外键
        ResponseEntity<String> validationResult = validateEmployeeFields(employee);
        if (validationResult != null) return validationResult;

        // 2. 校验唯一性
        if (employee.getPhone() != null && employeeService.getEmployeeByPhone(employee.getPhone()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("联系电话 [" + employee.getPhone() + "] 已被占用！");
        }
        if (employee.getEmail() != null && employeeService.getEmployeeByEmail(employee.getEmail()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("邮箱 [" + employee.getEmail() + "] 已被占用！");
        }

        try {
            if (employeeService.save(employee)) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("员工档案新增成功！ID: " + employee.getEmpId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("员工档案新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("员工档案新增操作失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT) ---
    @PutMapping("/{empId}")
    public ResponseEntity<String> updateEmployee(@PathVariable Integer empId, @RequestBody Employee employeeDetails) {
        employeeDetails.setEmpId(empId);
        Employee existingEmployee = employeeService.getById(empId);

        if (existingEmployee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到员工ID：" + empId);
        }

        // 1. 校验唯一性冲突 (针对 Phone/Email)
        if (employeeDetails.getPhone() != null) {
            Employee conflict = employeeService.getEmployeeByPhone(employeeDetails.getPhone());
            if (conflict != null && !conflict.getEmpId().equals(empId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("新的联系电话 [" + employeeDetails.getPhone() + "] 已被其他员工占用！");
            }
        }
        if (employeeDetails.getEmail() != null) {
            Employee conflict = employeeService.getEmployeeByEmail(employeeDetails.getEmail());
            if (conflict != null && !conflict.getEmpId().equals(empId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("新的邮箱 [" + employeeDetails.getEmail() + "] 已被其他员工占用！");
            }
        }

        // 2. 校验外键和枚举 (我们只校验请求体中明确传入的字段，未传入的字段保留原值)

        // 检查 ManagerID (不能是自己)
        if (employeeDetails.getManagerId() != null && employeeDetails.getManagerId().equals(empId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上级经理ID不能是员工自己！");
        }

        // 检查外键存在性 (如果字段存在于请求体中)
        if (employeeDetails.getDeptId() != null && departmentService.getById(employeeDetails.getDeptId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("所属部门ID [" + employeeDetails.getDeptId() + "] 无效或不存在！");
        }
        if (employeeDetails.getPosId() != null && positionService.getById(employeeDetails.getPosId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("所属职位ID [" + employeeDetails.getPosId() + "] 无效或不存在！");
        }
        if (employeeDetails.getManagerId() != null && employeeService.getById(employeeDetails.getManagerId()) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("上级经理ID [" + employeeDetails.getManagerId() + "] 不存在！");
        }

        // 检查枚举值
        if (employeeDetails.getGender() != null && !GENDERS.contains(employeeDetails.getGender())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("性别必须为 '男' 或 '女'！");
        }
        if (employeeDetails.getStatus() != null && !STATUSES.contains(employeeDetails.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("在职状态必须为 '在职', '离职' 或 '休假'！");
        }

        try {
            if (employeeService.updateById(employeeDetails)) {
                return ResponseEntity.ok("员工档案信息更新成功！ID: " + empId);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("员工档案信息更新失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("员工档案信息更新失败: " + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) ---
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.list();
        return ResponseEntity.ok(employees);
    }

    // --- 4. 按ID查询接口 (GET) ---
    @GetMapping("/{empId}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Integer empId) {
        Employee employee = employeeService.getById(empId);
        if (employee == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(employee);
    }

    // --- 5. 删除接口 (DELETE) ---
    @DeleteMapping("/{empId}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Integer empId) {
        // **关键点:** 删除员工时，如果该员工是其他员工的 Manager (ManagerID)，
        // 数据库的 ON DELETE SET NULL 约束会自动处理，但在业务层删除需要谨慎。

        // 额外的业务逻辑：检查该员工是否被其他表（如 T_Employee_Schedule）引用，但这里我们依赖数据库的外键处理。

        if (employeeService.removeById(empId)) {
            return ResponseEntity.ok("员工档案删除成功！ID: " + empId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到员工ID：" + empId);
        }
    }
}