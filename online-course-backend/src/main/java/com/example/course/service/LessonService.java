package com.example.course.service;

import com.example.course.dto.LessonForm;
import com.example.course.entity.Lesson;

import java.util.List;

public interface LessonService {

    /** 某课程下的课时列表，按 sortOrder 升序 */
    List<Lesson> listByCourse(Long courseId);

    /** 取单个课时，不存在抛 404 */
    Lesson requireById(Long lessonId);

    /** 新增课时（只有课程所属教师可以） */
    Long create(Long courseId, LessonForm form);

    void update(Long lessonId, LessonForm form);

    void delete(Long lessonId);

    /** 校验课时所属课程归当前教师所有，供进度等模块复用 */
    Lesson requireMyLesson(Long lessonId);
}
