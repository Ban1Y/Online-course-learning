package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 课时表：一个课程下多个课时，每个课时对应一个视频 */
@Data
@TableName("t_lesson")
public class Lesson {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String title;

    /** 视频地址，如 /uploads/video/xxx.mp4 */
    private String videoUrl;

    /** 时长（秒） */
    private Integer duration;

    /** 排序，小的在前 */
    private Integer sortOrder;

    private LocalDateTime createdAt;
}
