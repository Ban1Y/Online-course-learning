package com.example.course.controller;

import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.RoleConstant;
import com.example.course.dto.ProgressDTO;
import com.example.course.entity.Progress;
import com.example.course.service.EnrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "05. 选课与学习进度")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollController {

    private final EnrollService enrollService;

    @Operation(summary = "加入学习（幂等）")
    @RequireRole(RoleConstant.STUDENT)
    @PostMapping("/courses/{courseId}/enroll")
    public Result<Void> enroll(@PathVariable Long courseId) {
        enrollService.enroll(courseId);
        return Result.ok();
    }

    @Operation(summary = "退出课程")
    @RequireRole(RoleConstant.STUDENT)
    @DeleteMapping("/courses/{courseId}/enroll")
    public Result<Void> quit(@PathVariable Long courseId) {
        enrollService.quit(courseId);
        return Result.ok();
    }

    @Operation(summary = "我在该课程下的课时进度")
    @GetMapping("/courses/{courseId}/progress")
    public Result<List<Progress>> progress(@PathVariable Long courseId) {
        return Result.ok(enrollService.listProgress(courseId));
    }

    @Operation(summary = "上报播放进度（前端每 15 秒调一次）")
    @RequireRole(RoleConstant.STUDENT)
    @PostMapping("/progress")
    public Result<Void> report(@RequestBody @Valid ProgressDTO dto) {
        enrollService.report(dto);
        return Result.ok();
    }
}
