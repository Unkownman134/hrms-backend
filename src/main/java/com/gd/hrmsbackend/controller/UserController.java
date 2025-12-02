package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.User;
import com.gd.hrmsbackend.service.EmployeeService;
import com.gd.hrmsbackend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder; // 引入密码编码器
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * R11: 系统用户账号信息管理接口
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder; // 注入密码编码器

    public UserController(UserService userService, EmployeeService employeeService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    // --- 辅助校验和处理方法 ---
    private ResponseEntity<String> validateUserFields(User user, boolean isNew) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("登录名 (Username) 不能为空！");
        }
        if (user.getRoleId() == null || user.getRoleId() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("角色ID (RoleID) 不能为空且必须大于零！");
        }

        // 新增时必须提供密码，修改时可以不提供（即不修改密码）
        if (isNew && (user.getRawPassword() == null || user.getRawPassword().trim().isEmpty())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增用户时，明文密码 (rawPassword) 不能为空！");
        }

        // EmpID 外键校验 (如果提供)
        if (user.getEmpId() != null) {
            if (employeeService.getById(user.getEmpId()) == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("关联员工ID [" + user.getEmpId() + "] 不存在！");
            }
        }

        return null;
    }

    // --- 1. 新增接口 (POST) ---
    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody User user) {
        if (user.getUserId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增用户时，用户ID (UserID) 必须为空！");
        }

        // 1. 校验必填字段和外键
        ResponseEntity<String> validationResult = validateUserFields(user, true);
        if (validationResult != null) return validationResult;

        // 2. 校验唯一性
        if (userService.getUserByUsername(user.getUsername()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("登录名 [" + user.getUsername() + "] 已被占用！");
        }
        if (user.getEmpId() != null && userService.getUserByEmpId(user.getEmpId()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("员工ID [" + user.getEmpId() + "] 已被其他用户账号关联！");
        }

        // 3. 密码处理：明文转哈希
        String hashedPassword = passwordEncoder.encode(user.getRawPassword());
        user.setPasswordHash(hashedPassword);

        try {
            if (userService.save(user)) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("用户账号新增成功！UserID: " + user.getUserId());
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("用户账号新增失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("用户账号新增操作失败: " + e.getMessage());
        }
    }

    // --- 2. 修改接口 (PUT) ---
    @PutMapping("/{userId}")
    public ResponseEntity<String> updateUser(@PathVariable Integer userId, @RequestBody User userDetails) {
        userDetails.setUserId(userId);

        User existingUser = userService.getById(userId);
        if (existingUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到用户ID：" + userId);
        }

        // 1. 校验基本字段和外键 (非强制必填，只校验传入的字段)
        ResponseEntity<String> validationResult = validateUserFields(userDetails, false);
        if (validationResult != null && validationResult.getStatusCode() != HttpStatus.BAD_REQUEST) {
            // 只有当外键校验失败时才返回错误，否则继续执行
            return validationResult;
        }

        // 2. 校验唯一性冲突
        if (userDetails.getUsername() != null) {
            User conflict = userService.getUserByUsername(userDetails.getUsername());
            if (conflict != null && !conflict.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("新的登录名 [" + userDetails.getUsername() + "] 已被其他用户占用！");
            }
        }
        if (userDetails.getEmpId() != null) {
            User conflict = userService.getUserByEmpId(userDetails.getEmpId());
            if (conflict != null && !conflict.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("员工ID [" + userDetails.getEmpId() + "] 已被其他用户账号关联！");
            }
        }

        // 3. 密码处理：如果客户端提供了明文密码，则进行哈希
        if (userDetails.getRawPassword() != null && !userDetails.getRawPassword().trim().isEmpty()) {
            String hashedPassword = passwordEncoder.encode(userDetails.getRawPassword());
            userDetails.setPasswordHash(hashedPassword);
        }

        try {
            if (userService.updateById(userDetails)) {
                return ResponseEntity.ok("用户账号信息更新成功！UserID: " + userId);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("用户账号信息更新失败。");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("用户账号信息更新失败: " + e.getMessage());
        }
    }

    // --- 3. 查询所有接口 (GET) ---
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.list();
        // ⚠️ 注意：出于安全考虑，返回给客户端时应将 PasswordHash 字段设为 null
        users.forEach(user -> user.setPasswordHash(null));
        return ResponseEntity.ok(users);
    }

    // --- 4. 按ID查询接口 (GET) ---
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Integer userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        // ⚠️ 隐藏密码哈希
        user.setPasswordHash(null);
        return ResponseEntity.ok(user);
    }

    // --- 5. 删除接口 (DELETE) ---
    @DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Integer userId) {
        if (userService.removeById(userId)) {
            return ResponseEntity.ok("用户账号删除成功！UserID: " + userId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到用户ID：" + userId);
        }
    }
}