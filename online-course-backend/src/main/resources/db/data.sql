-- ============================================================
-- 在线课程学习系统 - 初始化数据
-- 所有账号密码统一为 123456（BCrypt 密文已生成，可直接用）
-- 执行：mysql -uroot -p online_course < data.sql
-- ============================================================

USE online_course;

-- 先清空，方便反复执行
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE t_user;
TRUNCATE TABLE t_course;
TRUNCATE TABLE t_lesson;
TRUNCATE TABLE t_enroll;
TRUNCATE TABLE t_progress;
TRUNCATE TABLE t_homework;
TRUNCATE TABLE t_homework_submit;
TRUNCATE TABLE t_quiz;
TRUNCATE TABLE t_question;
TRUNCATE TABLE t_quiz_record;
SET FOREIGN_KEY_CHECKS = 1;

-- 用户：1 个教师 + 3 个学生
INSERT INTO t_user (id, username, password, real_name, role) VALUES
(1, 'teacher',  '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '张老师', 'TEACHER'),
(2, 'student1', '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '李小明', 'STUDENT'),
(3, 'student2', '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '王小红', 'STUDENT'),
(4, 'student3', '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '赵小刚', 'STUDENT');

-- 课程
INSERT INTO t_course (id, title, cover, description, teacher_id, status) VALUES
(1, 'Java 面向对象程序设计', NULL, '从类与对象讲到继承、多态、接口与集合框架，配套 2 个课时视频和 1 次作业、1 次小测。', 1, 1),
(2, 'MySQL 数据库基础', NULL, '建表、增删改查、索引与简单联表查询。', 1, 1);

-- 课时（视频需要教师自行上传后再改 video_url）
INSERT INTO t_lesson (id, course_id, title, video_url, duration, sort_order) VALUES
(1, 1, '第 1 讲：类与对象',   '/uploads/video/demo.mp4', 300, 1),
(2, 1, '第 2 讲：继承与多态', '/uploads/video/demo.mp4', 420, 2),
(3, 2, '第 1 讲：表的创建',   '/uploads/video/demo.mp4', 260, 1);

-- 学生 2、3 选了课程 1
INSERT INTO t_enroll (student_id, course_id) VALUES (2, 1), (3, 1);

-- 作业
INSERT INTO t_homework (id, course_id, title, content, deadline) VALUES
(1, 1, '第一次作业：设计一个学生类', '设计 Student 类，包含姓名、学号、成绩三个属性，并实现构造方法、getter/setter 和一个打印个人信息的方法。提交 Java 源码。', '2026-12-31 23:59:59');

-- 测试 + 题目（总分 20）
INSERT INTO t_quiz (id, course_id, title, duration, total_score) VALUES
(1, 1, '第一章小测', 15, 20);

INSERT INTO t_question (quiz_id, content, option_a, option_b, option_c, option_d, answer, score, sort_order) VALUES
(1, '下列哪个关键字用于继承一个类？', 'implements', 'extends', 'instanceof', 'super', 'B', 5, 1),
(1, 'Java 中一个类最多可以直接继承几个父类？', '1 个', '2 个', '不限', '0 个', 'A', 5, 2),
(1, '下列关于多态的说法正确的是？', '父类引用不能指向子类对象', '重载是多态的一种表现', '子类不能重写父类方法', '多态与继承无关', 'B', 10, 3);
