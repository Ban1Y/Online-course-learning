package com.example.course.controller;

import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.RoleConstant;
import com.example.course.dto.LessonForm;
import com.example.course.entity.Lesson;
import com.example.course.service.LessonService;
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

@Tag(name = "03. 课时与视频")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @Operation(summary = "课时列表")
    @GetMapping("/courses/{courseId}/lessons")
    public Result<List<Lesson>> list(@PathVariable Long courseId) {
        return Result.ok(lessonService.listByCourse(courseId));
    }

    @Operation(summary = "新增课时")
    @RequireRole(RoleConstant.TEACHER)
    @PostMapping("/courses/{courseId}/lessons")
    public Result<Long> create(@PathVariable Long courseId, @RequestBody @Valid LessonForm form) {
        return Result.ok(lessonService.create(courseId, form));
    }

    @Operation(summary = "编辑课时")
    @RequireRole(RoleConstant.TEACHER)
    @PutMapping("/lessons/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid LessonForm form) {
        lessonService.update(id, form);
        return Result.ok();
    }

    @Operation(summary = "删除课时")
    @RequireRole(RoleConstant.TEACHER)
    @DeleteMapping("/lessons/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        lessonService.delete(id);
        return Result.ok();
    }
}
