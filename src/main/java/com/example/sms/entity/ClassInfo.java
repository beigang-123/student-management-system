package com.example.sms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 班级实体类
 */
@Data
@Entity
@Table(name = "classes")
public class ClassInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 班级名称
     */
    @NotBlank(message = "班级名称不能为空")
    @Column(name = "class_name", unique = true, nullable = false, length = 50)
    private String className;

    /**
     * 专业
     */
    @Column(name = "major", length = 100)
    private String major;

    /**
     * 年级
     */
    @Column(name = "grade", length = 20)
    private String grade;

    /**
     * 班主任
     */
    @Column(name = "head_teacher", length = 50)
    private String headTeacher;

    /**
     * 学生数量
     */
    @Column(name = "student_count")
    private Integer studentCount = 0;

    /**
     * 备注
     */
    @Column(name = "remark", length = 200)
    private String remark;

    /**
     * 是否启用
     */
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
}
