package com.example.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 课时新增 / 编辑表单 */
@Data
public class LessonForm {

    @NotBlank(message = "课时标题不能为空")
    private String title;

    @NotBlank(message = "请先上传视频")
    private String videoUrl;

    /** 时长（秒），前端从 video 元素读出来后传上来 */
    private Integer duration;

    private Integer sortOrder;
}
