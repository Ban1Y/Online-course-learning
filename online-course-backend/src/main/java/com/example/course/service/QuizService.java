package com.example.course.service;

import com.example.course.dto.QuizForm;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;

import java.util.List;
import java.util.Map;

/**
 * 在线测试模块（负责人：后端B）
 *
 * 实现类 QuizServiceImpl 里目前是空壳，方法都抛 501。
 */
public interface QuizService {

    /** 课程下测试列表，学生额外填充 myScore */
    List<Quiz> listByCourse(Long courseId);

    /** 创建测试（题目一并保存，totalScore 由题目分值累加） */
    Long create(Long courseId, QuizForm form);

    /** 编辑测试：整体覆盖题目（先删后插最简单） */
    void update(Long quizId, QuizForm form);

    void delete(Long quizId);

    /** 学生取卷：{ quiz, questions }，题目中不含 answer */
    Map<String, Object> paper(Long quizId);

    /** 交卷判分：{ score, totalScore, correctCount, questionCount } */
    Map<String, Object> submit(Long quizId, QuizSubmitForm form);

    /** 我的成绩：{ score, totalScore, details:[{questionId, myAnswer, answer, correct}] } */
    Map<String, Object> myRecord(Long quizId);

    /** 教师查看某测试的全班成绩 */
    List<QuizRecord> listRecords(Long quizId);
}
