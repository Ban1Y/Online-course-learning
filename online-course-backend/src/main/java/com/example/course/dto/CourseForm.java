package com.example.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 课程新增 / 编辑表单 */
@Data
public class CourseForm {

    @NotBlank(message = "课程名称不能为空")
    @Size(max = 100, message = "课程名称不能超过 100 字")
    private String title;

    private String cover;

    private String description;

    /** 1 发布 / 0 草稿，不传默认 1 */
    private Integer status;
}
