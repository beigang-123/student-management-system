package com.example.sms.service;

import com.example.sms.entity.ClassInfo;
import com.example.sms.exception.BusinessException;
import com.example.sms.repository.ClassInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 班级服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClassInfoService {

    private final ClassInfoRepository classInfoRepository;

    /**
     * 创建班级
     */
    @Transactional
    public ClassInfo createClass(ClassInfo classInfo) {
        log.info("创建班级: {}", classInfo);

        // 检查班级名称是否已存在
        if (classInfoRepository.existsByClassName(classInfo.getClassName())) {
            throw new BusinessException("班级名称已存在: " + classInfo.getClassName());
        }

        return classInfoRepository.save(classInfo);
    }

    /**
     * 根据ID查询班级
     */
    public ClassInfo getClassById(Long id) {
        log.info("查询班级: id={}", id);
        return classInfoRepository.findById(id)
                .orElseThrow(() -> new BusinessException("班级不存在: id=" + id));
    }

    /**
     * 查询所有班级
     */
    public List<ClassInfo> getAllClasses() {
        log.info("查询所有班级");
        return classInfoRepository.findAll();
    }

    /**
     * 根据专业查询班级
     */
    public List<ClassInfo> getClassesByMajor(String major) {
        log.info("按专业查询班级: major={}", major);
        return classInfoRepository.findByMajor(major);
    }

    /**
     * 根据年级查询班级
     */
    public List<ClassInfo> getClassesByGrade(String grade) {
        log.info("按年级查询班级: grade={}", grade);
        return classInfoRepository.findByGrade(grade);
    }

    /**
     * 更新班级
     */
    @Transactional
    public ClassInfo updateClass(Long id, ClassInfo classDetails) {
        log.info("更新班级: id={}, details={}", id, classDetails);

        ClassInfo classInfo = getClassById(id);

        // 检查班级名称是否被其他班级使用
        if (!classInfo.getClassName().equals(classDetails.getClassName()) &&
            classInfoRepository.existsByClassName(classDetails.getClassName())) {
            throw new BusinessException("班级名称已存在: " + classDetails.getClassName());
        }

        // 更新字段
        classInfo.setClassName(classDetails.getClassName());
        classInfo.setMajor(classDetails.getMajor());
        classInfo.setGrade(classDetails.getGrade());
        classInfo.setHeadTeacher(classDetails.getHeadTeacher());
        classInfo.setStudentCount(classDetails.getStudentCount());
        classInfo.setRemark(classDetails.getRemark());
        classInfo.setEnabled(classDetails.getEnabled());

        return classInfoRepository.save(classInfo);
    }

    /**
     * 删除班级
     */
    @Transactional
    public void deleteClass(Long id) {
        log.info("删除班级: id={}", id);

        if (!classInfoRepository.existsById(id)) {
            throw new BusinessException("班级不存在: id=" + id);
        }

        classInfoRepository.deleteById(id);
    }
}
