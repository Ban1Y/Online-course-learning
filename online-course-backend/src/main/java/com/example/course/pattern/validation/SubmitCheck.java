package com.example.course.pattern.validation;

/**
 * 交卷前置校验节点（责任链模式 Chain of Responsibility）
 *
 * <p>每个节点只负责一条规则，校验不通过直接抛业务异常；通过则交给下一个节点。
 * 与"一个方法里写一长串 if"相比，新增规则（如防作弊、IP 限制）只需新增一个实现类。</p>
 *
 * <p>//@Pattern:ChainOfResponsibility
 * //@UseCase:UC-QUIZ-SUBMIT（在线测试交卷判分）</p>
 */
public interface SubmitCheck {

    /** 规则名，异常信息与日志用 */
    String rule();

    /**
     * 校验
     *
     * @throws com.example.course.common.BizException 不满足规则时抛出
     */
    void check(QuizSubmitContext context);
}
