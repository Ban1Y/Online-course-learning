package com.example.course.controller;

import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.RoleConstant;
import com.example.course.dto.GradeForm;
import com.example.course.dto.HomeworkForm;
import com.example.course.dto.SubmitForm;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;
import com.example.course.service.HomeworkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** 作业接口（负责人：后端B） */
@Tag(name = "06. 作业")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HomeworkController {

    private final HomeworkService homeworkService;

    @Operation(summary = "课程下的作业列表")
    @GetMapping("/courses/{courseId}/homeworks")
    public Result<List<Homework>> list(@PathVariable Long courseId) {
        return Result.ok(homeworkService.listByCourse(courseId));
    }

    @Operation(summary = "发布作业")
    @RequireRole(RoleConstant.TEACHER)
    @PostMapping("/courses/{courseId}/homeworks")
    public Result<Long> create(@PathVariable Long courseId, @RequestBody @Valid HomeworkForm form) {
        return Result.ok(homeworkService.create(courseId, form));
    }

    @Operation(summary = "编辑作业")
    @RequireRole(RoleConstant.TEACHER)
    @PutMapping("/homeworks/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid HomeworkForm form) {
        homeworkService.update(id, form);
        return Result.ok();
    }

    @Operation(summary = "删除作业")
    @RequireRole(RoleConstant.TEACHER)
    @DeleteMapping("/homeworks/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        homeworkService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "作业详情 + 我的提交")
    @GetMapping("/homeworks/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(homeworkService.detail(id));
    }

    @Operation(summary = "提交作业")
    @RequireRole(RoleConstant.STUDENT)
    @PostMapping("/homeworks/{id}/submit")
    public Result<Void> submit(@PathVariable Long id, @RequestBody @Valid SubmitForm form) {
        homeworkService.submit(id, form);
        return Result.ok();
    }

    @Operation(summary = "全班提交列表")
    @RequireRole(RoleConstant.TEACHER)
    @GetMapping("/homeworks/{id}/submits")
    public Result<List<HomeworkSubmit>> submits(@PathVariable Long id) {
        return Result.ok(homeworkService.listSubmits(id));
    }

    @Operation(summary = "批改作业")
    @RequireRole(RoleConstant.TEACHER)
    @PutMapping("/submits/{id}/grade")
    public Result<Void> grade(@PathVariable Long id, @RequestBody @Valid GradeForm form) {
        homeworkService.grade(id, form);
        return Result.ok();
    }
}
