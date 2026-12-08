package com.example.course.service;

import com.example.course.dto.GradeForm;
import com.example.course.dto.HomeworkForm;
import com.example.course.dto.SubmitForm;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;

import java.util.List;
import java.util.Map;

/**
 * 作业模块（负责人：后端B）
 *
 * 实现类 HomeworkServiceImpl 里目前是空壳，方法都抛 501，
 * 按下面的注释逐个补全即可，Controller 和前端不用改。
 */
public interface HomeworkService {

    /** 课程下作业列表，教师看到全部，学生额外填充 myStatus / myScore */
    List<Homework> listByCourse(Long courseId);

    /** 发布作业，只有课程所属教师可以 */
    Long create(Long courseId, HomeworkForm form);

    void update(Long homeworkId, HomeworkForm form);

    /** 删除作业及其全部提交记录 */
    void delete(Long homeworkId);

    /** 作业详情：{ homework, mySubmit } */
    Map<String, Object> detail(Long homeworkId);

    /** 学生提交作业：校验截止时间、截止前允许覆盖 */
    void submit(Long homeworkId, SubmitForm form);

    /** 教师查看某作业的全部提交 */
    List<HomeworkSubmit> listSubmits(Long homeworkId);

    /** 教师批改 */
    void grade(Long submitId, GradeForm form);
}
