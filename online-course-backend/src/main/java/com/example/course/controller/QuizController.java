package com.example.course.controller;

import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.RoleConstant;
import com.example.course.dto.QuizForm;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;
import com.example.course.service.QuizService;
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

/** 在线测试接口（负责人：后端B） */
@Tag(name = "07. 在线测试")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @Operation(summary = "课程下的测试列表")
    @GetMapping("/courses/{courseId}/quizzes")
    public Result<List<Quiz>> list(@PathVariable Long courseId) {
        return Result.ok(quizService.listByCourse(courseId));
    }

    @Operation(summary = "创建测试（含题目）")
    @RequireRole(RoleConstant.TEACHER)
    @PostMapping("/courses/{courseId}/quizzes")
    public Result<Long> create(@PathVariable Long courseId, @RequestBody @Valid QuizForm form) {
        return Result.ok(quizService.create(courseId, form));
    }

    @Operation(summary = "编辑测试")
    @RequireRole(RoleConstant.TEACHER)
    @PutMapping("/quizzes/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid QuizForm form) {
        quizService.update(id, form);
        return Result.ok();
    }

    @Operation(summary = "删除测试")
    @RequireRole(RoleConstant.TEACHER)
    @DeleteMapping("/quizzes/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        quizService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "获取试卷（不含正确答案）")
    @GetMapping("/quizzes/{id}")
    public Result<Map<String, Object>> paper(@PathVariable Long id) {
        return Result.ok(quizService.paper(id));
    }

    @Operation(summary = "交卷判分")
    @RequireRole(RoleConstant.STUDENT)
    @PostMapping("/quizzes/{id}/submit")
    public Result<Map<String, Object>> submit(@PathVariable Long id, @RequestBody @Valid QuizSubmitForm form) {
        return Result.ok(quizService.submit(id, form));
    }

    @Operation(summary = "我的成绩与逐题对错")
    @GetMapping("/quizzes/{id}/record")
    public Result<Map<String, Object>> myRecord(@PathVariable Long id) {
        return Result.ok(quizService.myRecord(id));
    }

    @Operation(summary = "全班成绩")
    @RequireRole(RoleConstant.TEACHER)
    @GetMapping("/quizzes/{id}/records")
    public Result<List<QuizRecord>> records(@PathVariable Long id) {
        return Result.ok(quizService.listRecords(id));
    }
}
