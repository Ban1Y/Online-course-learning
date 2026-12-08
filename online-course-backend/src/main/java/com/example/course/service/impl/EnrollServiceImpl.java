package com.example.course.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.course.common.BizException;
import com.example.course.common.UserContext;
import com.example.course.dto.ProgressDTO;
import com.example.course.entity.Course;
import com.example.course.entity.Enroll;
import com.example.course.entity.Lesson;
import com.example.course.entity.Progress;
import com.example.course.mapper.CourseMapper;
import com.example.course.mapper.EnrollMapper;
import com.example.course.mapper.LessonMapper;
import com.example.course.mapper.ProgressMapper;
import com.example.course.service.EnrollService;
import com.example.course.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollServiceImpl implements EnrollService {

    /** 播放到 95% 就算学完 */
    private static final double FINISH_RATIO = 0.95;

    private final EnrollMapper enrollMapper;
    private final ProgressMapper progressMapper;
    private final CourseMapper courseMapper;
    private final LessonMapper lessonMapper;
    private final LessonService lessonService;

    @Override
    public void enroll(Long courseId) {
        Long me = requireStudentId();
        Course course = courseMapper.selectById(courseId);
        if (course == null || course.getStatus() == null || course.getStatus() != 1) {
            throw new BizException(404, "课程不存在或已下架");
        }
        // 幂等：已经选过就直接返回
        Long exists = enrollMapper.selectCount(Wrappers.<Enroll>lambdaQuery()
                .eq(Enroll::getStudentId, me).eq(Enroll::getCourseId, courseId));
        if (exists > 0) {
            return;
        }
        Enroll enroll = new Enroll();
        enroll.setStudentId(me);
        enroll.setCourseId(courseId);
        enrollMapper.insert(enroll);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void quit(Long courseId) {
        Long me = requireStudentId();
        enrollMapper.delete(Wrappers.<Enroll>lambdaQuery()
                .eq(Enroll::getStudentId, me).eq(Enroll::getCourseId, courseId));

        List<Long> lessonIds = lessonMapper.selectList(Wrappers.<Lesson>lambdaQuery()
                        .eq(Lesson::getCourseId, courseId))
                .stream().map(Lesson::getId).toList();
        if (!lessonIds.isEmpty()) {
            progressMapper.delete(Wrappers.<Progress>lambdaQuery()
                    .eq(Progress::getStudentId, me)
                    .in(Progress::getLessonId, lessonIds));
        }
    }

    @Override
    public List<Progress> listProgress(Long courseId) {
        Long me = UserContext.userId();
        List<Long> lessonIds = lessonMapper.selectList(Wrappers.<Lesson>lambdaQuery()
                        .eq(Lesson::getCourseId, courseId))
                .stream().map(Lesson::getId).toList();
        if (lessonIds.isEmpty()) {
            return Collections.emptyList();
        }
        return progressMapper.selectList(Wrappers.<Progress>lambdaQuery()
                .eq(Progress::getStudentId, me)
                .in(Progress::getLessonId, lessonIds));
    }

    @Override
    public void report(ProgressDTO dto) {
        Long me = requireStudentId();
        Lesson lesson = lessonService.requireById(dto.getLessonId());

        int position = Math.max(dto.getPosition(), 0);
        boolean finished = Boolean.TRUE.equals(dto.getFinished());
        if (!finished && lesson.getDuration() != null && lesson.getDuration() > 0) {
            finished = position >= lesson.getDuration() * FINISH_RATIO;
        }

        Progress progress = progressMapper.selectOne(Wrappers.<Progress>lambdaQuery()
                .eq(Progress::getStudentId, me)
                .eq(Progress::getLessonId, lesson.getId()));

        if (progress == null) {
            progress = new Progress();
            progress.setStudentId(me);
            progress.setLessonId(lesson.getId());
            progress.setPosition(position);
            progress.setFinished(finished ? 1 : 0);
            progressMapper.insert(progress);
        } else {
            progress.setPosition(position);
            // 已完成的不会被后来的上报改回未完成
            if (finished) {
                progress.setFinished(1);
            }
            progressMapper.updateById(progress);
        }
    }

    private Long requireStudentId() {
        if (UserContext.isTeacher()) {
            throw new BizException(403, "教师账号不需要选课或记录学习进度");
        }
        return UserContext.userId();
    }
}
