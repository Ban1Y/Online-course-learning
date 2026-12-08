package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 在线测试表：一份试卷 */
@Data
@TableName("t_quiz")
public class Quiz {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String title;

    /** 限时（分钟） */
    private Integer duration;

    /** 总分，由题目分值累加得到 */
    private Integer totalScore;

    private LocalDateTime createdAt;

    // ---------- 展示字段 ----------

    /** 题目数量 */
    @TableField(exist = false)
    private Integer questionCount;

    /** 当前学生已得分，null 表示未参加 */
    @TableField(exist = false)
    private Integer myScore;
}
