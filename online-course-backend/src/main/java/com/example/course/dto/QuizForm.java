package com.example.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 创建 / 编辑测试（含题目）表单（负责人：后端B） */
@Data
public class QuizForm {

    @NotBlank(message = "测试标题不能为空")
    private String title;

    @NotNull(message = "请填写限时分钟数")
    private Integer duration;

    @NotEmpty(message = "至少需要一道题目")
    private List<QuestionForm> questions;

    /** 单道单选题 */
    @Data
    public static class QuestionForm {

        /** 题干 */
        @NotBlank(message = "题干不能为空")
        private String content;

        @NotBlank(message = "A 选项不能为空")
        private String optionA;

        @NotBlank(message = "B 选项不能为空")
        private String optionB;

        @NotBlank(message = "C 选项不能为空")
        private String optionC;

        @NotBlank(message = "D 选项不能为空")
        private String optionD;

        /** 正确答案 A/B/C/D */
        @NotBlank(message = "请选择正确答案")
        private String answer;

        /** 分值 */
        @NotNull(message = "请填写题目分值")
        private Integer score;
    }
}
