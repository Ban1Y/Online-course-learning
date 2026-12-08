package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 作业提交表：一个学生对一个作业只有一条记录，重复提交覆盖 */
@Data
@TableName("t_homework_submit")
public class HomeworkSubmit {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long homeworkId;

    private Long studentId;

    /** 文字答案 */
    private String content;

    /** 附件地址 */
    private String fileUrl;

    /** 0~100，null 表示未批改 */
    private BigDecimal score;

    /** 教师评语 */
    private String comment;

    /** 0 待批改 / 1 已批改 */
    private Integer status;

    private LocalDateTime submittedAt;

    private LocalDateTime gradedAt;

    // ---------- 展示字段 ----------

    @TableField(exist = false)
    private String studentName;

    @TableField(exist = false)
    private String homeworkTitle;
}
