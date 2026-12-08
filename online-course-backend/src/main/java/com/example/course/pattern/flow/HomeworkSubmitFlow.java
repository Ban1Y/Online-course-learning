package com.example.course.pattern.flow;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.entity.Enroll;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;
import com.example.course.mapper.EnrollMapper;
import com.example.course.mapper.HomeworkMapper;
import com.example.course.mapper.HomeworkSubmitMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 作业提交流程：校验选课与截止时间 → 覆盖式落库
 *
 * <p>//@Pattern:TemplateMethod
 * //@UseCase:UC-HOMEWORK-SUBMIT（学生提交作业）</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class HomeworkSubmitFlow extends AbstractSubmitFlow<HomeworkSubmitContext, Void> {

    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmitMapper homeworkSubmitMapper;
    private final EnrollMapper enrollMapper;

    @Override
    protected void prepare(HomeworkSubmitContext ctx) {
        Homework homework = homeworkMapper.selectById(ctx.getHomeworkId());
        if (homework == null) {
            throw new BizException(404, "作业不存在");
        }
        ctx.setHomework(homework);

        Long enrolled = enrollMapper.selectCount(Wrappers.<Enroll>lambdaQuery()
                .eq(Enroll::getCourseId, homework.getCourseId())
                .eq(Enroll::getStudentId, ctx.getStudentId()));
        if (enrolled == null || enrolled == 0) {
            throw new BizException(403, "请先选修该课程后再提交作业");
        }

        if (homework.getDeadline() != null && ctx.getNow().isAfter(homework.getDeadline())) {
            throw new BizException(400, "作业已截止，不能再提交（截止时间 "
                    + homework.getDeadline() + "）");
        }
    }

    @Override
    protected Void execute(HomeworkSubmitContext ctx) {
        HomeworkSubmit existing = homeworkSubmitMapper.selectOne(Wrappers.<HomeworkSubmit>lambdaQuery()
                .eq(HomeworkSubmit::getHomeworkId, ctx.getHomeworkId())
                .eq(HomeworkSubmit::getStudentId, ctx.getStudentId()));

        if (existing == null) {
            HomeworkSubmit submit = new HomeworkSubmit();
            submit.setHomeworkId(ctx.getHomeworkId());
            submit.setStudentId(ctx.getStudentId());
            submit.setContent(ctx.getForm().getContent());
            submit.setFileUrl(ctx.getForm().getFileUrl());
            submit.setStatus(0);
            submit.setSubmittedAt(ctx.getNow());
            homeworkSubmitMapper.insert(submit);
            log.info("学生 {} 首次提交作业 {}", ctx.getStudentId(), ctx.getHomeworkId());
        } else {
            // 需求 H-04：截止前允许覆盖，批改结果作废、回到待批改
            existing.setContent(ctx.getForm().getContent());
            existing.setFileUrl(ctx.getForm().getFileUrl());
            existing.setStatus(0);
            existing.setScore(null);
            existing.setComment(null);
            existing.setGradedAt(null);
            existing.setSubmittedAt(ctx.getNow());
            homeworkSubmitMapper.updateById(existing);
            log.info("学生 {} 覆盖提交作业 {}", ctx.getStudentId(), ctx.getHomeworkId());
        }
        return null;
    }
}
