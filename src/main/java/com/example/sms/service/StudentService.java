package com.example.sms.service;

import com.example.sms.entity.Student;
import com.example.sms.entity.User;
import com.example.sms.enums.Role;
import com.example.sms.exception.BusinessException;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 创建学生（同时创建用户账号）
     */
    @Transactional
    public Student createStudent(Student student) {
        log.info("创建学生: {}", student);

        // 检查学号是否已存在
        if (studentRepository.existsByStudentNumber(student.getStudentNumber())) {
            throw new BusinessException("学号已存在: " + student.getStudentNumber());
        }

        // 保存学生信息
        Student savedStudent = studentRepository.save(student);

        // 自动创建对应的用户账号
        createStudentUser(savedStudent);

        return savedStudent;
    }

    /**
     * 为学生创建用户账号
     */
    private void createStudentUser(Student student) {
        // 检查用户是否已存在
        if (userRepository.existsByUsername(student.getStudentNumber())) {
            log.info("用户账号已存在，跳过创建: {}", student.getStudentNumber());
            return;
        }

        User user = new User();
        user.setUsername(student.getStudentNumber()); // 使用学号作为用户名
        user.setPassword(passwordEncoder.encode("123456")); // 默认密码123456
        user.setName(student.getName());
        user.setRole(Role.STUDENT);
        user.setStudentNumber(student.getStudentNumber());
        user.setEnabled(true);

        userRepository.save(user);
        log.info("自动创建学生账号成功: 学号={}, 姓名={}", student.getStudentNumber(), student.getName());
    }

    /**
     * 根据ID查询学生
     */
    public Student getStudentById(Long id) {
        log.info("查询学生: id={}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("学生不存在: id=" + id));
    }

    /**
     * 根据学号查询学生
     */
    public Student getStudentByStudentNumber(String studentNumber) {
        log.info("查询学生: studentNumber={}", studentNumber);
        return studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new BusinessException("学生不存在: studentNumber=" + studentNumber));
    }

    /**
     * 查询所有学生
     */
    public List<Student> getAllStudents() {
        log.info("查询所有学生");
        return studentRepository.findAll();
    }

    /**
     * 根据姓名模糊查询
     */
    public List<Student> searchStudentsByName(String name) {
        log.info("按姓名搜索学生: name={}", name);
        return studentRepository.findByNameContaining(name);
    }

    /**
     * 根据专业查询
     */
    public List<Student> getStudentsByMajor(String major) {
        log.info("按专业查询学生: major={}", major);
        return studentRepository.findByMajor(major);
    }

    /**
     * 根据班级查询
     */
    public List<Student> getStudentsByClassName(String className) {
        log.info("按班级查询学生: className={}", className);
        return studentRepository.findByClassName(className);
    }

    /**
     * 更新学生信息
     */
    @Transactional
    public Student updateStudent(Long id, Student studentDetails) {
        log.info("更新学生: id={}, details={}", id, studentDetails);

        Student student = getStudentById(id);

        // 更新字段（允许修改学号）
        student.setStudentNumber(studentDetails.getStudentNumber());
        student.setName(studentDetails.getName());
        student.setGender(studentDetails.getGender());
        student.setAge(studentDetails.getAge());
        student.setMajor(studentDetails.getMajor());
        student.setClassName(studentDetails.getClassName());
        student.setEmail(studentDetails.getEmail());
        student.setPhone(studentDetails.getPhone());
        student.setAddress(studentDetails.getAddress());

        Student savedStudent = studentRepository.save(student);

        // 同步更新用户账号的姓名和学号
        updateUserAccount(student);

        return savedStudent;
    }

    /**
     * 同步更新学生对应的用户账号
     */
    private void updateUserAccount(Student student) {
        userRepository.findByStudentNumber(student.getStudentNumber()).ifPresent(user -> {
            user.setName(student.getName());
            userRepository.save(user);
            log.info("同步更新用户账号: 学号={}, 新姓名={}", student.getStudentNumber(), student.getName());
        });
    }

    /**
     * 删除学生
     */
    @Transactional
    public void deleteStudent(Long id) {
        log.info("删除学生: id={}", id);

        if (!studentRepository.existsById(id)) {
            throw new BusinessException("学生不存在: id=" + id);
        }

        studentRepository.deleteById(id);
    }

    /**
     * 批量删除学生
     */
    @Transactional
    public void deleteStudents(List<Long> ids) {
        log.info("批量删除学生: ids={}", ids);
        studentRepository.deleteAllById(ids);
    }

    /**
     * 为所有现有学生创建用户账号（修复数据）
     */
    @Transactional
    public int createMissingUserAccounts() {
        log.info("开始为现有学生创建用户账号");

        List<Student> allStudents = studentRepository.findAll();
        int createdCount = 0;

        for (Student student : allStudents) {
            // 检查该学生是否已有用户账号
            if (!userRepository.existsByUsername(student.getStudentNumber())) {
                createStudentUser(student);
                createdCount++;
            }
        }

        log.info("完成！共创建了 {} 个用户账号", createdCount);
        return createdCount;
    }
}
