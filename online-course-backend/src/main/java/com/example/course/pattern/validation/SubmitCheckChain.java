package com.example.course.pattern.validation;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 交卷校验链（责任链的"链"）
 *
 * <p>Spring 把容器里所有 {@link SubmitCheck} 按 {@code @Order} 排序后注入，
 * 这里只负责顺序调用；新增一条规则时改动量 = 新增一个 @Component 类。</p>
 *
 * <p>//@Pattern:ChainOfResponsibility
 * //@UseCase:UC-QUIZ-SUBMIT</p>
 */
@Component
public class SubmitCheckChain {

    private final List<SubmitCheck> checks;

    public SubmitCheckChain(List<SubmitCheck> checks) {
        this.checks = checks;
    }

    /** 依次执行所有校验，第一个失败的节点抛出 BizException 并中断 */
    public void doCheck(QuizSubmitContext context) {
        for (SubmitCheck check : checks) {
            check.check(context);
        }
    }

    /** 当前链条上的规则名，便于日志与测试 */
    public List<String> ruleNames() {
        return checks.stream().map(SubmitCheck::rule).toList();
    }
}
