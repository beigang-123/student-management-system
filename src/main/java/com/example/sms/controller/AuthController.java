package com.example.sms.controller;

import com.example.sms.common.Result;
import com.example.sms.dto.ChangePasswordRequest;
import com.example.sms.dto.LoginRequest;
import com.example.sms.dto.LoginResponse;
import com.example.sms.entity.User;
import com.example.sms.enums.Role;
import com.example.sms.service.UserService;
import com.example.sms.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("登录请求: identifier={}, role={}", loginRequest.getUsername(), loginRequest.getRole());

        // 将角色字符串转换为枚举
        Role role = Role.valueOf(loginRequest.getRole());

        // 登录验证（学生使用学号，其他角色使用用户名）
        String token = userService.login(loginRequest.getUsername(), loginRequest.getPassword(), role);

        // 根据角色获取用户信息
        User user;
        if (role == Role.STUDENT) {
            user = userService.getUserByStudentNumber(loginRequest.getUsername());
        } else {
            user = userService.getUserByUsername(loginRequest.getUsername());
        }

        // 验证角色是否匹配
        if (!user.getRole().name().equals(loginRequest.getRole())) {
            return Result.error("角色不匹配");
        }

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setName(user.getName());
        response.setRole(user.getRole().name());
        response.setStudentNumber(user.getStudentNumber());
        response.setClassName(user.getClassName());

        return Result.success("登录成功", response);
    }

    /**
     * 验证Token
     */
    @GetMapping("/validate")
    public Result<LoginResponse> validateToken(@RequestHeader("Authorization") String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.getUsernameFromToken(token);
                String role = jwtUtil.getRoleFromToken(token);
                String name = jwtUtil.getNameFromToken(token);

                LoginResponse response = new LoginResponse();
                response.setToken(token);
                response.setUsername(username);
                response.setName(name);
                response.setRole(role);
                return Result.success("Token有效", response);
            }
        }
        return Result.error("Token无效");
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public Result<String> changePassword(
            @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        log.info("收到修改密码请求，authorization: {}", authorization);

        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            log.info("提取的token: {}", token);

            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.getUsernameFromToken(token);
                log.info("从token中获取的用户名: {}", username);

                userService.changePassword(username, request.getCurrentPassword(), request.getNewPassword());
                return Result.success("密码修改成功", null);
            } else {
                log.warn("Token验证失败");
                return Result.error("Token无效");
            }
        } else {
            log.warn("Authorization header为空或格式不正确");
            return Result.error("Token无效");
        }
    }
}
