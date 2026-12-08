package com.example.course.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/** 用户表：学生和教师共用，靠 role 区分 */
@Data
@TableName("t_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** BCrypt 密文，禁止返回给前端 */
    @JsonIgnore
    private String password;

    private String realName;

    /** STUDENT / TEACHER */
    private String role;

    private String avatar;

    private LocalDateTime createdAt;
}
