package com.example.course.pattern.grading;

import com.example.course.common.BizException;
import com.example.course.entity.Question;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 判分策略工厂（简单工厂 + 策略注册表）
 *
 * <p>构造器注入 Spring 容器里的全部 {@link QuestionGradingStrategy}，
 * 调用方只依赖"拿到一个能判这道题的策略"，不关心具体实现类，
 * 满足依赖倒置（DIP）与开闭原则（OCP）。</p>
 *
 * <p>//@Pattern:Factory（简单工厂）
 * //@UseCase:UC-QUIZ-SUBMIT</p>
 */
@Component
public class GradingStrategyFactory {

    private final List<QuestionGradingStrategy> strategies;

    public GradingStrategyFactory(List<QuestionGradingStrategy> strategies) {
        this.strategies = strategies;
    }

    /** 为题目选择合适的判分策略；找不到说明题型没有注册，属于配置错误 */
    public QuestionGradingStrategy strategyFor(Question question) {
        return strategies.stream()
                .filter(s -> s.supports(question))
                .findFirst()
                .orElseThrow(() -> new BizException(500, "没有可用的判分策略，请检查题型配置"));
    }
}
