package com.example.course;

import com.example.course.common.BizException;
import com.example.course.common.RoleConstant;
import com.example.course.common.UserContext;
import com.example.course.dto.QuizForm;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Quiz;
import com.example.course.pattern.session.QuizSessionRegistry;
import com.example.course.pattern.validation.SubmitCheckChain;
import com.example.course.service.QuizService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 在线测试集成测试：取卷、判分、重复交卷、超时、责任链顺序、策略判分
 *
 * <p>对应需求 Q-03（不返回答案）、Q-04（逐题判分/只允许一次）、Q-06（限时）。</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class QuizFlowTest {

    @Autowired
    private QuizService quizService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private QuizSessionRegistry quizSessionRegistry;

    @Autowired
    private SubmitCheckChain submitCheckChain;

    @AfterEach
    void tearDown() {
        UserContext.clear();
        quizSessionRegistry.clear(1L, 2L);
        quizSessionRegistry.clear(1L, 3L);
    }

    @Test
    @DisplayName("取卷不返回答案，交卷按策略判分并落明细")
    void paperAndSubmit() throws Exception {
        asStudent(2L);

        Map<String, Object> paper = quizService.paper(1L);
        assertTrue(paper.containsKey("quiz"));
        List<?> questions = (List<?>) paper.get("questions");
        assertEquals(3, questions.size());
        assertTrue(((Number) paper.get("remainingSeconds")).intValue() > 0);

        JsonNode json = objectMapper.valueToTree(paper);
        for (JsonNode q : json.get("questions")) {
            assertFalse(q.has("answer"), "取卷接口绝不能返回正确答案");
        }

        // 第 1、2 题答对（5+5），第 3 题答错（10 分不得）
        Map<String, Object> result = quizService.submit(1L, answers("B", "A", "C"));
        assertEquals(10, result.get("score"));
        assertEquals(20, result.get("totalScore"));
        assertEquals(2, result.get("correctCount"));
        assertEquals(3, result.get("questionCount"));

        Map<String, Object> record = quizService.myRecord(1L);
        assertEquals(10, record.get("score"));
        assertEquals(20, record.get("totalScore"));
        List<?> details = (List<?>) record.get("details");
        assertEquals(3, details.size());
        Map<?, ?> third = (Map<?, ?>) details.get(2);
        assertEquals("C", third.get("myAnswer"));
        assertEquals("B", third.get("answer"));
        assertEquals(false, third.get("correct"));
        assertEquals(10, third.get("score"));
    }

    @Test
    @DisplayName("同一份试卷只允许提交一次（Q-04）")
    void rejectRepeatSubmit() {
        asStudent(2L);
        quizService.submit(1L, answers("B", "A", "B"));

        BizException ex = assertThrows(BizException.class,
                () -> quizService.submit(1L, answers("B", "A", "B")));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("已提交"), ex.getMessage());
    }

    @Test
    @DisplayName("超过限时后交卷被拒绝（Q-06，服务端计时）")
    void rejectTimeout() {
        asStudent(2L);
        // 模拟 30 分钟前开考，而试卷只允许 15 分钟
        quizSessionRegistry.startIfAbsent(1L, 2L, LocalDateTime.now().minusMinutes(30));

        BizException ex = assertThrows(BizException.class,
                () -> quizService.submit(1L, answers("B", "A", "B")));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("已结束"), ex.getMessage());
    }

    @Test
    @DisplayName("答案包含其他试卷题目时被责任链拦截")
    void rejectAlienQuestion() {
        asStudent(2L);
        quizSessionRegistry.startIfAbsent(1L, 2L, LocalDateTime.now());

        QuizSubmitForm form = new QuizSubmitForm();
        QuizSubmitForm.AnswerItem item = new QuizSubmitForm.AnswerItem();
        item.setQuestionId(999L);
        item.setAnswer("A");
        form.setAnswers(List.of(item));

        BizException ex = assertThrows(BizException.class,
                () -> quizService.submit(1L, form));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("不属于本试卷"), ex.getMessage());
    }

    @Test
    @DisplayName("责任链按 @Order 组装：重复提交 → 限时 → 答案合法性")
    void chainOrder() {
        assertEquals(List.of("REPEAT_SUBMIT", "TIME_LIMIT", "ANSWER_INTEGRITY"),
                submitCheckChain.ruleNames());
    }

    @Test
    @DisplayName("教师创建试卷：总分自动累加、题目按顺序写入")
    void createQuiz() {
        asTeacher(1L);
        QuizForm form = new QuizForm();
        form.setTitle("第二章小测");
        form.setDuration(10);
        form.setQuestions(List.of(question("Java 的编译命令是？", "B"),
                question("JDK 包含 JRE 吗？", "A")));

        Long quizId = quizService.create(1L, form);
        Quiz quiz = quizService.listByCourse(1L).stream()
                .filter(q -> q.getId().equals(quizId)).findFirst().orElseThrow();
        assertEquals(10, quiz.getTotalScore(), "两道 5 分题的总分应为 10");
        assertEquals(2, quiz.getQuestionCount());
    }

    @Test
    @DisplayName("已有学生提交后禁止改题，避免历史成绩失真")
    void rejectUpdateAfterSubmission() {
        asStudent(2L);
        quizService.submit(1L, answers("B", "A", "B"));

        asTeacher(1L);
        QuizForm form = new QuizForm();
        form.setTitle("改过的标题");
        form.setDuration(20);
        form.setQuestions(List.of(question("新题", "A")));

        BizException ex = assertThrows(BizException.class,
                () -> quizService.update(1L, form));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("不能再修改"), ex.getMessage());
    }

    private QuizForm.QuestionForm question(String content, String correctOptionLetter) {
        QuizForm.QuestionForm q = new QuizForm.QuestionForm();
        q.setContent(content);
        q.setOptionA("A 选项");
        q.setOptionB("B 选项");
        q.setOptionC("C 选项");
        q.setOptionD("D 选项");
        q.setAnswer(correctOptionLetter);
        q.setScore(5);
        return q;
    }

    private QuizSubmitForm answers(String a1, String a2, String a3) {
        List<QuizSubmitForm.AnswerItem> items = new ArrayList<>();
        long[] ids = {1L, 2L, 3L};
        String[] values = {a1, a2, a3};
        for (int i = 0; i < ids.length; i++) {
            QuizSubmitForm.AnswerItem item = new QuizSubmitForm.AnswerItem();
            item.setQuestionId(ids[i]);
            item.setAnswer(values[i]);
            items.add(item);
        }
        QuizSubmitForm form = new QuizSubmitForm();
        form.setAnswers(items);
        return form;
    }

    private void asStudent(Long id) {
        UserContext.set(new UserContext.LoginUser(id, "student" + id, "学生" + id, RoleConstant.STUDENT));
    }

    private void asTeacher(Long id) {
        UserContext.set(new UserContext.LoginUser(id, "teacher" + id, "教师" + id, RoleConstant.TEACHER));
    }
}
