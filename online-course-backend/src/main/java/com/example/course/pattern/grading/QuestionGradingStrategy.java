package com.example.course.pattern.grading;

import com.example.course.entity.Question;

/**
 * 题目判分策略（Strategy 模式）
 *
 * <p>把"一道题怎么判对错、给多少分"从 QuizServiceImpl 中抽出来，独立成一族可替换的算法。
 * 当前系统只有单选题，所以只有一个实现；将来增加多选题、判断题、填空题时，
 * 只要新增一个实现类并让它 {@link #supports(Question)} 返回 true，判分流程不用改一行代码。</p>
 *
 * <p>//@Pattern:Strategy
 * //@UseCase:UC-QUIZ-SUBMIT（在线测试交卷判分）</p>
 */
public interface QuestionGradingStrategy {

    /** 策略名称，方便日志与测试断言 */
    String name();

    /** 是否由本策略负责这道题的判分 */
    boolean supports(Question question);

    /**
     * 判分
     *
     * @param question      题目（含正确答案与分值）
     * @param studentAnswer 学生作答，可能为 null（未作答）
     * @return 本题得分，0 ~ question.getScore()
     */
    int grade(Question question, String studentAnswer);
}
