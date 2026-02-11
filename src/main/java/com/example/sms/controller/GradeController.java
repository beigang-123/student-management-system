package com.example.sms.controller;

import com.example.sms.common.Result;
import com.example.sms.entity.Grade;
import com.example.sms.service.GradeService;
import com.example.sms.util.ExcelExportUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 成绩管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GradeController {

    private final GradeService gradeService;

    /**
     * 创建成绩
     */
    @PostMapping
    public Result<Grade> createGrade(@Valid @RequestBody Grade grade) {
        log.info("创建成绩请求: {}", grade);
        Grade created = gradeService.createGrade(grade);
        return Result.success("成绩创建成功", created);
    }

    /**
     * 根据ID查询成绩
     */
    @GetMapping("/{id}")
    public Result<Grade> getGradeById(@PathVariable Long id) {
        log.info("查询成绩请求: id={}", id);
        Grade grade = gradeService.getGradeById(id);
        return Result.success(grade);
    }

    /**
     * 查询所有成绩
     */
    @GetMapping
    public Result<List<Grade>> getAllGrades() {
        log.info("查询所有成绩请求");
        List<Grade> grades = gradeService.getAllGrades();
        return Result.success(grades);
    }

    /**
     * 根据学号查询成绩
     */
    @GetMapping("/student/{studentNumber}")
    public Result<List<Grade>> getGradesByStudentNumber(@PathVariable String studentNumber) {
        log.info("查询学生成绩请求: studentNumber={}", studentNumber);
        List<Grade> grades = gradeService.getGradesByStudentNumber(studentNumber);
        return Result.success(grades);
    }

    /**
     * 根据学年查询成绩
     */
    @GetMapping("/academic-year/{academicYear}")
    public Result<List<Grade>> getGradesByAcademicYear(@PathVariable String academicYear) {
        log.info("查询学年成绩请求: academicYear={}", academicYear);
        List<Grade> grades = gradeService.getGradesByAcademicYear(academicYear);
        return Result.success(grades);
    }

    /**
     * 根据课程名称查询成绩
     */
    @GetMapping("/course/{courseName}")
    public Result<List<Grade>> getGradesByCourseName(@PathVariable String courseName) {
        log.info("查询课程成绩请求: courseName={}", courseName);
        List<Grade> grades = gradeService.getGradesByCourseName(courseName);
        return Result.success(grades);
    }

    /**
     * 获取成绩统计信息
     */
    @GetMapping("/statistics")
    public Result<GradeService.GradeStatistics> getStatistics() {
        log.info("获取成绩统计信息请求");
        GradeService.GradeStatistics statistics = gradeService.getStatistics();
        return Result.success(statistics);
    }

    /**
     * 更新成绩
     */
    @PutMapping("/{id}")
    public Result<Grade> updateGrade(@PathVariable Long id, @Valid @RequestBody Grade grade) {
        log.info("更新成绩请求: id={}, grade={}", id, grade);
        Grade updated = gradeService.updateGrade(id, grade);
        return Result.success("成绩更新成功", updated);
    }

    /**
     * 删除成绩
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteGrade(@PathVariable Long id) {
        log.info("删除成绩请求: id={}", id);
        gradeService.deleteGrade(id);
        return Result.success("成绩删除成功", null);
    }

    /**
     * 批量删除成绩
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteGrades(@RequestBody List<Long> ids) {
        log.info("批量删除成绩请求: ids={}", ids);
        gradeService.deleteGrades(ids);
        return Result.success("批量删除成功", null);
    }

    /**
     * 导出成绩列表为Excel文档
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportGradesToExcel() {
        log.info("导出成绩列表请求");
        try {
            List<Grade> grades = gradeService.getAllGrades();
            byte[] data = ExcelExportUtil.exportGradesToExcel(grades);

            String filename = "grades_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (IOException e) {
            log.error("导出Excel文档失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
