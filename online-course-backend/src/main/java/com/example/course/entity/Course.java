package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 课程表 */
@Data
@TableName("t_course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String cover;

    private String description;

    private Long teacherId;

    /** 1 已发布 / 0 草稿或下架 */
    private Integer status;

    private LocalDateTime createdAt;

    // ---------- 以下字段不存数据库，仅用于返回给前端展示 ----------

    /** 教师姓名 */
    @TableField(exist = false)
    private String teacherName;

    /** 课时总数 */
    @TableField(exist = false)
    private Integer lessonCount;

    /** 当前学生已完成的课时数 */
    @TableField(exist = false)
    private Integer finishedCount;

    /** 当前学生是否已选课 */
    @TableField(exist = false)
    private Boolean enrolled;
}
