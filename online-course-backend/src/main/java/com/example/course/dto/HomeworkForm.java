package com.example.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/** 作业发布 / 编辑表单（负责人：后端B） */
@Data
public class HomeworkForm {

    @NotBlank(message = "作业标题不能为空")
    private String title;

    /** 作业要求 */
    private String content;

    @NotNull(message = "请选择截止时间")
    private LocalDateTime deadline;
}
