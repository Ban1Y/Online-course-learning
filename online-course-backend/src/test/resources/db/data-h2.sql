-- ============================================================
-- 在线课程学习系统 - 测试初始化数据（H2）
-- 与 db/data.sql 等价：1 教师 + 3 学生、2 门课、1 次作业、1 份测试
-- ============================================================

INSERT INTO t_user (id, username, password, real_name, role) VALUES
(1, 'teacher',  '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '张老师', 'TEACHER'),
(2, 'student1', '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '李小明', 'STUDENT'),
(3, 'student2', '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '王小红', 'STUDENT'),
(4, 'student3', '$2a$10$cIIpNdrk6Dx0xTle/Mxy6.0PQG8mWSeGS0N98kqJp6TBdNAUJsBfC', '赵小刚', 'STUDENT');

INSERT INTO t_course (id, title, cover, description, teacher_id, status) VALUES
(1, 'Java 面向对象程序设计', NULL, '从类与对象讲到继承、多态、接口与集合框架。', 1, 1),
(2, 'MySQL 数据库基础', NULL, '建表、增删改查、索引与简单联表查询。', 1, 1);

INSERT INTO t_lesson (id, course_id, title, video_url, duration, sort_order) VALUES
(1, 1, '第 1 讲：类与对象',   '/uploads/video/demo.mp4', 300, 1),
(2, 1, '第 2 讲：继承与多态', '/uploads/video/demo.mp4', 420, 2),
(3, 2, '第 1 讲：表的创建',   '/uploads/video/demo.mp4', 260, 1);

INSERT INTO t_enroll (student_id, course_id) VALUES (2, 1), (3, 1);

INSERT INTO t_homework (id, course_id, title, content, deadline) VALUES
(1, 1, '第一次作业：设计一个学生类', '设计 Student 类并实现打印方法。', '2026-12-31 23:59:59');

INSERT INTO t_quiz (id, course_id, title, duration, total_score) VALUES
(1, 1, '第一章小测', 15, 20);

INSERT INTO t_question (quiz_id, content, option_a, option_b, option_c, option_d, answer, score, sort_order) VALUES
(1, '下列哪个关键字用于继承一个类？', 'implements', 'extends', 'instanceof', 'super', 'B', 5, 1),
(1, 'Java 中一个类最多可以直接继承几个父类？', '1 个', '2 个', '不限', '0 个', 'A', 5, 2),
(1, '下列关于多态的说法正确的是？', '父类引用不能指向子类对象', '重载是多态的一种表现', '子类不能重写父类方法', '多态与继承无关', 'B', 10, 3);
