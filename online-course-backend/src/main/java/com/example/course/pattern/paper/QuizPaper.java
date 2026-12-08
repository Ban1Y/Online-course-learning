package com.example.course.pattern.paper;

import com.example.course.entity.Question;
import com.example.course.entity.Quiz;

import java.util.List;

/**
 * 答题页视图对象（Builder 模式）
 *
 * <p>试卷由"测试信息 + 题目列表 + 剩余答题秒数"三部分组成，字段顺序与可选性都不固定
 * （教师预览时没有剩余时间、学生进入时才有）。用 Builder 一步步组装，
 * 比 4 个参数的构造器可读，也避免 new 完之后再 set 的半成品对象。</p>
 *
 * <p>//@Pattern:Builder
 * //@UseCase:UC-QUIZ-PAPER（学生取卷）</p>
 */
public class QuizPaper {

    private final Quiz quiz;
    private final List<Question> questions;
    private final int remainingSeconds;

    private QuizPaper(Builder builder) {
        this.quiz = builder.quiz;
        this.questions = builder.questions;
        this.remainingSeconds = builder.remainingSeconds;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public static class Builder {

        private Quiz quiz;
        private List<Question> questions = List.of();
        private int remainingSeconds;

        public Builder quiz(Quiz quiz) {
            this.quiz = quiz;
            return this;
        }

        public Builder questions(List<Question> questions) {
            this.questions = questions == null ? List.of() : List.copyOf(questions);
            return this;
        }

        public Builder remainingSeconds(int remainingSeconds) {
            this.remainingSeconds = Math.max(remainingSeconds, 0);
            return this;
        }

        public QuizPaper build() {
            return new QuizPaper(this);
        }
    }
}
