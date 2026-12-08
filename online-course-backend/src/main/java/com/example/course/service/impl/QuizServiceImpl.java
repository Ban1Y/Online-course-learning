package com.example.course.service.impl;

import com.example.course.common.BizException;
import com.example.course.dto.QuizForm;
import com.example.course.dto.QuizSubmitForm;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;
import com.example.course.mapper.QuestionMapper;
import com.example.course.mapper.QuizMapper;
import com.example.course.mapper.QuizRecordMapper;
import com.example.course.mapper.UserMapper;
import com.example.course.service.CourseService;
import com.example.course.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 在线测试模块骨架 —— 待后端B实现
 *
 * 数据库表：t_quiz / t_question / t_quiz_record。
 * 判分逻辑必须是后端做，前端只展示返回的对错结果。
 */
@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final QuizRecordMapper quizRecordMapper;
    private final UserMapper userMapper;
    private final CourseService courseService;

    @Override
    public List<Quiz> listByCourse(Long courseId) {
        // TODO 后端B：查测试列表，统计题目数；学生再查 t_quiz_record 填充 myScore
        // 暂时返回空列表，保证前端课程详情页能正常渲染（不弹错误提示）
        return List.of();
    }

    @Override
    public Long create(Long courseId, QuizForm form) {
        // TODO 后端B：
        //   1. courseService.requireMyCourse(courseId)
        //   2. totalScore = 各题 score 之和
        //   3. 插 t_quiz，再批量插 t_question（sortOrder 用下标）
        //   必须有 @Transactional
        throw todo("创建测试");
    }

    @Override
    public void update(Long quizId, QuizForm form) {
        // TODO 后端B：删掉旧题目再按新表单插入，同时重算 totalScore
        throw todo("编辑测试");
    }

    @Override
    public void delete(Long quizId) {
        // TODO 后端B：级联删 t_question 与 t_quiz_record
        throw todo("删除测试");
    }

    @Override
    public Map<String, Object> paper(Long quizId) {
        // TODO 后端B：Question.answer 上有 @JsonIgnore，直接返回实体就不会泄露答案
        //   返回 Map.of("quiz", quiz, "questions", questions)
        throw todo("获取试卷");
    }

    @Override
    public Map<String, Object> submit(Long quizId, QuizSubmitForm form) {
        // TODO 后端B（核心）：
        //   1. 已存在记录 -> BizException("你已提交过该测试")
        //   2. now - 开始时间 > duration -> 拒绝；简化实现可用"提交时校验 + 前端倒计时"
        //   3. 逐题比对 answer，累加 score，生成明细 JSON 存 answers_json
        //   4. 返回 score / totalScore / correctCount / questionCount
        //   全程 @Transactional
        throw todo("交卷判分");
    }

    @Override
    public Map<String, Object> myRecord(Long quizId) {
        // TODO 后端B：查自己的 t_quiz_record，解析 answers_json 返回逐题对错
        throw todo("我的成绩");
    }

    @Override
    public List<QuizRecord> listRecords(Long quizId) {
        // TODO 后端B：校验测试归属 -> 查全部成绩 -> 填 studentName；未参加的学生可选补空行
        throw todo("全班成绩");
    }

    private BizException todo(String action) {
        return new BizException(501, action + "接口尚未实现（负责人：后端B）");
    }
}
