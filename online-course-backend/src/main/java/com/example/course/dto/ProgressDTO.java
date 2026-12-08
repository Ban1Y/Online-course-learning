package com.example.course.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 学习进度上报 */
@Data
public class ProgressDTO {

    @NotNull(message = "lessonId 不能为空")
    private Long lessonId;

    /** 当前播放到第几秒 */
    @NotNull(message = "position 不能为空")
    private Integer position;

    /** 是否已看完 */
    private Boolean finished;
}
