package com.example.course;

import com.example.course.common.BizException;
import com.example.course.common.RoleConstant;
import com.example.course.common.UserContext;
import com.example.course.dto.GradeForm;
import com.example.course.dto.SubmitForm;
import com.example.course.entity.Homework;
import com.example.course.entity.HomeworkSubmit;
import com.example.course.mapper.HomeworkMapper;
import com.example.course.service.HomeworkService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 作业模块集成测试：H2 内存库 + 真实 Service + 真实 Mapper
 *
 * <p>覆盖需求 E-01/H-03/H-04 与模板方法模式的两条分支（首次提交 / 覆盖提交）。</p>
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class HomeworkFlowTest {

    @Autowired
    private HomeworkService homeworkService;

    @Autowired
    private HomeworkMapper homeworkMapper;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("学生提交 → 教师批改 → 学生看到分数（主流程）")
    void submitThenGrade() {
        asStudent(2L);

        SubmitForm form = new SubmitForm();
        form.setContent("public class Student { ... }");
        form.setFileUrl("/uploads/file/202612/student.zip");
        homeworkService.submit(1L, form);

        Map<String, Object> detail = homeworkService.detail(1L);
        HomeworkSubmit submit = (HomeworkSubmit) detail.get("mySubmit");
        assertNotNull(submit, "提交后详情里应能查到我的提交");
        assertEquals(0, submit.getStatus(), "新提交应为待批改");

        List<Homework> list = homeworkService.listByCourse(1L);
        assertEquals(1, list.get(0).getMyStatus(), "学生视角应为待批改(1)");

        asTeacher(1L);
        GradeForm grade = new GradeForm();
        grade.setScore(new BigDecimal("88.5"));
        grade.setComment("构造函数写得不错");
        homeworkService.grade(submit.getId(), grade);

        asStudent(2L);
        List<Homework> after = homeworkService.listByCourse(1L);
        assertEquals(2, after.get(0).getMyStatus(), "批改后应为已批改(2)");
        assertEquals(0, new BigDecimal("88.5").compareTo(after.get(0).getMyScore()));

        asTeacher(1L);
        List<HomeworkSubmit> submits = homeworkService.listSubmits(1L);
        assertEquals(1, submits.size());
        assertEquals("李小明", submits.get(0).getStudentName(), "应补全学生姓名");
        assertEquals("第一次作业：设计一个学生类", submits.get(0).getHomeworkTitle());
    }

    @Test
    @DisplayName("截止前覆盖提交：分数与评语清空、回到待批改")
    void resubmitResetsGrading() {
        asStudent(2L);
        SubmitForm first = new SubmitForm();
        first.setContent("v1");
        homeworkService.submit(1L, first);
        HomeworkSubmit submit = (HomeworkSubmit) homeworkService.detail(1L).get("mySubmit");

        asTeacher(1L);
        GradeForm grade = new GradeForm();
        grade.setScore(new BigDecimal("60"));
        homeworkService.grade(submit.getId(), grade);

        asStudent(2L);
        SubmitForm second = new SubmitForm();
        second.setContent("v2");
        homeworkService.submit(1L, second);

        HomeworkSubmit after = (HomeworkSubmit) homeworkService.detail(1L).get("mySubmit");
        assertEquals("v2", after.getContent());
        assertEquals(0, after.getStatus());
        assertNull(after.getScore(), "覆盖提交后旧分数应清空");
        assertNull(after.getComment());
        assertNull(after.getGradedAt());
    }

    @Test
    @DisplayName("截止后提交被拒绝（H-03）")
    void rejectAfterDeadline() {
        Homework past = new Homework();
        past.setCourseId(1L);
        past.setTitle("已截止作业");
        past.setContent("x");
        past.setDeadline(LocalDateTime.now().minusHours(1));
        homeworkMapper.insert(past);

        asStudent(2L);
        SubmitForm form = new SubmitForm();
        form.setContent("迟到的作业");

        BizException ex = assertThrows(BizException.class,
                () -> homeworkService.submit(past.getId(), form));
        assertEquals(400, ex.getCode());
        assertTrue(ex.getMessage().contains("已截止"), ex.getMessage());
    }

    @Test
    @DisplayName("未选课学生不能提交作业")
    void rejectNotEnrolled() {
        asStudent(4L);
        SubmitForm form = new SubmitForm();
        form.setContent("我是旁听生");

        BizException ex = assertThrows(BizException.class,
                () -> homeworkService.submit(1L, form));
        assertEquals(403, ex.getCode());
    }

    @Test
    @DisplayName("非本人课程不能发布作业")
    void teacherCannotCreateHomeworkOnOthersCourse() {
        UserContext.set(new UserContext.LoginUser(99L, "other", "别的老师", RoleConstant.TEACHER));
        com.example.course.dto.HomeworkForm form = new com.example.course.dto.HomeworkForm();
        form.setTitle("越权作业");
        form.setDeadline(LocalDateTime.now().plusDays(1));

        BizException ex = assertThrows(BizException.class,
                () -> homeworkService.create(1L, form));
        assertEquals(403, ex.getCode());
    }

    private void asStudent(Long id) {
        UserContext.set(new UserContext.LoginUser(id, "student" + id, "学生" + id, RoleConstant.STUDENT));
    }

    private void asTeacher(Long id) {
        UserContext.set(new UserContext.LoginUser(id, "teacher" + id, "教师" + id, RoleConstant.TEACHER));
    }
}
