package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 作业表：挂在课程下 */
@Data
@TableName("t_homework")
public class Homework {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String title;

    /** 作业要求 */
    private String content;

    private LocalDateTime deadline;

    private LocalDateTime createdAt;

    // ---------- 展示字段 ----------

    /** 当前学生的提交状态：0 未提交 / 1 待批改 / 2 已批改（后端B实现时填充） */
    @TableField(exist = false)
    private Integer myStatus;

    @TableField(exist = false)
    private java.math.BigDecimal myScore;
}
