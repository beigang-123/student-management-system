package com.example.sms.repository;

import com.example.sms.entity.ClassInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 班级数据访问接口
 */
@Repository
public interface ClassInfoRepository extends JpaRepository<ClassInfo, Long> {

    /**
     * 根据班级名称查找
     */
    Optional<ClassInfo> findByClassName(String className);

    /**
     * 检查班级名称是否存在
     */
    boolean existsByClassName(String className);

    /**
     * 根据专业查找班级
     */
    List<ClassInfo> findByMajor(String major);

    /**
     * 根据年级查找班级
     */
    List<ClassInfo> findByGrade(String grade);
}
