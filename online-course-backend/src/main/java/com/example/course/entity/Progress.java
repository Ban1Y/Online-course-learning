package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 学习进度表：一个学生对一个课时只有一条记录 */
@Data
@TableName("t_progress")
public class Progress {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long lessonId;

    /** 已观看秒数 */
    private Integer position;

    /** 1 已完成 / 0 未完成 */
    private Integer finished;

    private LocalDateTime updatedAt;
}
