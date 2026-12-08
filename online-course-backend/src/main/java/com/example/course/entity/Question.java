package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/** 题目表：只用单选题，固定四个选项 */
@Data
@TableName("t_question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long quizId;

    private String content;

    private String optionA;

    private String optionB;

    private String optionC;

    private String optionD;

    /** 正确答案 A/B/C/D —— 学生取卷时绝对不能返回 */
    @JsonIgnore
    private String answer;

    private Integer score;

    private Integer sortOrder;
}
