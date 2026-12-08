-- ============================================================
-- 在线课程学习系统 - 建表脚本
-- 执行方式（命令行）：
--   mysql -uroot -p < schema.sql
-- 或在 Navicat / DataGrip 里整个文件运行
-- ============================================================

CREATE DATABASE IF NOT EXISTS online_course DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE online_course;

-- 1. 用户表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_user (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录名',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
  real_name   VARCHAR(50)  NOT NULL COMMENT '姓名',
  role        VARCHAR(20)  NOT NULL COMMENT 'STUDENT / TEACHER',
  avatar      VARCHAR(255) DEFAULT NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '用户表';

-- 2. 课程表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_course (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  title       VARCHAR(100) NOT NULL COMMENT '课程名称',
  cover       VARCHAR(255) DEFAULT NULL COMMENT '封面图 URL',
  description TEXT         COMMENT '课程简介',
  teacher_id  BIGINT       NOT NULL COMMENT '创建教师',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1已发布 0草稿/下架',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_teacher (teacher_id)
) COMMENT '课程表';

-- 3. 课时表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_lesson (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  course_id   BIGINT       NOT NULL,
  title       VARCHAR(100) NOT NULL COMMENT '课时标题',
  video_url   VARCHAR(255) NOT NULL COMMENT '视频相对路径',
  duration    INT          NOT NULL DEFAULT 0 COMMENT '时长(秒)',
  sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序，小的在前',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_course (course_id)
) COMMENT '课时表';

-- 4. 选课表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_enroll (
  id          BIGINT   PRIMARY KEY AUTO_INCREMENT,
  student_id  BIGINT   NOT NULL,
  course_id   BIGINT   NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_student_course (student_id, course_id)
) COMMENT '选课表';

-- 5. 学习进度表 ---------------------------------------------
CREATE TABLE IF NOT EXISTS t_progress (
  id          BIGINT   PRIMARY KEY AUTO_INCREMENT,
  student_id  BIGINT   NOT NULL,
  lesson_id   BIGINT   NOT NULL,
  position    INT      NOT NULL DEFAULT 0 COMMENT '已观看秒数',
  finished    TINYINT  NOT NULL DEFAULT 0 COMMENT '1已完成',
  updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_student_lesson (student_id, lesson_id)
) COMMENT '学习进度表';

-- 6. 作业表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_homework (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  course_id   BIGINT       NOT NULL,
  title       VARCHAR(100) NOT NULL,
  content     TEXT         COMMENT '作业要求',
  deadline    DATETIME     NOT NULL COMMENT '截止时间',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_course (course_id)
) COMMENT '作业表';

-- 7. 作业提交表 ---------------------------------------------
CREATE TABLE IF NOT EXISTS t_homework_submit (
  id           BIGINT       PRIMARY KEY AUTO_INCREMENT,
  homework_id  BIGINT       NOT NULL,
  student_id   BIGINT       NOT NULL,
  content      TEXT         COMMENT '文字答案',
  file_url     VARCHAR(255) DEFAULT NULL COMMENT '附件 URL',
  score        DECIMAL(5,1) DEFAULT NULL COMMENT '0~100，NULL 表示未批改',
  comment      VARCHAR(500) DEFAULT NULL COMMENT '教师评语',
  status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0待批改 1已批改',
  submitted_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  graded_at    DATETIME     DEFAULT NULL,
  UNIQUE KEY uk_hw_student (homework_id, student_id)
) COMMENT '作业提交表';

-- 8. 测试表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_quiz (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  course_id   BIGINT       NOT NULL,
  title       VARCHAR(100) NOT NULL,
  duration    INT          NOT NULL DEFAULT 30 COMMENT '限时(分钟)',
  total_score INT          NOT NULL DEFAULT 0 COMMENT '总分',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_course (course_id)
) COMMENT '在线测试表';

-- 9. 题目表 -------------------------------------------------
CREATE TABLE IF NOT EXISTS t_question (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  quiz_id     BIGINT       NOT NULL,
  content     VARCHAR(500) NOT NULL COMMENT '题干',
  option_a    VARCHAR(200) NOT NULL,
  option_b    VARCHAR(200) NOT NULL,
  option_c    VARCHAR(200) NOT NULL,
  option_d    VARCHAR(200) NOT NULL,
  answer      CHAR(1)      NOT NULL COMMENT 'A/B/C/D',
  score       INT          NOT NULL DEFAULT 5,
  sort_order  INT          NOT NULL DEFAULT 0,
  KEY idx_quiz (quiz_id)
) COMMENT '题目表（仅单选）';

-- 10. 测试成绩表 --------------------------------------------
CREATE TABLE IF NOT EXISTS t_quiz_record (
  id           BIGINT   PRIMARY KEY AUTO_INCREMENT,
  quiz_id      BIGINT   NOT NULL,
  student_id   BIGINT   NOT NULL,
  score        INT      NOT NULL DEFAULT 0 COMMENT '实得分',
  answers_json TEXT     COMMENT '[{"questionId":1,"answer":"A","correct":true}]',
  submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_quiz_student (quiz_id, student_id)
) COMMENT '测试成绩表';
