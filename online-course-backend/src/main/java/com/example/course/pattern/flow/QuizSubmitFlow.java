package com.example.course.pattern.flow;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Enroll;
import com.example.course.entity.Question;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;
import com.example.course.mapper.EnrollMapper;
import com.example.course.mapper.QuestionMapper;
import com.example.course.mapper.QuizMapper;
import com.example.course.mapper.QuizRecordMapper;
import com.example.course.pattern.grading.GradingDetail;
import com.example.course.pattern.grading.GradingStrategyFactory;
import com.example.course.pattern.session.QuizSessionRegistry;
import com.example.course.pattern.validation.QuizSubmitContext;
import com.example.course.pattern.validation.SubmitCheckChain;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 测试交卷流程：加载试卷 → 责任链校验 → 逐题判分 → 落库 → 清理考试会话
 *
 * <p>//@Pattern:TemplateMethod（继承 AbstractSubmitFlow）
 * //@Pattern:Strategy（判分委托给 QuestionGradingStrategy）
 * //@Pattern:ChainOfResponsibility（前置校验委托给 SubmitCheckChain）
 * //@UseCase:UC-QUIZ-SUBMIT（学生交卷判分）</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class QuizSubmitFlow extends AbstractSubmitFlow<QuizSubmitContext, Map<String, Object>> {

    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final QuizRecordMapper quizRecordMapper;
    private final EnrollMapper enrollMapper;
    private final SubmitCheckChain submitCheckChain;
    private final GradingStrategyFactory gradingStrategyFactory;
    private final QuizSessionRegistry quizSessionRegistry;
    private final ObjectMapper objectMapper;

    @Override
    protected void prepare(QuizSubmitContext ctx) {
        Quiz quiz = quizMapper.selectById(ctx.getQuizId());
        if (quiz == null) {
            throw new BizException(404, "测试不存在");
        }

        Long enrolled = enrollMapper.selectCount(Wrappers.<Enroll>lambdaQuery()
                .eq(Enroll::getCourseId, quiz.getCourseId())
                .eq(Enroll::getStudentId, ctx.getStudentId()));
        if (enrolled == null || enrolled == 0) {
            throw new BizException(403, "请先选修该课程后再参加测试");
        }

        List<Question> questions = questionMapper.selectList(Wrappers.<Question>lambdaQuery()
                .eq(Question::getQuizId, quiz.getId())
                .orderByAsc(Question::getSortOrder));
        if (questions.isEmpty()) {
            throw new BizException(400, "该测试还没有题目，暂不能交卷");
        }

        QuizRecord existing = quizRecordMapper.selectOne(Wrappers.<QuizRecord>lambdaQuery()
                .eq(QuizRecord::getQuizId, quiz.getId())
                .eq(QuizRecord::getStudentId, ctx.getStudentId()));
        LocalDateTime startedAt = quizSessionRegistry
                .startTime(quiz.getId(), ctx.getStudentId())
                .orElse(null);
        if (startedAt == null) {
            // 服务重启/会话丢失时无法判定限时，只告警不拦截，避免学生成绩丢失
            log.warn("未找到开考时间，跳过限时校验：quizId={}, studentId={}",
                    quiz.getId(), ctx.getStudentId());
        }

        ctx.fill(quiz, questions, startedAt, existing);
        submitCheckChain.doCheck(ctx);
    }

    @Override
    protected Map<String, Object> execute(QuizSubmitContext ctx) {
        Map<Long, String> answerMap = ctx.getForm().getAnswers().stream()
                .filter(item -> item != null && item.getQuestionId() != null)
                .collect(Collectors.toMap(QuizSubmitForm.AnswerItem::getQuestionId,
                        item -> item.getAnswer() == null ? "" : item.getAnswer(),
                        (a, b) -> a));

        int totalScore = 0;
        int gotScore = 0;
        int correctCount = 0;
        List<GradingDetail> details = new ArrayList<>();

        for (Question question : ctx.getQuestions()) {
            String myAnswer = answerMap.get(question.getId());
            int fullScore = question.getScore() == null ? 0 : question.getScore();
            int score = gradingStrategyFactory.strategyFor(question).grade(question, myAnswer);
            boolean correct = score > 0 && score == fullScore;

            totalScore += fullScore;
            gotScore += score;
            if (correct) {
                correctCount++;
            }
            details.add(new GradingDetail(question.getId(), myAnswer, question.getAnswer(),
                    correct, score, fullScore));
        }

        QuizRecord record = new QuizRecord();
        record.setQuizId(ctx.getQuizId());
        record.setStudentId(ctx.getStudentId());
        record.setScore(gotScore);
        record.setAnswersJson(writeJson(details));
        record.setSubmittedAt(ctx.getNow());
        quizRecordMapper.insert(record);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("score", gotScore);
        result.put("totalScore", totalScore);
        result.put("correctCount", correctCount);
        result.put("questionCount", ctx.getQuestions().size());
        return result;
    }

    @Override
    protected void complete(QuizSubmitContext ctx, Map<String, Object> result) {
        quizSessionRegistry.clear(ctx.getQuizId(), ctx.getStudentId());
        log.info("学生 {} 交卷完成：quizId={}, score={}/{}", ctx.getStudentId(),
                ctx.getQuizId(), result.get("score"), result.get("totalScore"));
    }

    private String writeJson(List<GradingDetail> details) {
        try {
            return objectMapper.writeValueAsString(details);
        } catch (JsonProcessingException e) {
            throw new BizException(500, "判分结果序列化失败");
        }
    }
}
