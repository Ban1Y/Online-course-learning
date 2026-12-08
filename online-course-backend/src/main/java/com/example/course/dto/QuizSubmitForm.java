package com.example.course.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** 交卷表单（负责人：后端B） */
@Data
public class QuizSubmitForm {

    @NotEmpty(message = "答卷不能为空")
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        private Long questionId;
        /** 学生选择的 A/B/C/D */
        private String answer;
    }
}
