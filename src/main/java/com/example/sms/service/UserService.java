package com.example.sms.service;

import com.example.sms.entity.User;
import com.example.sms.enums.Role;
import com.example.sms.exception.BusinessException;
import com.example.sms.repository.UserRepository;
import com.example.sms.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录
     * @param identifier 用户名或学号
     * @param password 密码
     * @param role 角色（用于确定查找方式）
     */
    public String login(String identifier, String password, Role role) {
        log.info("用户登录请求: identifier={}, role={}", identifier, role);

        User user;

        // 学生使用学号登录，其他角色使用用户名登录
        if (role == Role.STUDENT) {
            user = userRepository.findByStudentNumber(identifier)
                    .orElseThrow(() -> new BusinessException("学号或密码错误"));
        } else {
            user = userRepository.findByUsername(identifier)
                    .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        }

        if (!user.getEnabled()) {
            throw new BusinessException("账户已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(role == Role.STUDENT ? "学号或密码错误" : "用户名或密码错误");
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), user.getName());

        log.info("用户登录成功: identifier={}, role={}", identifier, user.getRole());

        return token;
    }

    /**
     * 根据用户名查找用户
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在: " + username));
    }

    /**
     * 根据学号查找用户
     */
    public User getUserByStudentNumber(String studentNumber) {
        return userRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new BusinessException("学号不存在: " + studentNumber));
    }

    /**
     * 创建用户（注册）
     */
    public User createUser(User user) {
        log.info("创建用户: username={}", user.getUsername());

        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BusinessException("用户名已存在: " + user.getUsername());
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        log.info("获取所有用户");
        return userRepository.findAll();
    }

    /**
     * 根据角色获取用户
     */
    public List<User> getUsersByRole(Role role) {
        log.info("获取角色用户: role={}", role);
        return userRepository.findByRole(role);
    }

    /**
     * 根据ID获取用户
     */
    public User getUserById(Long id) {
        log.info("获取用户: id={}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在: id=" + id));
    }

    /**
     * 更新用户
     */
    public User updateUser(Long id, User userDetails) {
        log.info("更新用户: id={}, details={}", id, userDetails);

        User user = getUserById(id);

        // 更新字段
        user.setName(userDetails.getName());
        user.setRole(userDetails.getRole());
        user.setStudentNumber(userDetails.getStudentNumber());
        user.setClassName(userDetails.getClassName());
        user.setEnabled(userDetails.getEnabled());

        // 如果提供了新密码，则更新密码
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }

        return userRepository.save(user);
    }

    /**
     * 删除用户
     */
    public void deleteUser(Long id) {
        log.info("删除用户: id={}", id);

        if (!userRepository.existsById(id)) {
            throw new BusinessException("用户不存在: id=" + id);
        }

        userRepository.deleteById(id);
    }

    /**
     * 修改密码
     * @param username 用户名
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     */
    public void changePassword(String username, String currentPassword, String newPassword) {
        log.info("修改密码请求: username={}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // 验证当前密码
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessException("当前密码错误");
        }

        // 更新为新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("密码修改成功: username={}", username);
    }
}
