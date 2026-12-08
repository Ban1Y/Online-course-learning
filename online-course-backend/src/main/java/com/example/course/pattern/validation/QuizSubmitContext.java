package com.example.course.pattern.validation;

import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Question;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 交卷上下文：由 {@code QuizSubmitFlow#prepare} 逐步填充，责任链各节点共享
 *
 * <p>只传一个对象，新增校验节点时不用改方法签名，也不破坏已有节点。</p>
 */
public class QuizSubmitContext {

    private final Long quizId;
    private final Long studentId;
    private final QuizSubmitForm form;
    private final LocalDateTime now;

    private Quiz quiz;
    private List<Question> questions = List.of();
    private LocalDateTime startedAt;
    private QuizRecord existingRecord;

    public QuizSubmitContext(Long quizId, Long studentId, QuizSubmitForm form, LocalDateTime now) {
        this.quizId = quizId;
        this.studentId = studentId;
        this.form = form;
        this.now = now;
    }

    /** 由流程在加载完数据后一次性填充，避免校验节点各自查库 */
    public void fill(Quiz quiz, List<Question> questions, LocalDateTime startedAt, QuizRecord existingRecord) {
        this.quiz = quiz;
        this.questions = questions;
        this.startedAt = startedAt;
        this.existingRecord = existingRecord;
    }

    public Long getQuizId() {
        return quizId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public QuizSubmitForm getForm() {
        return form;
    }

    public LocalDateTime getNow() {
        return now;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    /** 开考时间，可能为 null（服务重启会丢失会话，见 QuizSessionRegistry） */
    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public QuizRecord getExistingRecord() {
        return existingRecord;
    }

    /** 题目 id -> 题目，供"答案是否属于本卷"校验使用 */
    public Map<Long, Question> questionMap() {
        return questions.stream().collect(Collectors.toMap(Question::getId, Function.identity(), (a, b) -> a));
    }
}
