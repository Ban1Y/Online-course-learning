package com.example.course.controller;

import com.example.course.common.PageResult;
import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.RoleConstant;
import com.example.course.dto.CourseForm;
import com.example.course.entity.Course;
import com.example.course.service.CourseService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "02. 课程")
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "课程列表（分页 + 按名称搜索，学生只看已发布）")
    @GetMapping
    public Result<PageResult<Course>> page(@RequestParam(required = false) String keyword,
                                           @RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size) {
        return Result.ok(courseService.page(keyword, page, size));
    }

    @Operation(summary = "我的课程：教师=我创建的，学生=我选的")
    @GetMapping("/mine")
    public Result<List<Course>> mine() {
        return Result.ok(courseService.myCourses());
    }

    @Operation(summary = "课程详情")
    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        return Result.ok(courseService.detail(id));
    }

    @Operation(summary = "新建课程")
    @RequireRole(RoleConstant.TEACHER)
    @PostMapping
    public Result<Long> create(@RequestBody @Valid CourseForm form) {
        return Result.ok(courseService.create(form));
    }

    @Operation(summary = "编辑课程")
    @RequireRole(RoleConstant.TEACHER)
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid CourseForm form) {
        courseService.update(id, form);
        return Result.ok();
    }

    @Operation(summary = "删除课程（级联删除课时、选课记录）")
    @RequireRole(RoleConstant.TEACHER)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok();
    }
}
