package com.example.sms.repository;

import com.example.sms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * 根据学号查找学生
     */
    Optional<Student> findByStudentNumber(String studentNumber);

    /**
     * 根据姓名模糊查询
     */
    List<Student> findByNameContaining(String name);

    /**
     * 根据专业查询
     */
    List<Student> findByMajor(String major);

    /**
     * 根据班级查询
     */
    List<Student> findByClassName(String className);

    /**
     * 检查学号是否存在
     */
    boolean existsByStudentNumber(String studentNumber);
}
