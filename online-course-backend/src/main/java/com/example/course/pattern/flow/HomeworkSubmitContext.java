package com.example.course.pattern.flow;

import com.example.course.dto.SubmitForm;
import com.example.course.entity.Homework;

import java.time.LocalDateTime;

/**
 * 作业提交上下文
 */
public class HomeworkSubmitContext {

    private final Long homeworkId;
    private final Long studentId;
    private final SubmitForm form;
    private final LocalDateTime now;

    private Homework homework;

    public HomeworkSubmitContext(Long homeworkId, Long studentId, SubmitForm form, LocalDateTime now) {
        this.homeworkId = homeworkId;
        this.studentId = studentId;
        this.form = form;
        this.now = now;
    }

    public Long getHomeworkId() {
        return homeworkId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public SubmitForm getForm() {
        return form;
    }

    public LocalDateTime getNow() {
        return now;
    }

    public Homework getHomework() {
        return homework;
    }

    public void setHomework(Homework homework) {
        this.homework = homework;
    }
}
