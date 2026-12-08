package com.example.course.service;

import com.example.course.common.PageResult;
import com.example.course.dto.CourseForm;
import com.example.course.entity.Course;

import java.util.List;

public interface CourseService {

    /** 课程列表（分页 + 按名称模糊搜索），学生只看已发布 */
    PageResult<Course> page(String keyword, long page, long size);

    /** 课程详情，含教师名、课时数、我的完成度 */
    Course detail(Long courseId);

    Long create(CourseForm form);

    void update(Long courseId, CourseForm form);

    void delete(Long courseId);

    /** 我的课程：教师=我创建的，学生=我选的 */
    List<Course> myCourses();

    /** 校验课程存在且属于当前教师，供课时等子资源复用 */
    Course requireMyCourse(Long courseId);
}
