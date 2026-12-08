# 在线课程学习系统 · 项目说明

面向对象分析与设计综合项目。3 人小组：后端 A（平台基础与课程内容）、后端 B（作业与考核）、前端 C。

需求与分工详见 [在线课程学习系统需求与分工.md](./在线课程学习系统需求与分工.md)；
课程设计文档见 [docs/](./docs)，从 [综合项目报告](./docs/在线课程学习系统_综合项目报告.docx) 开始看。

---

## 一、本次交付包含什么

本文件夹是“后端 B 整合版”，在成员 A 已完成的后端基线上补齐作业与在线测试两条业务链，并附带完整的设计文档。

| 内容 | 位置 |
| --- | --- |
| 后端源码（A 基线 + B 实现） | `online-course-backend/` |
| 前端源码（C 已完成 6 页，4 页占位） | `online-course-frontend/` |
| 综合项目报告（Word / PDF，57 页） | `docs/在线课程学习系统_综合项目报告.docx` |
| 测试报告 | `docs/在线课程学习系统_测试报告.docx` |
| 智能体使用记录 | `docs/智能体使用记录.md` |
| UML 源文件（.puml）与渲染图（.png） | `docs/uml/` |
| 需求、库表、接口、分工 | `在线课程学习系统需求与分工.md` |

---

## 二、目录结构

```
在线课程学习系统_后端B整合/
├── README.md                          # 本文件：怎么跑、交付了什么
├── 在线课程学习系统需求与分工.md        # 需求、库表、接口、分工
├── .gitignore
├── docs/                              # 设计文档
│   ├── 在线课程学习系统_综合项目报告.docx / .pdf
│   ├── 在线课程学习系统_测试报告.docx
│   ├── 智能体使用记录.md
│   ├── headings.json                  # 报告目录页码映射（生成脚本用）
│   └── uml/                           # 19 张 UML：.puml 源文件 + .png
├── online-course-backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/course/
│       │   ├── OnlineCourseApplication.java
│       │   ├── common/                Result / PageResult / BizException / 全局异常 / UserContext / @RequireRole
│       │   ├── config/                WebMvcConfig / MyBatis-Plus / 密码器 / Swagger
│       │   ├── security/              JwtUtil + LoginInterceptor
│       │   ├── entity/                10 张表实体
│       │   ├── mapper/                10 个 BaseMapper
│       │   ├── dto/                   请求与返回对象
│       │   ├── service/               接口 + impl
│       │   ├── controller/            8 个 Controller
│       │   └── pattern/               ★ 后端 B 的设计模式实现
│       │       ├── grading/           策略：判分策略 + 工厂
│       │       ├── validation/        责任链：交卷校验 + 上下文
│       │       ├── flow/              模板方法：提交骨架 + 两个子类
│       │       ├── paper/             建造者：试卷组装
│       │       └── session/           单例：开考时间登记
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/schema.sql + db/data.sql
│       └── test/                      H2 集成测试（12 个用例）
└── online-course-frontend/
```

---

## 三、启动步骤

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

> 若本机是 JDK 21+ 且用命令行编译，需要覆盖 Lombok 版本，否则注解处理器不生效、报大量“找不到符号”：
> `mvn -Dlombok.version=1.18.42 -Dmaven.compiler.proc=full spring-boot:run`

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

## 四、运行测试

测试使用内存 H2 数据库，不依赖本机 MySQL，换台机器可直接复跑：

```bash
cd online-course-backend
mvn -Dlombok.version=1.18.42 -Dmaven.compiler.proc=full test
```

预期结果：`Tests run: 12, Failures: 0, Errors: 0, Skipped: 0`。

覆盖作业与测试两条链路的 12 个用例（主流程、覆盖提交、截止拦截、越权、判分、重复交卷、限时、非法题目、责任链顺序、组卷总分、改题限制），
明细见 [测试报告](./docs/在线课程学习系统_测试报告.docx)。

---

## 五、完成情况

### 后端

| 模块 | 状态 | 负责人 |
| --- | --- | --- |
| 统一响应 / 全局异常 / JWT 拦截器 / 角色校验 | ✅ 已完成 | A |
| 10 张表实体 + Mapper + 建表与初始化 SQL | ✅ 已完成 | A |
| 认证（登录 / 当前用户 / 退出） | ✅ 已完成 | A |
| 课程 CRUD + 分页搜索 + 上下架 + 我的课程 | ✅ 已完成 | A |
| 课时 CRUD + 视频上传 + 静态资源访问 | ✅ 已完成 | A |
| 选课 / 退课 / 学习进度上报与回显 | ✅ 已完成 | A |
| 作业发布 / 编辑 / 删除 / 详情 / 提交 / 提交列表 / 批改 | ✅ 已完成（8 接口，5 用例） | B |
| 在线测试组卷 / 取卷 / 交卷判分 / 成绩 / 统计 | ✅ 已完成（8 接口，7 用例） | B |
| 课程删除时的作业与测试级联 | ✅ 已完成（补齐 A 留下的 TODO） | B |

后端 30 个接口全部可用，不再有返回 `code:501` 的占位方法。

### 设计模式（后端 B 新增）

| 模式 | 分类 | 落点 | 解决的问题 |
| --- | --- | --- | --- |
| 策略 Strategy | 行为型 | `pattern/grading/` | 判分规则可替换，避免 `if (type == ...)` 膨胀 |
| 责任链 Chain of Responsibility | 行为型 | `pattern/validation/` | 交卷校验按序短路，新增规则不改调用方 |
| 模板方法 Template Method | 行为型 | `pattern/flow/` | 作业与测试共用“校验→执行→收尾”骨架 |
| 建造者 Builder | 创建型 | `pattern/paper/` | 试卷由多个可选部分组装，避免超长构造参数 |
| 单例 Singleton | 创建型 | `pattern/session/` | 进程内共享开考时间，支撑服务端限时 |

成员 A 已用到的模式（单例 Bean、策略、代理、工厂、外观、框架级责任链）在报告第五章 5.1 做了盘点，
并区分了“框架自带 / 业务自研 / 伪模式”；完整分析见报告第五章。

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

> 后端 B 的接口已全部就绪，4 个占位页按 `design/` 里的接口约定补齐即可直接联调，不需要改后端。

---

## 六、接口约定（前端必看）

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

> `501` 是基线阶段“接口待实现”的占位码，后端 B 完成后已不再返回，仅在历史代码注释中出现。

`request.js` 已统一处理：成功直接返回 `data`，失败自动 `ElMessage.error` 并 reject。
所以页面里只需要 `const list = await pageCourses({...})`，不用判断 code。

---

## 七、常见问题

**Q：登录提示“网络异常，请确认后端已启动（8080）”？**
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

**Q：命令行编译报“找不到符号 getXxx()”？**
JDK 21+ 与旧版 Lombok 不兼容。加 `-Dlombok.version=1.18.42 -Dmaven.compiler.proc=full`，
或直接用 IDEA 自带的构建（IDEA 会按 pom 里声明的版本处理注解处理）。

**Q：跑 `mvn test` 报 Mockito 无法初始化？**
本项目测试不使用 Mockito（用 H2 + 真实 Mapper），`pom.xml` 中已把它从 `spring-boot-starter-test` 排除，
避免 JDK 25 下 Byte Buddy 自附加失败。若自行加了 Mockito 依赖，会出现该报错。
