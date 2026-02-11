package com.example.sms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩实体类
 */
@Data
@Entity
@Table(name = "grades")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    @Column(name = "student_number", nullable = false, length = 20)
    private String studentNumber;

    /**
     * 学生姓名
     */
    @NotBlank(message = "学生姓名不能为空")
    @Column(name = "student_name", nullable = false, length = 50)
    private String studentName;

    /**
     * 课程名称
     */
    @NotBlank(message = "课程名称不能为空")
    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

    /**
     * 成绩
     */
    @DecimalMin(value = "0.0", message = "成绩不能为负数")
    @Column(name = "score", nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    /**
     * 学期
     */
    @NotBlank(message = "学期不能为空")
    @Column(name = "semester", nullable = false, length = 20)
    private String semester;

    /**
     * 学年
     */
    @NotBlank(message = "学年不能为空")
    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}
