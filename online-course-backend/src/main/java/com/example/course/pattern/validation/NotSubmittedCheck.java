package com.example.course.pattern.validation;

import com.example.course.common.BizException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 校验 1：同一份试卷只允许提交一次（需求 Q-04）
 *
 * <p>//@Pattern:ChainOfResponsibility</p>
 */
@Component
@Order(10)
public class NotSubmittedCheck implements SubmitCheck {

    @Override
    public String rule() {
        return "REPEAT_SUBMIT";
    }

    @Override
    public void check(QuizSubmitContext context) {
        if (context.getExistingRecord() != null) {
            throw new BizException(400, "你已提交过该测试，不能重复交卷");
        }
    }
}
