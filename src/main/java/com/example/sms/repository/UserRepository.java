package com.example.sms.repository;

import com.example.sms.entity.User;
import com.example.sms.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 根据学号查找用户
     */
    Optional<User> findByStudentNumber(String studentNumber);

    /**
     * 根据角色查找用户
     */
    List<User> findByRole(Role role);
}
