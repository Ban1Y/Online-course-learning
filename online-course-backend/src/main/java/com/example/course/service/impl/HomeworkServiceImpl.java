package com.example.course.service.impl;

import com.example.course.common.BizException;
import com.example.course.dto.GradeForm;
import com.example.course.dto.HomeworkForm;
import com.example.course.dto.SubmitForm;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;
import com.example.course.mapper.EnrollMapper;
import com.example.course.mapper.HomeworkMapper;
import com.example.course.mapper.HomeworkSubmitMapper;
import com.example.course.mapper.UserMapper;
import com.example.course.service.CourseService;
import com.example.course.service.HomeworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 作业模块骨架 —— 待后端B实现
 *
 * 依赖已经注入好了，B 只需要把每个方法里的 throw 换成真正的业务逻辑。
 * 实现要点见各方法注释，数据库表：t_homework / t_homework_submit。
 */
@Service
@RequiredArgsConstructor
public class HomeworkServiceImpl implements HomeworkService {

    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmitMapper homeworkSubmitMapper;
    private final EnrollMapper enrollMapper;
    private final UserMapper userMapper;
    private final CourseService courseService;

    @Override
    public List<Homework> listByCourse(Long courseId) {
        // TODO 后端B：按 course_id 查作业，按 deadline 升序
        //            学生还要查自己的提交记录，填充 myStatus / myScore
        // 暂时返回空列表，保证前端课程详情页能正常渲染（不弹错误提示）
        return List.of();
    }

    @Override
    public Long create(Long courseId, HomeworkForm form) {
        // TODO 后端B：courseService.requireMyCourse(courseId) 校验归属后 insert
        throw todo("发布作业");
    }

    @Override
    public void update(Long homeworkId, HomeworkForm form) {
        // TODO 后端B：查作业 -> 用 homework.getCourseId() 走 requireMyCourse 校验 -> updateById
        throw todo("编辑作业");
    }

    @Override
    public void delete(Long homeworkId) {
        // TODO 后端B：先删 t_homework_submit 再删 t_homework（加 @Transactional）
        throw todo("删除作业");
    }

    @Override
    public Map<String, Object> detail(Long homeworkId) {
        // TODO 后端B：返回 Map.of("homework", homework, "mySubmit", submitOrNull)
        throw todo("作业详情");
    }

    @Override
    public void submit(Long homeworkId, SubmitForm form) {
        // TODO 后端B：
        //   1. 作业不存在 -> 404；LocalDateTime.now() 晚于 deadline -> BizException("作业已截止")
        //   2. 按 (homeworkId, studentId) 查已有提交：有则 update，没有则 insert
        //   3. 覆盖提交后 status 重置为 0，score / comment 清空
        throw todo("提交作业");
    }

    @Override
    public List<HomeworkSubmit> listSubmits(Long homeworkId) {
        // TODO 后端B：校验作业归属 -> 查提交列表 -> 填 studentName
        throw todo("提交列表");
    }

    @Override
    public void grade(Long submitId, GradeForm form) {
        // TODO 后端B：校验该提交所属作业的课程归属 -> 写 score / comment / status=1 / gradedAt
        throw todo("批改作业");
    }

    private BizException todo(String action) {
        return new BizException(501, action + "接口尚未实现（负责人：后端B）");
    }
}
