package com.example.sms.controller;

import com.example.sms.common.Result;
import com.example.sms.entity.User;
import com.example.sms.enums.Role;
import com.example.sms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * 获取所有用户
     */
    @GetMapping
    public Result<List<User>> getAllUsers() {
        log.info("获取所有用户请求");
        List<User> users = userService.getAllUsers();
        // 移除密码字段
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    /**
     * 根据角色获取用户
     */
    @GetMapping("/role/{role}")
    public Result<List<User>> getUsersByRole(@PathVariable String role) {
        log.info("获取角色用户请求: role={}", role);
        Role roleEnum = Role.valueOf(role);
        List<User> users = userService.getUsersByRole(roleEnum);
        // 移除密码字段
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        log.info("获取用户请求: id={}", id);
        User user = userService.getUserById(id);
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public Result<User> createUser(@Valid @RequestBody User user) {
        log.info("创建用户请求: username={}", user.getUsername());
        User created = userService.createUser(user);
        created.setPassword(null);
        return Result.success("用户创建成功", created);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        log.info("更新用户请求: id={}", id);
        User updated = userService.updateUser(id, user);
        updated.setPassword(null);
        return Result.success("用户更新成功", updated);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        log.info("删除用户请求: id={}", id);
        userService.deleteUser(id);
        return Result.success("用户删除成功", null);
    }
}
