package com.gd.hrmsbackend.controller;

import com.gd.hrmsbackend.model.entity.User;
import com.gd.hrmsbackend.service.EmployeeService;
import com.gd.hrmsbackend.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, EmployeeService employeeService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    private ResponseEntity<String> validateUserFields(User user, boolean isNew) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("登录名 (Username) 不能为空！");
        }
        if (user.getRoleId() == null || user.getRoleId() <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("角色ID (RoleID) 不能为空且必须大于零！");
        }

        if (isNew && (user.getRawPassword() == null || user.getRawPassword().trim().isEmpty())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增用户时，明文密码 (rawPassword) 不能为空！");
        }

        if (user.getEmpId() != null) {
            if (employeeService.getById(user.getEmpId()) == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("关联员工ID [" + user.getEmpId() + "] 不存在！");
            }
        }

        return null;
    }

    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody User user) {
        if (user.getUserId() != null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("新增用户时，用户ID (UserID) 必须为空！");
        }

        ResponseEntity<String> validationResult = validateUserFields(user, true);
        if (validationResult != null) return validationResult;

        if (userService.getUserByUsername(user.getUsername()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("登录名 [" + user.getUsername() + "] 已被占用！");
        }
        if (user.getEmpId() != null && userService.getUserByEmpId(user.getEmpId()) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("员工ID [" + user.getEmpId() + "] 已被其他用户账号关联！");
        }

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

    @PutMapping("/{userId}")
    public ResponseEntity<String> updateUser(@PathVariable Integer userId, @RequestBody User userDetails) {
        userDetails.setUserId(userId);

        User existingUser = userService.getById(userId);
        if (existingUser == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到用户ID：" + userId);
        }

        ResponseEntity<String> validationResult = validateUserFields(userDetails, false);
        if (validationResult != null && validationResult.getStatusCode() != HttpStatus.BAD_REQUEST) {
            return validationResult;
        }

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

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.list();
        users.forEach(user -> user.setPasswordHash(null));
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Integer userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        user.setPasswordHash(null);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Integer userId) {
        if (userService.removeById(userId)) {
            return ResponseEntity.ok("用户账号删除成功！UserID: " + userId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("未找到用户ID：" + userId);
        }
    }
}