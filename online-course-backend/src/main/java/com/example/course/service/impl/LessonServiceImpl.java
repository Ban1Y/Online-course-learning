package com.example.course.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.dto.LessonForm;
import com.example.course.entity.Lesson;
import com.example.course.entity.Progress;
import com.example.course.mapper.LessonMapper;
import com.example.course.mapper.ProgressMapper;
import com.example.course.service.CourseService;
import com.example.course.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonMapper lessonMapper;
    private final ProgressMapper progressMapper;
    private final CourseService courseService;

    @Override
    public List<Lesson> listByCourse(Long courseId) {
        return lessonMapper.selectList(Wrappers.<Lesson>lambdaQuery()
                .eq(Lesson::getCourseId, courseId)
                .orderByAsc(Lesson::getSortOrder)
                .orderByAsc(Lesson::getId));
    }

    @Override
    public Lesson requireById(Long lessonId) {
        Lesson lesson = lessonMapper.selectById(lessonId);
        if (lesson == null) {
            throw new BizException(404, "课时不存在");
        }
        return lesson;
    }

    @Override
    public Long create(Long courseId, LessonForm form) {
        courseService.requireMyCourse(courseId);

        Lesson lesson = new Lesson();
        lesson.setCourseId(courseId);
        lesson.setTitle(form.getTitle());
        lesson.setVideoUrl(form.getVideoUrl());
        lesson.setDuration(form.getDuration() == null ? 0 : form.getDuration());
        lesson.setSortOrder(form.getSortOrder() == null ? nextSortOrder(courseId) : form.getSortOrder());
        lessonMapper.insert(lesson);
        return lesson.getId();
    }

    @Override
    public void update(Long lessonId, LessonForm form) {
        Lesson lesson = requireMyLesson(lessonId);
        lesson.setTitle(form.getTitle());
        lesson.setVideoUrl(form.getVideoUrl());
        if (form.getDuration() != null) {
            lesson.setDuration(form.getDuration());
        }
        if (form.getSortOrder() != null) {
            lesson.setSortOrder(form.getSortOrder());
        }
        lessonMapper.updateById(lesson);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long lessonId) {
        Lesson lesson = requireMyLesson(lessonId);
        // 课时删掉后对应的学习进度也没意义了
        progressMapper.delete(Wrappers.<Progress>lambdaQuery().eq(Progress::getLessonId, lessonId));
        lessonMapper.deleteById(lesson.getId());
    }

    @Override
    public Lesson requireMyLesson(Long lessonId) {
        Lesson lesson = requireById(lessonId);
        courseService.requireMyCourse(lesson.getCourseId());
        return lesson;
    }

    /** 新课时默认排在最后 */
    private int nextSortOrder(Long courseId) {
        Long count = lessonMapper.selectCount(Wrappers.<Lesson>lambdaQuery()
                .eq(Lesson::getCourseId, courseId));
        return count.intValue() + 1;
    }
}
