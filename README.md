# 在线课程学习系统 · 项目说明

面向对象程序设计期末小组作业。3 人小组：后端 A、后端 B、前端 C。

需求与分工详见 [在线课程学习系统需求与分工.md](./在线课程学习系统需求与分工.md)。

---

## 一、目录结构

```
面向对象_作业/
├── 在线课程学习系统需求与分工.md   # 需求、库表、接口、分工文档
├── README.md                      # 本文件：怎么跑起来
├── .gitignore
├── online-course-backend/         # 后端 Spring Boot
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/course/
│       │   ├── OnlineCourseApplication.java   启动类
│       │   ├── common/       Result / PageResult / BizException / 全局异常 / UserContext / @RequireRole
│       │   ├── config/       WebMvcConfig（拦截器+静态资源+跨域）/ MyBatis-Plus / 密码器 / Swagger
│       │   ├── security/     JwtUtil + LoginInterceptor
│       │   ├── entity/       10 张表实体
│       │   ├── mapper/       10 个 BaseMapper
│       │   ├── dto/          请求与返回对象
│       │   ├── service/      接口 + impl
│       │   └── controller/   7 个 Controller
│       └── resources/
│           ├── application.yml
│           └── db/schema.sql + db/data.sql
└── online-course-frontend/        # 前端 Vue3 + Vite
    ├── package.json / vite.config.js / index.html
    └── src/
        ├── main.js / App.vue
        ├── api/         request.js（axios 封装）+ 各模块接口
        ├── router/      路由表 + 登录/角色守卫
        ├── store/       pinia 用户状态
        ├── layouts/     BasicLayout.vue
        ├── views/       10 个页面
        └── styles/
```

---

## 二、启动步骤

### 1. 数据库

MySQL 8 本地启动后，在 `online-course-backend/src/main/resources/db` 目录执行：

```bash
mysql -uroot -p --default-character-set=utf8mb4 < schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < data.sql
```

> Windows 下务必带 `--default-character-set=utf8mb4`，否则中文会报 `Incorrect string value`。

然后把 `online-course-backend/src/main/resources/application.yml` 里的账号密码改成本机的：

```yaml
spring:
  datasource:
    username: root
    password: "你的密码"
```

### 2. 后端

```bash
cd online-course-backend
mvn spring-boot:run
```

启动后：

- 健康检查：<http://localhost:8080/api/ping>
- 接口文档：<http://localhost:8080/swagger-ui.html>（点右上角 Authorize 填 token 即可测需登录接口）

### 3. 前端

```bash
cd online-course-frontend
npm install
npm run dev
```

打开 <http://localhost:5173>。Vite 已配置 `/api` 与 `/uploads` 代理到 8080，无需处理跨域。

### 4. 默认账号（密码均为 `123456`）

| 用户名 | 姓名 | 角色 |
| --- | --- | --- |
| teacher | 张老师 | 教师 |
| student1 | 李小明 | 学生 |
| student2 | 王小红 | 学生 |
| student3 | 赵小刚 | 学生 |

---

## 三、当前完成度

### 后端

| 模块 | 状态 | 负责人 |
| --- | --- | --- |
| 统一响应 / 全局异常 / JWT 拦截器 / 角色校验 | ✅ 已完成 | A |
| 10 张表实体 + Mapper + 建表与初始化 SQL | ✅ 已完成 | A |
| 认证（登录 / 当前用户 / 退出） | ✅ 已完成 | A |
| 课程 CRUD + 分页搜索 + 上下架 + 我的课程 | ✅ 已完成 | A |
| 课时 CRUD + 视频上传 + 静态资源访问 | ✅ 已完成 | A |
| 选课 / 退课 / 学习进度上报与回显 | ✅ 已完成 | A |
| 作业发布 / 提交 / 批改 | ⬜ 骨架已就位，方法内是 `TODO`，调用返回 `code:501` | B |
| 在线测试组卷 / 判分 / 成绩 | ⬜ 骨架已就位，方法内是 `TODO`，调用返回 `code:501` | B |

> 后端 B 的工作方式：打开 `service/impl/HomeworkServiceImpl.java` 与 `QuizServiceImpl.java`，
> 每个方法上都有 `TODO` 注释写清了要做什么，把 `throw todo(...)` 换成真正的逻辑即可。
> Controller、DTO、前端调用代码都已经写好，不需要改。

### 前端

| 页面 | 状态 |
| --- | --- |
| 登录页（含演示账号一键填充） | ✅ 已完成 |
| 布局 + 顶部导航 + 用户信息 + 路由守卫 | ✅ 已完成 |
| 课程广场（搜索 / 分页 / 卡片 / 新建课程） | ✅ 已完成 |
| 我的学习（学生看进度，教师看自己课程） | ✅ 已完成 |
| 课程详情（课时 / 作业 / 测试 三个 Tab） | ✅ 已完成 |
| 视频播放（播放器 + 课时侧栏 + 15 秒进度上报 + 断点续播） | ✅ 已完成 |
| 课程管理（改课程信息 + 上传视频新增课时 + 删除课时） | ✅ 已完成 |
| 作业详情 / 作业批改 / 答题 / 成绩 | ⬜ 占位页，页面上写了实现要点 | C |

---

## 四、接口约定（前端必看）

所有接口统一返回：

```json
{ "code": 0, "msg": "success", "data": {} }
```

| code | 含义 | 前端处理 |
| --- | --- | --- |
| 0 | 成功 | 直接用 `data` |
| 401 | 未登录 / token 失效 | 拦截器已自动清 token 并跳登录页 |
| 403 | 无权限（学生调教师接口等） | 弹提示 |
| 400 | 参数或业务校验失败 | 弹提示 |
| 404 | 资源不存在 | 弹提示 |
| 500 | 服务器异常 | 弹提示 |
| 501 | 接口待实现（后端 B 未完成） | 弹提示 |

`request.js` 已统一处理：成功直接返回 `data`，失败自动 `ElMessage.error` 并 reject。
所以页面里只需要 `const list = await pageCourses({...})`，不用判断 code。

---

## 五、常见问题

**Q：登录提示"网络异常，请确认后端已启动（8080）"？**
后端没起来，或 8080 被占用。先访问 `/api/ping` 确认。

**Q：上传视频后播放 404？**
视频存在 `online-course-backend/uploads/video/yyyyMM/` 下，通过 `/uploads/**` 映射访问。
确认 `application.yml` 里 `app.upload.dir` 没被改过，且启动日志打印了正确的目录。
开发阶段用 Vite 代理时 `/uploads` 也会转发，直接访问 8080 也通。

**Q：中文入库报 `Incorrect string value`？**
导入 SQL 时漏了 `--default-character-set=utf8mb4`。

**Q：改了表结构怎么办？**
改 `db/schema.sql` 后重新执行（脚本用 `CREATE TABLE IF NOT EXISTS`，不会删数据），
并同步更新需求文档第 5 节的表结构，保持文档与代码一致。

**Q：后端 B 的同学拉代码后 8080 起不来？**
检查 JDK 是否为 17 及以上（`java -version`），项目要求 Java 17。
