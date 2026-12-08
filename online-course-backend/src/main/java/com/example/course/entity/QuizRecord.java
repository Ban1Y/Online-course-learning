package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 测试成绩表：一个学生对一份测试只允许提交一次 */
@Data
@TableName("t_quiz_record")
public class QuizRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long quizId;

    private Long studentId;

    private Integer score;

    /** 逐题作答明细 [{"questionId":1,"answer":"A","correct":true}] */
    private String answersJson;

    private LocalDateTime submittedAt;

    // ---------- 展示字段 ----------

    @TableField(exist = false)
    private String studentName;

    @TableField(exist = false)
    private String quizTitle;

    @TableField(exist = false)
    private Integer totalScore;
}
