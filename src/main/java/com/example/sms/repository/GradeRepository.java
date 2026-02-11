package com.example.sms.repository;

import com.example.sms.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 成绩数据访问接口
 */
@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    /**
     * 根据学号查找成绩
     */
    List<Grade> findByStudentNumber(String studentNumber);

    /**
     * 根据课程名称查找成绩
     */
    List<Grade> findByCourseName(String courseName);

    /**
     * 根据学号和学年学期查找成绩
     */
    List<Grade> findByStudentNumberAndAcademicYearAndSemester(
        String studentNumber,
        String academicYear,
        String semester
    );

    /**
     * 根据学年查找成绩
     */
    List<Grade> findByAcademicYear(String academicYear);

    /**
     * 检查是否存在相同学号、课程、学年、学期的成绩
     */
    boolean existsByStudentNumberAndCourseNameAndAcademicYearAndSemester(
        String studentNumber,
        String courseName,
        String academicYear,
        String semester
    );

    /**
     * 检查是否存在相同学号、课程、学年、学期的成绩（排除指定ID）
     */
    boolean existsByStudentNumberAndCourseNameAndAcademicYearAndSemesterAndIdNot(
        String studentNumber,
        String courseName,
        String academicYear,
        String semester,
        Long id
    );

    /**
     * 获取成绩统计信息
     */
    @Query("SELECT AVG(g.score) FROM Grade g")
    Double getAverageScore();

    @Query("SELECT MAX(g.score) FROM Grade g")
    Double getMaxScore();

    @Query("SELECT MIN(g.score) FROM Grade g")
    Double getMinScore();

    @Query("SELECT COUNT(g) FROM Grade g WHERE g.score >= 60")
    Long countPassingGrades();

    @Query("SELECT COUNT(g) FROM Grade g")
    Long countTotalGrades();
}
