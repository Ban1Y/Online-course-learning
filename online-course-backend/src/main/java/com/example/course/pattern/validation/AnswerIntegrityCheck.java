package com.example.course.pattern.validation;

import com.example.course.common.BizException;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Question;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 校验 3：答案必须属于本试卷，选项只能是 A/B/C/D，且同一题不能重复作答
 *
 * <p>防止前端伪造 questionId 或传 "ABCD" 之类的脏数据污染判分结果。</p>
 *
 * <p>//@Pattern:ChainOfResponsibility</p>
 */
@Component
@Order(30)
public class AnswerIntegrityCheck implements SubmitCheck {

    private static final Set<String> OPTIONS = Set.of("A", "B", "C", "D");

    @Override
    public String rule() {
        return "ANSWER_INTEGRITY";
    }

    @Override
    public void check(QuizSubmitContext context) {
        Map<Long, Question> questionMap = context.questionMap();
        Set<Long> seen = new HashSet<>();
        for (QuizSubmitForm.AnswerItem item : context.getForm().getAnswers()) {
            if (item == null || item.getQuestionId() == null) {
                throw new BizException(400, "答卷格式不正确：缺少题目 id");
            }
            if (!questionMap.containsKey(item.getQuestionId())) {
                throw new BizException(400, "答卷中包含不属于本试卷的题目：" + item.getQuestionId());
            }
            if (!seen.add(item.getQuestionId())) {
                throw new BizException(400, "同一道题不能重复作答：" + item.getQuestionId());
            }
            String answer = item.getAnswer();
            if (answer != null && !answer.isBlank()
                    && !OPTIONS.contains(answer.trim().toUpperCase())) {
                throw new BizException(400, "选项只能是 A/B/C/D，题目 " + item.getQuestionId()
                        + " 收到：" + answer);
            }
        }
    }
}
