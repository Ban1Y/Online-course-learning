package com.example.course.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.common.UserContext;
import com.example.course.dto.GradeForm;
import com.example.course.dto.HomeworkForm;
import com.example.course.dto.SubmitForm;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;
import com.example.course.entity.User;
import com.example.course.mapper.HomeworkMapper;
import com.example.course.mapper.HomeworkSubmitMapper;
import com.example.course.mapper.UserMapper;
import com.example.course.pattern.flow.HomeworkSubmitContext;
import com.example.course.pattern.flow.HomeworkSubmitFlow;
import com.example.course.service.CourseService;
import com.example.course.service.HomeworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 作业模块（后端 B）
 *
 * <p>职责：作业的增删改查 + 学生提交（委托 HomeworkSubmitFlow）+ 教师批改。
 * 设计上本类只做"编排 + 查询"，真正的提交算法在模板方法里，判分链路与事务边界都不在这里。</p>
 *
 * <p>//@UseCase:UC003（作业发布与提交）</p>
 */
@Service
@RequiredArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmitMapper homeworkSubmitMapper;
    private final UserMapper userMapper;
    private final CourseService courseService;
    private final HomeworkSubmitFlow homeworkSubmitFlow;

    @Override
    public List<Homework> listByCourse(Long courseId) {
        List<Homework> list = homeworkMapper.selectList(Wrappers.<Homework>lambdaQuery()
                .eq(Homework::getCourseId, courseId)
                .orderByAsc(Homework::getDeadline)
                .orderByDesc(Homework::getCreatedAt));
        if (list.isEmpty() || UserContext.isTeacher()) {
            return list;
        }

        // 学生视角：一次查出本人对这些作业的提交，避免逐条查询
        List<Long> homeworkIds = list.stream().map(Homework::getId).toList();
        Map<Long, HomeworkSubmit> submitMap = homeworkSubmitMapper.selectList(
                        Wrappers.<HomeworkSubmit>lambdaQuery()
                                .eq(HomeworkSubmit::getStudentId, UserContext.userId())
                                .in(HomeworkSubmit::getHomeworkId, homeworkIds))
                .stream().collect(Collectors.toMap(HomeworkSubmit::getHomeworkId, s -> s, (a, b) -> a));

        for (Homework homework : list) {
            HomeworkSubmit submit = submitMap.get(homework.getId());
            if (submit == null) {
                homework.setMyStatus(0);
            } else if (submit.getStatus() != null && submit.getStatus() == 1) {
                homework.setMyStatus(2);
                homework.setMyScore(submit.getScore());
            } else {
                homework.setMyStatus(1);
            }
        }
        return list;
    }

    @Override
    public Long create(Long courseId, HomeworkForm form) {
        courseService.requireMyCourse(courseId);

        Homework homework = new Homework();
        homework.setCourseId(courseId);
        homework.setTitle(form.getTitle());
        homework.setContent(form.getContent());
        homework.setDeadline(form.getDeadline());
        homeworkMapper.insert(homework);
        return homework.getId();
    }

    @Override
    public void update(Long homeworkId, HomeworkForm form) {
        Homework homework = requireHomework(homeworkId);
        courseService.requireMyCourse(homework.getCourseId());

        homework.setTitle(form.getTitle());
        homework.setContent(form.getContent());
        homework.setDeadline(form.getDeadline());
        homeworkMapper.updateById(homework);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long homeworkId) {
        Homework homework = requireHomework(homeworkId);
        courseService.requireMyCourse(homework.getCourseId());

        // 先删提交，再删作业，否则会留下孤儿数据
        homeworkSubmitMapper.delete(Wrappers.<HomeworkSubmit>lambdaQuery()
                .eq(HomeworkSubmit::getHomeworkId, homeworkId));
        homeworkMapper.deleteById(homeworkId);
    }

    @Override
    public Map<String, Object> detail(Long homeworkId) {
        Homework homework = requireHomework(homeworkId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("homework", homework);

        HomeworkSubmit mySubmit = null;
        if (!UserContext.isTeacher()) {
            mySubmit = homeworkSubmitMapper.selectOne(Wrappers.<HomeworkSubmit>lambdaQuery()
                    .eq(HomeworkSubmit::getHomeworkId, homeworkId)
                    .eq(HomeworkSubmit::getStudentId, UserContext.userId()));
        }
        data.put("mySubmit", mySubmit);
        return data;
    }

    @Override
    public void submit(Long homeworkId, SubmitForm form) {
        HomeworkSubmitContext ctx = new HomeworkSubmitContext(
                homeworkId, UserContext.userId(), form, LocalDateTime.now());
        homeworkSubmitFlow.submit(ctx);
    }

    @Override
    public List<HomeworkSubmit> listSubmits(Long homeworkId) {
        Homework homework = requireHomework(homeworkId);
        courseService.requireMyCourse(homework.getCourseId());

        List<HomeworkSubmit> list = homeworkSubmitMapper.selectList(
                Wrappers.<HomeworkSubmit>lambdaQuery()
                        .eq(HomeworkSubmit::getHomeworkId, homeworkId)
                        .orderByAsc(HomeworkSubmit::getStatus)
                        .orderByDesc(HomeworkSubmit::getSubmittedAt));
        if (list.isEmpty()) {
            return list;
        }

        List<Long> studentIds = list.stream().map(HomeworkSubmit::getStudentId).distinct().toList();
        Map<Long, String> nameMap = userMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(User::getId, User::getRealName, (a, b) -> a));
        for (HomeworkSubmit submit : list) {
            submit.setStudentName(nameMap.getOrDefault(submit.getStudentId(), "未知学生"));
            submit.setHomeworkTitle(homework.getTitle());
        }
        return list;
    }

    @Override
    public void grade(Long submitId, GradeForm form) {
        HomeworkSubmit submit = homeworkSubmitMapper.selectById(submitId);
        if (submit == null) {
            throw new BizException(404, "提交记录不存在");
        }
        Homework homework = requireHomework(submit.getHomeworkId());
        courseService.requireMyCourse(homework.getCourseId());

        submit.setScore(form.getScore());
        submit.setComment(form.getComment());
        submit.setStatus(1);
        submit.setGradedAt(LocalDateTime.now());
        homeworkSubmitMapper.updateById(submit);
    }

    private Homework requireHomework(Long homeworkId) {
        Homework homework = homeworkMapper.selectById(homeworkId);
        if (homework == null) {
            throw new BizException(404, "作业不存在");
        }
        return homework;
    }

}
