-- ============================================================
-- 在线课程学习系统 - 测试用建表脚本（H2，MySQL 兼容模式）
-- 与 db/schema.sql 结构一致，只是去掉了 MySQL 专有的 COMMENT/KEY 语法
-- ============================================================

CREATE TABLE IF NOT EXISTS t_user (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(50)  NOT NULL UNIQUE,
  password    VARCHAR(100) NOT NULL,
  real_name   VARCHAR(50)  NOT NULL,
  role        VARCHAR(20)  NOT NULL,
  avatar      VARCHAR(255) DEFAULT NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_course (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  title       VARCHAR(100) NOT NULL,
  cover       VARCHAR(255) DEFAULT NULL,
  description TEXT,
  teacher_id  BIGINT       NOT NULL,
  status      TINYINT      NOT NULL DEFAULT 1,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_lesson (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  course_id   BIGINT       NOT NULL,
  title       VARCHAR(100) NOT NULL,
  video_url   VARCHAR(255) NOT NULL,
  duration    INT          NOT NULL DEFAULT 0,
  sort_order  INT          NOT NULL DEFAULT 0,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_enroll (
  id          BIGINT   PRIMARY KEY AUTO_INCREMENT,
  student_id  BIGINT   NOT NULL,
  course_id   BIGINT   NOT NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_student_course UNIQUE (student_id, course_id)
);

CREATE TABLE IF NOT EXISTS t_progress (
  id          BIGINT   PRIMARY KEY AUTO_INCREMENT,
  student_id  BIGINT   NOT NULL,
  lesson_id   BIGINT   NOT NULL,
  position    INT      NOT NULL DEFAULT 0,
  finished    TINYINT  NOT NULL DEFAULT 0,
  updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_student_lesson UNIQUE (student_id, lesson_id)
);

CREATE TABLE IF NOT EXISTS t_homework (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  course_id   BIGINT       NOT NULL,
  title       VARCHAR(100) NOT NULL,
  content     TEXT,
  deadline    DATETIME     NOT NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_homework_submit (
  id           BIGINT       PRIMARY KEY AUTO_INCREMENT,
  homework_id  BIGINT       NOT NULL,
  student_id   BIGINT       NOT NULL,
  content      TEXT,
  file_url     VARCHAR(255) DEFAULT NULL,
  score        DECIMAL(5,1) DEFAULT NULL,
  comment      VARCHAR(500) DEFAULT NULL,
  status       TINYINT      NOT NULL DEFAULT 0,
  submitted_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  graded_at    DATETIME     DEFAULT NULL,
  CONSTRAINT uk_hw_student UNIQUE (homework_id, student_id)
);

CREATE TABLE IF NOT EXISTS t_quiz (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  course_id   BIGINT       NOT NULL,
  title       VARCHAR(100) NOT NULL,
  duration    INT          NOT NULL DEFAULT 30,
  total_score INT          NOT NULL DEFAULT 0,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS t_question (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
  quiz_id     BIGINT       NOT NULL,
  content     VARCHAR(500) NOT NULL,
  option_a    VARCHAR(200) NOT NULL,
  option_b    VARCHAR(200) NOT NULL,
  option_c    VARCHAR(200) NOT NULL,
  option_d    VARCHAR(200) NOT NULL,
  answer      CHAR(1)      NOT NULL,
  score       INT          NOT NULL DEFAULT 5,
  sort_order  INT          NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_quiz_record (
  id           BIGINT   PRIMARY KEY AUTO_INCREMENT,
  quiz_id      BIGINT   NOT NULL,
  student_id   BIGINT   NOT NULL,
  score        INT      NOT NULL DEFAULT 0,
  answers_json TEXT,
  submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_quiz_student UNIQUE (quiz_id, student_id)
);
