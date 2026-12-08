package com.example.course.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.common.UserContext;
import com.example.course.dto.QuizForm;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Enroll;
import com.example.course.entity.Question;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;
import com.example.course.entity.User;
import com.example.course.mapper.EnrollMapper;
import com.example.course.mapper.QuestionMapper;
import com.example.course.mapper.QuizMapper;
import com.example.course.mapper.QuizRecordMapper;
import com.example.course.mapper.UserMapper;
import com.example.course.pattern.flow.QuizSubmitFlow;
import com.example.course.pattern.grading.GradingDetail;
import com.example.course.pattern.paper.QuizPaper;
import com.example.course.pattern.session.QuizSessionRegistry;
import com.example.course.pattern.validation.QuizSubmitContext;
import com.example.course.service.CourseService;
import com.example.course.service.QuizService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 在线测试模块（后端 B）
 *
 * <p>职责：试卷的增删改查、取卷、交卷（委托 QuizSubmitFlow）、成绩查询。
 * 交卷校验在责任链里，判分在策略里，本类只做数据装配。</p>
 *
 * <p>//@UseCase:UC004（在线测试与自动判分）</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private static final Set<String> OPTIONS = Set.of("A", "B", "C", "D");

    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final QuizRecordMapper quizRecordMapper;
    private final EnrollMapper enrollMapper;
    private final UserMapper userMapper;
    private final CourseService courseService;
    private final QuizSubmitFlow quizSubmitFlow;
    private final QuizSessionRegistry quizSessionRegistry;
    private final ObjectMapper objectMapper;

    @Override
    public List<Quiz> listByCourse(Long courseId) {
        List<Quiz> quizzes = quizMapper.selectList(Wrappers.<Quiz>lambdaQuery()
                .eq(Quiz::getCourseId, courseId)
                .orderByDesc(Quiz::getCreatedAt));
        if (quizzes.isEmpty()) {
            return quizzes;
        }

        List<Long> quizIds = quizzes.stream().map(Quiz::getId).toList();
        // 题目数：一次查出，内存分组，避免 N+1
        Map<Long, Long> countMap = questionMapper.selectList(Wrappers.<Question>lambdaQuery()
                        .in(Question::getQuizId, quizIds))
                .stream().collect(Collectors.groupingBy(Question::getQuizId, Collectors.counting()));

        Map<Long, Integer> scoreMap = Collections.emptyMap();
        if (!UserContext.isTeacher()) {
            scoreMap = quizRecordMapper.selectList(Wrappers.<QuizRecord>lambdaQuery()
                            .eq(QuizRecord::getStudentId, UserContext.userId())
                            .in(QuizRecord::getQuizId, quizIds))
                    .stream().collect(Collectors.toMap(QuizRecord::getQuizId, QuizRecord::getScore, (a, b) -> a));
        }

        for (Quiz quiz : quizzes) {
            quiz.setQuestionCount(countMap.getOrDefault(quiz.getId(), 0L).intValue());
            if (!UserContext.isTeacher()) {
                quiz.setMyScore(scoreMap.get(quiz.getId()));
            }
        }
        return quizzes;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long courseId, QuizForm form) {
        courseService.requireMyCourse(courseId);
        validateForm(form);

        Quiz quiz = new Quiz();
        quiz.setCourseId(courseId);
        quiz.setTitle(form.getTitle());
        quiz.setDuration(form.getDuration());
        quiz.setTotalScore(sumScore(form.getQuestions()));
        quizMapper.insert(quiz);

        insertQuestions(quiz.getId(), form.getQuestions());
        return quiz.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long quizId, QuizForm form) {
        Quiz quiz = requireQuiz(quizId);
        courseService.requireMyCourse(quiz.getCourseId());
        validateForm(form);

        // 已有成绩时改题会让历史成绩失真，这里直接拒绝，引导教师新建一份
        Long taken = quizRecordMapper.selectCount(Wrappers.<QuizRecord>lambdaQuery()
                .eq(QuizRecord::getQuizId, quizId));
        if (taken != null && taken > 0) {
            throw new BizException(400, "已有 " + taken + " 名学生提交，不能再修改题目，请新建一份测试");
        }

        quiz.setTitle(form.getTitle());
        quiz.setDuration(form.getDuration());
        quiz.setTotalScore(sumScore(form.getQuestions()));
        quizMapper.updateById(quiz);

        questionMapper.delete(Wrappers.<Question>lambdaQuery().eq(Question::getQuizId, quizId));
        insertQuestions(quizId, form.getQuestions());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long quizId) {
        Quiz quiz = requireQuiz(quizId);
        courseService.requireMyCourse(quiz.getCourseId());

        quizRecordMapper.delete(Wrappers.<QuizRecord>lambdaQuery().eq(QuizRecord::getQuizId, quizId));
        questionMapper.delete(Wrappers.<Question>lambdaQuery().eq(Question::getQuizId, quizId));
        quizMapper.deleteById(quizId);
    }

    @Override
    public Map<String, Object> paper(Long quizId) {
        Quiz quiz = requireQuiz(quizId);
        List<Question> questions = listQuestions(quizId);

        int remainingSeconds = quiz.getDuration() == null ? 0 : quiz.getDuration() * 60;
        if (!UserContext.isTeacher()) {
            requireEnrolled(quiz.getCourseId());

            // 开考时间只记录第一次，刷新页面不会重置倒计时
            LocalDateTime startedAt = quizSessionRegistry.startIfAbsent(
                    quizId, UserContext.userId(), LocalDateTime.now());
            long elapsed = Duration.between(startedAt, LocalDateTime.now()).getSeconds();
            remainingSeconds = (int) Math.max(0, remainingSeconds - elapsed);
        }

        // 用 Builder 组装答题页视图，避免构造后再 set 的半成品对象
        QuizPaper paper = QuizPaper.builder()
                .quiz(quiz)
                .questions(questions)
                .remainingSeconds(remainingSeconds)
                .build();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("quiz", paper.getQuiz());
        data.put("questions", paper.getQuestions());
        data.put("remainingSeconds", paper.getRemainingSeconds());
        return data;
    }

    @Override
    public Map<String, Object> submit(Long quizId, QuizSubmitForm form) {
        QuizSubmitContext ctx = new QuizSubmitContext(
                quizId, UserContext.userId(), form, LocalDateTime.now());
        return quizSubmitFlow.submit(ctx);
    }

    @Override
    public Map<String, Object> myRecord(Long quizId) {
        Quiz quiz = requireQuiz(quizId);
        QuizRecord record = quizRecordMapper.selectOne(Wrappers.<QuizRecord>lambdaQuery()
                .eq(QuizRecord::getQuizId, quizId)
                .eq(QuizRecord::getStudentId, UserContext.userId()));
        if (record == null) {
            throw new BizException(404, "你还没有参加该测试");
        }

        Map<Long, Question> questionMap = listQuestions(quizId).stream()
                .collect(Collectors.toMap(Question::getId, q -> q, (a, b) -> a));
        List<GradingDetail> details = parseDetails(record.getAnswersJson());
        int totalScore = listQuestions(quizId).stream()
                .mapToInt(q -> q.getScore() == null ? 0 : q.getScore()).sum();

        List<Map<String, Object>> rows = new ArrayList<>();
        int correctCount = 0;
        for (GradingDetail detail : details) {
            Question question = questionMap.get(detail.questionId());
            if (question == null) {
                continue;
            }
            if (detail.correct()) {
                correctCount++;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("questionId", question.getId());
            row.put("content", question.getContent());
            row.put("optionA", question.getOptionA());
            row.put("optionB", question.getOptionB());
            row.put("optionC", question.getOptionC());
            row.put("optionD", question.getOptionD());
            row.put("score", question.getScore());
            row.put("myAnswer", detail.myAnswer());
            row.put("answer", detail.answer());
            row.put("correct", detail.correct());
            row.put("gotScore", detail.score());
            rows.add(row);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("quiz", quiz);
        data.put("score", record.getScore());
        data.put("totalScore", totalScore);
        data.put("correctCount", correctCount);
        data.put("questionCount", questionMap.size());
        data.put("submittedAt", record.getSubmittedAt());
        data.put("details", rows);
        return data;
    }

    @Override
    public List<QuizRecord> listRecords(Long quizId) {
        Quiz quiz = requireQuiz(quizId);
        courseService.requireMyCourse(quiz.getCourseId());

        List<QuizRecord> records = quizRecordMapper.selectList(Wrappers.<QuizRecord>lambdaQuery()
                .eq(QuizRecord::getQuizId, quizId)
                .orderByDesc(QuizRecord::getScore));
        if (records.isEmpty()) {
            return records;
        }

        List<Long> studentIds = records.stream().map(QuizRecord::getStudentId).distinct().toList();
        Map<Long, String> nameMap = userMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
        int totalScore = listQuestions(quizId).stream()
                .mapToInt(q -> q.getScore() == null ? 0 : q.getScore()).sum();
        for (QuizRecord record : records) {
            record.setStudentName(nameMap.getOrDefault(record.getStudentId(), "未知学生"));
            record.setQuizTitle(quiz.getTitle());
            record.setTotalScore(totalScore);
        }
        return records;
    }

    // ------------------------------------------------------------------
    // 内部方法
    // ------------------------------------------------------------------

    private Quiz requireQuiz(Long quizId) {
        Quiz quiz = quizMapper.selectById(quizId);
        if (quiz == null) {
            throw new BizException(404, "测试不存在");
        }
        return quiz;
    }

    private void requireEnrolled(Long courseId) {
        Long enrolled = enrollMapper.selectCount(Wrappers.<Enroll>lambdaQuery()
                .eq(Enroll::getCourseId, courseId)
                .eq(Enroll::getStudentId, UserContext.userId()));
        if (enrolled == null || enrolled == 0) {
            throw new BizException(403, "请先选修该课程后再参加测试");
        }
    }

    private List<Question> listQuestions(Long quizId) {
        return questionMapper.selectList(Wrappers.<Question>lambdaQuery()
                .eq(Question::getQuizId, quizId)
                .orderByAsc(Question::getSortOrder));
    }

    private void insertQuestions(Long quizId, List<QuizForm.QuestionForm> forms) {
        int order = 1;
        for (QuizForm.QuestionForm form : forms) {
            Question question = new Question();
            question.setQuizId(quizId);
            question.setContent(form.getContent());
            question.setOptionA(form.getOptionA());
            question.setOptionB(form.getOptionB());
            question.setOptionC(form.getOptionC());
            question.setOptionD(form.getOptionD());
            question.setAnswer(form.getAnswer() == null ? null : form.getAnswer().trim().toUpperCase());
            question.setScore(form.getScore());
            question.setSortOrder(order++);
            questionMapper.insert(question);
        }
    }

    /** 表单校验：选项必须是 A/B/C/D、分值必须为正 */
    private void validateForm(QuizForm form) {
        if (form.getDuration() == null || form.getDuration() <= 0) {
            throw new BizException(400, "限时分钟数必须大于 0");
        }
        if (form.getQuestions() == null || form.getQuestions().isEmpty()) {
            throw new BizException(400, "至少需要一道题目");
        }
        for (QuizForm.QuestionForm question : form.getQuestions()) {
            String answer = question.getAnswer() == null ? "" : question.getAnswer().trim().toUpperCase();
            if (!OPTIONS.contains(answer)) {
                throw new BizException(400, "正确答案只能是 A/B/C/D");
            }
            if (question.getScore() == null || question.getScore() <= 0) {
                throw new BizException(400, "题目分值必须大于 0");
            }
        }
    }

    private int sumScore(List<QuizForm.QuestionForm> questions) {
        return questions.stream().mapToInt(q -> q.getScore() == null ? 0 : q.getScore()).sum();
    }

    private List<GradingDetail> parseDetails(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<GradingDetail>>() {
            });
        } catch (Exception e) {
            log.warn("成绩明细解析失败，按空处理：{}", json, e);
            return List.of();
        }
    }
}
