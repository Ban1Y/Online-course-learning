package com.example.course.pattern.grading;

import com.example.course.entity.Question;
import org.springframework.stereotype.Component;

/**
 * 单选题判分策略：答案完全一致才得分，不区分大小写与首尾空格
 *
 * <p>//@Pattern:Strategy
 * //@UseCase:UC-QUIZ-SUBMIT</p>
 */
@Component
public class SingleChoiceGradingStrategy implements QuestionGradingStrategy {

    @Override
    public String name() {
        return "SINGLE_CHOICE";
    }

    @Override
    public boolean supports(Question question) {
        // 当前 t_question 只存单选题；未来若加了题型字段，这里改成按题型匹配
        return question != null;
    }

    @Override
    public int grade(Question question, String studentAnswer) {
        if (question == null || question.getAnswer() == null || studentAnswer == null) {
            return 0;
        }
        String expected = question.getAnswer().trim();
        String actual = studentAnswer.trim();
        if (expected.isEmpty() || actual.isEmpty()) {
            return 0;
        }
        boolean correct = expected.equalsIgnoreCase(actual);
        int full = question.getScore() == null ? 0 : question.getScore();
        return correct ? full : 0;
    }
}
