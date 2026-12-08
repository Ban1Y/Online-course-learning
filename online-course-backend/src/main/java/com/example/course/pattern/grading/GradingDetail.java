package com.example.course.pattern.grading;

/**
 * 单题判分明细，序列化后存入 t_quiz_record.answers_json
 *
 * <p>字段名与需求文档 5.3 约定保持一致：
 * {@code [{"questionId":1,"myAnswer":"A","answer":"B","correct":false,"score":0,"fullScore":5}]}</p>
 */
public record GradingDetail(
        Long questionId,
        String myAnswer,
        String answer,
        boolean correct,
        int score,
        int fullScore
) {
}
