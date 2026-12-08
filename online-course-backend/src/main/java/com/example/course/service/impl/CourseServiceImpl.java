package com.example.course.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.course.common.BizException;
import com.example.course.common.PageResult;
import com.example.course.common.UserContext;
import com.example.course.dto.CourseForm;
import com.example.course.entity.Course;
import com.example.course.entity.Enroll;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;
import com.example.course.entity.Lesson;
import com.example.course.entity.Progress;
import com.example.course.entity.Question;
import com.example.course.entity.Quiz;
import com.example.course.entity.QuizRecord;
import com.example.course.entity.User;
import com.example.course.mapper.CourseMapper;
import com.example.course.mapper.EnrollMapper;
import com.example.course.mapper.HomeworkMapper;
import com.example.course.mapper.HomeworkSubmitMapper;
import com.example.course.mapper.LessonMapper;
import com.example.course.mapper.ProgressMapper;
import com.example.course.mapper.QuestionMapper;
import com.example.course.mapper.QuizMapper;
import com.example.course.mapper.QuizRecordMapper;
import com.example.course.mapper.UserMapper;
import com.example.course.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    private final LessonMapper lessonMapper;
    private final EnrollMapper enrollMapper;
    private final ProgressMapper progressMapper;
    private final UserMapper userMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmitMapper homeworkSubmitMapper;
    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final QuizRecordMapper quizRecordMapper;

    @Override
    public PageResult<Course> page(String keyword, long page, long size) {
        LambdaQueryWrapper<Course> qw = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            qw.like(Course::getTitle, keyword.trim());
        }
        // 前台课程列表只展示已发布的，教师自己的草稿在"我的课程"里看
        qw.eq(Course::getStatus, 1);
        qw.orderByDesc(Course::getCreatedAt);

        Page<Course> result = courseMapper.selectPage(new Page<>(page, size), qw);
        fillDisplayFields(result.getRecords());
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public Course detail(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(404, "课程不存在");
        }
        List<Lesson> lessons = lessonMapper.selectList(
                Wrappers.<Lesson>lambdaQuery().eq(Lesson::getCourseId, courseId));
        course.setLessonCount(lessons.size());

        User teacher = userMapper.selectById(course.getTeacherId());
        course.setTeacherName(teacher == null ? "未知教师" : teacher.getRealName());

        if (!UserContext.isTeacher()) {
            if (course.getStatus() == null || course.getStatus() != 1) {
                throw new BizException(404, "课程不存在或已下架");
            }
            Long me = UserContext.userId();
            Long enrolledCount = enrollMapper.selectCount(Wrappers.<Enroll>lambdaQuery()
                    .eq(Enroll::getCourseId, courseId).eq(Enroll::getStudentId, me));
            course.setEnrolled(enrolledCount > 0);
            course.setFinishedCount(countFinished(me, lessons));
        }
        return course;
    }

    @Override
    public Long create(CourseForm form) {
        Course course = new Course();
        course.setTitle(form.getTitle());
        course.setCover(form.getCover());
        course.setDescription(form.getDescription());
        course.setStatus(form.getStatus() == null ? 1 : form.getStatus());
        course.setTeacherId(UserContext.userId());
        courseMapper.insert(course);
        return course.getId();
    }

    @Override
    public void update(Long courseId, CourseForm form) {
        Course course = requireMyCourse(courseId);
        course.setTitle(form.getTitle());
        course.setCover(form.getCover());
        course.setDescription(form.getDescription());
        if (form.getStatus() != null) {
            course.setStatus(form.getStatus());
        }
        courseMapper.updateById(course);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long courseId) {
        requireMyCourse(courseId);

        List<Long> lessonIds = lessonMapper.selectList(
                        Wrappers.<Lesson>lambdaQuery().eq(Lesson::getCourseId, courseId))
                .stream().map(Lesson::getId).toList();
        if (!lessonIds.isEmpty()) {
            progressMapper.delete(Wrappers.<Progress>lambdaQuery().in(Progress::getLessonId, lessonIds));
        }
        lessonMapper.delete(Wrappers.<Lesson>lambdaQuery().eq(Lesson::getCourseId, courseId));
        enrollMapper.delete(Wrappers.<Enroll>lambdaQuery().eq(Enroll::getCourseId, courseId));
        // 作业：先删提交，再删作业（后端B 的作业表）
        List<Long> homeworkIds = homeworkMapper.selectList(Wrappers.<Homework>lambdaQuery()
                        .eq(Homework::getCourseId, courseId))
                .stream().map(Homework::getId).toList();
        if (!homeworkIds.isEmpty()) {
            homeworkSubmitMapper.delete(Wrappers.<HomeworkSubmit>lambdaQuery()
                    .in(HomeworkSubmit::getHomeworkId, homeworkIds));
            homeworkMapper.delete(Wrappers.<Homework>lambdaQuery().eq(Homework::getCourseId, courseId));
        }
        // 测试：先删成绩、题目，再删测试（后端B 的测试表）
        List<Long> quizIds = quizMapper.selectList(Wrappers.<Quiz>lambdaQuery()
                        .eq(Quiz::getCourseId, courseId))
                .stream().map(Quiz::getId).toList();
        if (!quizIds.isEmpty()) {
            quizRecordMapper.delete(Wrappers.<QuizRecord>lambdaQuery().in(QuizRecord::getQuizId, quizIds));
            questionMapper.delete(Wrappers.<Question>lambdaQuery().in(Question::getQuizId, quizIds));
            quizMapper.delete(Wrappers.<Quiz>lambdaQuery().eq(Quiz::getCourseId, courseId));
        }
        courseMapper.deleteById(courseId);
    }

    @Override
    public List<Course> myCourses() {
        List<Course> list;
        if (UserContext.isTeacher()) {
            list = courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                    .eq(Course::getTeacherId, UserContext.userId())
                    .orderByDesc(Course::getCreatedAt));
        } else {
            List<Long> courseIds = enrollMapper.selectList(Wrappers.<Enroll>lambdaQuery()
                            .eq(Enroll::getStudentId, UserContext.userId()))
                    .stream().map(Enroll::getCourseId).toList();
            if (courseIds.isEmpty()) {
                return Collections.emptyList();
            }
            list = courseMapper.selectList(Wrappers.<Course>lambdaQuery()
                    .in(Course::getId, courseIds)
                    .orderByDesc(Course::getCreatedAt));
        }
        fillDisplayFields(list);
        return list;
    }

    @Override
    public Course requireMyCourse(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BizException(404, "课程不存在");
        }
        if (!UserContext.isTeacher()) {
            throw new BizException(403, "只有教师可以操作课程");
        }
        if (!course.getTeacherId().equals(UserContext.userId())) {
            throw new BizException(403, "只能操作自己创建的课程");
        }
        return course;
    }

    // ------------------------------------------------------------------
    // 内部方法：批量补全 teacherName / lessonCount / enrolled
    // ------------------------------------------------------------------

    private void fillDisplayFields(List<Course> courses) {
        if (courses == null || courses.isEmpty()) {
            return;
        }
        // 教师姓名：一次查出来做映射，避免 N+1
        List<Long> teacherIds = courses.stream().map(Course::getTeacherId).distinct().toList();
        Map<Long, String> nameMap = userMapper.selectBatchIds(teacherIds).stream()
                .collect(Collectors.toMap(User::getId, User::getRealName));

        // 课时数：一次查出这些课程的全部课时，在内存里分组统计
        List<Long> courseIds = courses.stream().map(Course::getId).toList();
        List<Lesson> lessons = lessonMapper.selectList(Wrappers.<Lesson>lambdaQuery()
                .in(Lesson::getCourseId, courseIds));
        Map<Long, List<Lesson>> lessonMap = lessons.stream()
                .collect(Collectors.groupingBy(Lesson::getCourseId));

        // 学生：标记是否已选课
        Map<Long, Boolean> enrolledMap = Collections.emptyMap();
        if (!UserContext.isTeacher()) {
            List<Enroll> enrolls = enrollMapper.selectList(Wrappers.<Enroll>lambdaQuery()
                    .eq(Enroll::getStudentId, UserContext.userId())
                    .in(Enroll::getCourseId, courseIds));
            enrolledMap = enrolls.stream().collect(Collectors.toMap(Enroll::getCourseId, e -> true, (a, b) -> a));
        }

        for (Course course : courses) {
            course.setTeacherName(nameMap.getOrDefault(course.getTeacherId(), "未知教师"));
            List<Lesson> ls = lessonMap.getOrDefault(course.getId(), Collections.emptyList());
            course.setLessonCount(ls.size());
            if (!UserContext.isTeacher()) {
                course.setEnrolled(enrolledMap.containsKey(course.getId()));
                course.setFinishedCount(countFinished(UserContext.userId(), ls));
            }
        }
    }

    /** 统计某学生在给定课时集合中已完成的条数 */
    private int countFinished(Long studentId, List<Lesson> lessons) {
        if (lessons.isEmpty()) {
            return 0;
        }
        List<Long> lessonIds = lessons.stream().map(Lesson::getId).toList();
        return Math.toIntExact(progressMapper.selectCount(Wrappers.<Progress>lambdaQuery()
                .eq(Progress::getStudentId, studentId)
                .eq(Progress::getFinished, 1)
                .in(Progress::getLessonId, lessonIds)));
    }
}
