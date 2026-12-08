package com.example.course.service;

import com.example.course.dto.ProgressDTO;
import com.example.course.entity.Progress;

import java.util.List;

/** 选课 + 学习进度 */
public interface EnrollService {

    /** 加入学习，重复调用不会报错 */
    void enroll(Long courseId);

    /** 退出课程，同时清掉该课程下的学习进度 */
    void quit(Long courseId);

    /** 当前学生在一门课下的全部课时进度 */
    List<Progress> listProgress(Long courseId);

    /** 播放过程中上报进度 */
    void report(ProgressDTO dto);
}
