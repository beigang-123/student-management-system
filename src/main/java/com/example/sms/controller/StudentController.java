package com.example.sms.controller;

import com.example.sms.common.Result;
import com.example.sms.entity.Student;
import com.example.sms.service.StudentService;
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

@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentService studentService;

    /**
     * 创建学生
     */
    @PostMapping
    public Result<Student> createStudent(@Valid @RequestBody Student student) {
        log.info("创建学生请求: {}", student);
        Student created = studentService.createStudent(student);
        return Result.success("学生创建成功", created);
    }

    /**
     * 根据ID查询学生
     */
    @GetMapping("/{id}")
    public Result<Student> getStudentById(@PathVariable Long id) {
        log.info("查询学生请求: id={}", id);
        Student student = studentService.getStudentById(id);
        return Result.success(student);
    }

    /**
     * 根据学号查询学生
     */
    @GetMapping("/number/{studentNumber}")
    public Result<Student> getStudentByStudentNumber(@PathVariable String studentNumber) {
        log.info("查询学生请求: studentNumber={}", studentNumber);
        Student student = studentService.getStudentByStudentNumber(studentNumber);
        return Result.success(student);
    }

    /**
     * 查询所有学生
     */
    @GetMapping
    public Result<List<Student>> getAllStudents() {
        log.info("查询所有学生请求");
        List<Student> students = studentService.getAllStudents();
        return Result.success(students);
    }

    /**
     * 根据姓名模糊查询
     */
    @GetMapping("/search")
    public Result<List<Student>> searchStudentsByName(@RequestParam String name) {
        log.info("按姓名搜索学生请求: name={}", name);
        List<Student> students = studentService.searchStudentsByName(name);
        return Result.success(students);
    }

    /**
     * 根据专业查询
     */
    @GetMapping("/major/{major}")
    public Result<List<Student>> getStudentsByMajor(@PathVariable String major) {
        log.info("按专业查询学生请求: major={}", major);
        List<Student> students = studentService.getStudentsByMajor(major);
        return Result.success(students);
    }

    /**
     * 根据班级查询
     */
    @GetMapping("/class/{className}")
    public Result<List<Student>> getStudentsByClassName(@PathVariable String className) {
        log.info("按班级查询学生请求: className={}", className);
        List<Student> students = studentService.getStudentsByClassName(className);
        return Result.success(students);
    }

    /**
     * 更新学生信息
     */
    @PutMapping("/{id}")
    public Result<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        log.info("更新学生请求: id={}, student={}", id, student);
        Student updated = studentService.updateStudent(id, student);
        return Result.success("学生信息更新成功", updated);
    }

    /**
     * 删除学生
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteStudent(@PathVariable Long id) {
        log.info("删除学生请求: id={}", id);
        studentService.deleteStudent(id);
        return Result.success("学生删除成功", null);
    }

    /**
     * 批量删除学生
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteStudents(@RequestBody List<Long> ids) {
        log.info("批量删除学生请求: ids={}", ids);
        studentService.deleteStudents(ids);
        return Result.success("批量删除成功", null);
    }

    /**
     * 导出学生列表为Excel文档
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportStudentsToExcel() {
        log.info("导出学生列表请求");
        try {
            List<Student> students = studentService.getAllStudents();
            byte[] data = ExcelExportUtil.exportStudentsToExcel(students);

            String filename = "students_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (IOException e) {
            log.error("导出Excel文档失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 修复数据：为所有现有学生创建用户账号
     */
    @PostMapping("/fix-accounts")
    public Result<String> fixStudentAccounts() {
        log.info("修复学生账号请求");
        int count = studentService.createMissingUserAccounts();
        return Result.success("成功为 " + count + " 个学生创建了用户账号", "已创建: " + count);
    }
}
