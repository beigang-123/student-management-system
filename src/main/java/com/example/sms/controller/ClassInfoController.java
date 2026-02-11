package com.example.sms.controller;

import com.example.sms.common.Result;
import com.example.sms.entity.ClassInfo;
import com.example.sms.service.ClassInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClassInfoController {

    private final ClassInfoService classInfoService;

    /**
     * 创建班级
     */
    @PostMapping
    public Result<ClassInfo> createClass(@Valid @RequestBody ClassInfo classInfo) {
        log.info("创建班级请求: {}", classInfo);
        ClassInfo created = classInfoService.createClass(classInfo);
        return Result.success("班级创建成功", created);
    }

    /**
     * 根据ID查询班级
     */
    @GetMapping("/{id}")
    public Result<ClassInfo> getClassById(@PathVariable Long id) {
        log.info("查询班级请求: id={}", id);
        ClassInfo classInfo = classInfoService.getClassById(id);
        return Result.success(classInfo);
    }

    /**
     * 查询所有班级
     */
    @GetMapping
    public Result<List<ClassInfo>> getAllClasses() {
        log.info("查询所有班级请求");
        List<ClassInfo> classes = classInfoService.getAllClasses();
        return Result.success(classes);
    }

    /**
     * 根据专业查询班级
     */
    @GetMapping("/major/{major}")
    public Result<List<ClassInfo>> getClassesByMajor(@PathVariable String major) {
        log.info("按专业查询班级请求: major={}", major);
        List<ClassInfo> classes = classInfoService.getClassesByMajor(major);
        return Result.success(classes);
    }

    /**
     * 根据年级查询班级
     */
    @GetMapping("/grade/{grade}")
    public Result<List<ClassInfo>> getClassesByGrade(@PathVariable String grade) {
        log.info("按年级查询班级请求: grade={}", grade);
        List<ClassInfo> classes = classInfoService.getClassesByGrade(grade);
        return Result.success(classes);
    }

    /**
     * 更新班级
     */
    @PutMapping("/{id}")
    public Result<ClassInfo> updateClass(@PathVariable Long id, @Valid @RequestBody ClassInfo classInfo) {
        log.info("更新班级请求: id={}", id);
        ClassInfo updated = classInfoService.updateClass(id, classInfo);
        return Result.success("班级更新成功", updated);
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteClass(@PathVariable Long id) {
        log.info("删除班级请求: id={}", id);
        classInfoService.deleteClass(id);
        return Result.success("班级删除成功", null);
    }
}
