package com.example.sms.service;

import com.example.sms.entity.Grade;
import com.example.sms.exception.BusinessException;
import com.example.sms.repository.GradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成绩服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;

    /**
     * 创建成绩
     */
    @Transactional
    public Grade createGrade(Grade grade) {
        log.info("创建成绩: {}", grade);

        // 检查是否已存在相同学号、课程、学年、学期的成绩
        if (gradeRepository.existsByStudentNumberAndCourseNameAndAcademicYearAndSemester(
                grade.getStudentNumber(),
                grade.getCourseName(),
                grade.getAcademicYear(),
                grade.getSemester())) {
            throw new BusinessException("该学生在此课程、学年、学期的成绩已存在");
        }

        return gradeRepository.save(grade);
    }

    /**
     * 根据ID查询成绩
     */
    public Grade getGradeById(Long id) {
        log.info("查询成绩: id={}", id);
        return gradeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("成绩不存在: id=" + id));
    }

    /**
     * 查询所有成绩
     */
    public List<Grade> getAllGrades() {
        log.info("查询所有成绩");
        return gradeRepository.findAll();
    }

    /**
     * 根据学号查询成绩
     */
    public List<Grade> getGradesByStudentNumber(String studentNumber) {
        log.info("查询学生成绩: studentNumber={}", studentNumber);
        return gradeRepository.findByStudentNumber(studentNumber);
    }

    /**
     * 根据课程名称查询成绩
     */
    public List<Grade> getGradesByCourseName(String courseName) {
        log.info("查询课程成绩: courseName={}", courseName);
        return gradeRepository.findByCourseName(courseName);
    }

    /**
     * 根据学年查询成绩
     */
    public List<Grade> getGradesByAcademicYear(String academicYear) {
        log.info("查询学年成绩: academicYear={}", academicYear);
        return gradeRepository.findByAcademicYear(academicYear);
    }

    /**
     * 更新成绩
     */
    @Transactional
    public Grade updateGrade(Long id, Grade gradeDetails) {
        log.info("更新成绩: id={}, details={}", id, gradeDetails);

        Grade grade = getGradeById(id);

        // 检查是否与其他记录重复（排除当前记录）
        if (gradeRepository.existsByStudentNumberAndCourseNameAndAcademicYearAndSemesterAndIdNot(
                gradeDetails.getStudentNumber(),
                gradeDetails.getCourseName(),
                gradeDetails.getAcademicYear(),
                gradeDetails.getSemester(),
                id)) {
            throw new BusinessException("该学生在此课程、学年、学期的成绩已存在");
        }

        // 更新字段
        grade.setStudentNumber(gradeDetails.getStudentNumber());
        grade.setStudentName(gradeDetails.getStudentName());
        grade.setCourseName(gradeDetails.getCourseName());
        grade.setScore(gradeDetails.getScore());
        grade.setSemester(gradeDetails.getSemester());
        grade.setAcademicYear(gradeDetails.getAcademicYear());
        grade.setRemark(gradeDetails.getRemark());

        return gradeRepository.save(grade);
    }

    /**
     * 删除成绩
     */
    @Transactional
    public void deleteGrade(Long id) {
        log.info("删除成绩: id={}", id);

        if (!gradeRepository.existsById(id)) {
            throw new BusinessException("成绩不存在: id=" + id);
        }

        gradeRepository.deleteById(id);
    }

    /**
     * 批量删除成绩
     */
    @Transactional
    public void deleteGrades(List<Long> ids) {
        log.info("批量删除成绩: ids={}", ids);
        gradeRepository.deleteAllById(ids);
    }

    /**
     * 获取成绩统计信息
     */
    public GradeStatistics getStatistics() {
        log.info("获取成绩统计信息");

        Double avgScore = gradeRepository.getAverageScore();
        Double maxScore = gradeRepository.getMaxScore();
        Double minScore = gradeRepository.getMinScore();
        Long passingCount = gradeRepository.countPassingGrades();
        Long totalCount = gradeRepository.countTotalGrades();

        return new GradeStatistics(
            totalCount != null ? totalCount : 0,
            avgScore != null ? BigDecimal.valueOf(avgScore) : BigDecimal.ZERO,
            maxScore != null ? BigDecimal.valueOf(maxScore) : BigDecimal.ZERO,
            minScore != null ? BigDecimal.valueOf(minScore) : BigDecimal.ZERO,
            passingCount != null ? passingCount : 0,
            totalCount != null && totalCount > 0 ?
                (passingCount != null ? (passingCount * 100.0 / totalCount) : 0.0) : 0.0
        );
    }

    /**
     * 成绩统计信息DTO
     */
    public record GradeStatistics(
        Long totalCount,
        BigDecimal averageScore,
        BigDecimal maxScore,
        BigDecimal minScore,
        Long passingCount,
        Double passRate
    ) {}
}
