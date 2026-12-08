package com.example.course.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 作业提交表单（负责人：后端B） */
@Data
public class SubmitForm {

    @NotBlank(message = "作业内容不能为空")
    private String content;

    /** 附件地址，先调 /api/upload/file 拿到 */
    private String fileUrl;
}
