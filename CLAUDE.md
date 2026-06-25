# CLAUDE.md — 竞赛管理系统 项目规范

> **本文件是 AI 开发的最高优先级准则。所有代码修改必须严格遵守以下规范，禁止擅自重构项目结构或变更已有架构。**

---

## 1. 项目技术栈

### 后端
| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.2.5 | Web 框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.x | 数据库 |
| JJWT | 0.12.5 | JWT 认证 |
| Lombok | - | 简化代码 |
| Spring Validation | - | 参数校验 |

### 前端
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.x | 前端框架 |
| Vite | 8.x | 构建工具 |
| Element Plus | 2.14.x | UI 组件库 |
| Vue Router | 4.6.x | 路由管理 |
| Pinia | 3.x | 状态管理 |
| Axios | 1.x | HTTP 请求 |

---

## 2. 目录结构

### 后端 (`backend/`)

```
src/main/java/com/competition/
├── CompetitionApplication.java              # 启动类（不可修改）
├── common/                                  # 公共模块（不可修改）
│   ├── config/                              # WebMvcConfig, MybatisPlusConfig
│   ├── enums/                               # ResultCode, UserRole
│   ├── exception/                           # BusinessException, GlobalExceptionHandler
│   ├── interceptor/                         # AuthInterceptor
│   ├── annotation/                          # RequireLogin, RequireRole
│   ├── result/                              # R.java 统一响应
│   ├── utils/                               # JwtUtils
│   └── base/                                # BaseEntity (id, deleted, createTime, updateTime)
│
└── module/                                  # 业务模块
    ├── user/            (已完成)            # 用户模块
    ├── competition/     (已完成)            # 竞赛模块
    ├── registration/    (已完成)            # 报名模块
    ├── notification/    (已完成)            # 通知公告模块
    ├── score/           (已完成)            # 成绩模块（含获奖管理）
    └── statistics/      (已完成)            # 数据统计模块（无独立表，聚合查询）
```

每个业务模块内部结构：`controller/`, `service/`, `service/impl/`, `mapper/`, `entity/`, `dto/`

> **无表模块模式：** `statistics` 模块没有独立数据库表，仅包含 `dto/` + `service/` + `controller/`，通过注入其他模块的 Mapper 进行聚合查询。

### 前端 (`frontend/`)

```
src/
├── api/                     # API 接口（按模块分文件）
│   ├── request.js           # Axios 实例（不可修改）
│   ├── user.js              # 用户接口
│   ├── competition.js       # 竞赛接口
│   ├── registration.js      # 报名接口
│   ├── notification.js      # 通知接口
│   ├── score.js             # 成绩接口（含获奖发布）
│   └── statistics.js        # 数据统计接口
├── constants/               # 共享常量
│   ├── notification.js      # 通知相关常量
│   └── score.js             # 成绩相关常量（获奖等级选项）
├── layouts/MainLayout.vue   # 主布局（不可修改）
├── router/index.js          # 路由配置（不可修改基础结构）
├── stores/user.js           # Pinia 用户状态
├── utils/auth.js            # token 存取工具
└── views/
    ├── login/LoginView.vue
    └── manager/             # 竞赛负责人页面
        ├── CompetitionList.vue, CompetitionForm.vue
        ├── RegistrationList.vue
        ├── NotificationList.vue                 # 公告查看（只读）
        ├── ScoreList.vue                        # 成绩查看（只读）
        ├── AwardList.vue                        # 获奖管理
        └── Statistics.vue                       # 数据统计仪表盘
```

### 数据库

- 初始化脚本：`backend/src/main/resources/db/init.sql`
- 包含 5 张表：`sys_user`, `competition`, `registration`, `score`, `notification`

---

## 3. 前端开发规范

### 3.1 Vue 文件规范

- **必须使用** `<script setup>` 语法，禁止 Options API
- 组件顺序：`<script setup>` → `<template>` → `<style>`
- 使用 Composition API（`ref`, `reactive`, `computed`, `onMounted` 等）

### 3.2 API 接口规范

- 接口函数放在 `src/api/` 下，按模块分文件
- 使用 `src/api/request.js` 中的 axios 实例（`baseURL: '/api'`）
- 函数命名：动词 + 名词（`createCompetition`, `pageCompetition`, `getCompetition`）

### 3.3 路由规范

- 路由定义在 `src/router/index.js`，按角色前缀区分：`/student/...`, `/teacher/...`, `/admin/...`, `/manager/...`
- 所有页面组件使用懒加载：`() => import('@/views/xxx/XxxView.vue')`

### 3.4 UI 组件规范

- **必须使用 Element Plus**，禁止引入其他 UI 库
- 表格 `<el-table>`、表单 `<el-form>`、弹窗 `<el-dialog>`
- 消息提示 `ElMessage`，确认弹窗 `ElMessageBox.confirm()`

### 3.5 共享常量

- 跨组件共享的选项（如下拉框数据）放在 `src/constants/` 目录
- 各组件通过 `import { xxx } from '@/constants/xxx'` 引用

---

## 4. 后端开发规范

### 4.1 分层架构

每个业务模块严格遵循 5 层结构（无表模块可省略 Entity/Mapper）：

| 层 | 职责 | 依赖 |
|----|------|------|
| Controller | 接收请求、参数校验、调用 Service | Service |
| Service (接口) | 定义业务方法 | - |
| ServiceImpl | 实现业务逻辑 | Mapper |
| Mapper | 数据库操作（继承 BaseMapper） | - |
| Entity/DTO | 数据模型 | - |

### 4.2 Entity 规范

- **必须继承** `BaseEntity`（提供 id, deleted, createTime, updateTime）
- 使用 `@Data` + `@EqualsAndHashCode(callSuper = true)` + `@TableName`

### 4.3 DTO 规范

- 请求 DTO：`XxxReq.java`，使用 Jakarta Validation 注解（`@NotBlank`, `@NotNull`, `@Size` 等）
- 枚举值字段使用 `@Pattern` 校验：`@Pattern(regexp = "^(VALUE1|VALUE2)$")`
- 响应 DTO：`XxxVO.java`
- 放在对应模块的 `dto/` 包下

### 4.4 Service 规范

- 接口继承 `IService<Entity>`
- 实现类继承 `ServiceImpl<Mapper, Entity>` 并实现接口
- 使用 `@Service` + `@RequiredArgsConstructor`
- 类级别 `@Transactional(readOnly = true)`，写方法加 `@Transactional(rollbackFor = Exception.class)`
- 提取 `getByIdOrThrow(id)` 和 `toVO(entity)` 私有辅助方法避免重复代码
- 查询使用 `lambdaQuery()` 链式调用，条件查询用 `.like(condition, ...)` / `.eq(condition, ...)` 模式
- 批量导入使用内部静态类（如 `ScoreImportReq.ScoreImportItem`）定义导入项结构
- 涉及资源操作（如发布成绩）需验证操作者权限：检查资源的 managerId 是否等于当前用户
- 分页查询关联数据时，使用批量查询（`selectBatchIds`）+ Map 缓存优化 N+1 问题

### 4.5 Mapper 规范

- 继承 `BaseMapper<Entity>`，使用 `@Mapper` 注解

### 4.6 Controller 规范

- 使用 `@RestController` + `@RequestMapping("/api/模块名")` + `@RequiredArgsConstructor`
- 写操作加 `@RequireRole("角色名")`，读操作加 `@RequireLogin`
- 获取当前用户：`request.getAttribute("userId")`
- 返回 `R<T>` 类型：`R.ok(data)` / `R.ok()` / `R.fail("message")`
- **禁止**在 Controller 中 try-catch，全局异常处理器统一捕获

---

## 5. 数据库规范

### 5.1 配置

- 数据库名：`competition_db`，字符集：`utf8mb4`
- 连接地址：`jdbc:mysql://localhost:3306/competition_db`

### 5.2 表设计规范

- 表名/字段名：下划线命名（`sys_user`, `create_time`）
- 所有表必须包含：`id`(BIGINT 自增主键), `deleted`(TINYINT 逻辑删除), `create_time`, `update_time`
- MyBatis-Plus 自动映射下划线 → 驼峰
- 逻辑删除：`deleted` 字段 0=正常，1=删除，查询自动过滤
- 自动填充：`createTime` 插入时，`updateTime` 插入和更新时，**不要手动设置**

### 5.3 现有表结构

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| `sys_user` | 用户表 | username, password, real_name, role, student_no, dept |
| `competition` | 竞赛表 | title, category, level, status, manager_id |
| `registration` | 报名表 | competition_id, user_id, status |
| `score` | 成绩表 | competition_id, user_id, score_value, ranking, award |
| `notification` | 通知表 | title, content, type, target_role, target_user_id, is_read |

### 5.4 E-R 关系

```
sys_user 1──N competition      (负责人管理多个竞赛)
sys_user 1──N registration     (学生报名多条记录)
sys_user 1──N score            (学生有多条成绩)
sys_user 1──N notification     (用户收到多条通知)
competition 1──N registration  (竞赛有多条报名)
competition 1──N score         (竞赛有多条成绩)
```

---

## 6. API 规范

- 统一前缀 `/api/`，资源命名名词复数，RESTful 风格
- POST/PUT 用 `@RequestBody` + `@Valid`，GET 用 `@RequestParam` / `@PathVariable`
- 分页参数：`page`（默认1）、`size`（默认10），响应使用 `IPage<T>` 格式
- 响应格式：`{ "code": 200, "message": "操作成功", "data": { ... } }`
- 批量导入接口：`POST /api/模块名/import`，请求体包含主键 ID 和数据列表

---

## 7. 权限体系

### 7.1 角色

| 角色 | 枚举值 | 说明 |
|------|--------|------|
| 学生 | `STUDENT` | 报名竞赛、查看成绩 |
| 教师 | `TEACHER` | 录入/修改/删除成绩、批量导入成绩、审核报名 |
| 管理员 | `ADMIN` | 系统管理、用户管理、发布公告（增删改） |
| 竞赛负责人 | `COMPETITION_MANAGER` | 创建管理竞赛、查看公告（只读）、查看成绩（只读）、发布成绩通知、管理获奖名单 |

> **成绩管理权限说明：** 成绩的录入、修改、删除、批量导入由**教师**负责；竞赛负责人仅可查看成绩和发布成绩/获奖通知。
>
> **公告管理权限说明：** 公告的创建、修改、删除由**管理员**负责；竞赛负责人仅可查看公告。

### 7.2 认证与权限

- JWT Token 认证，有效期 24 小时，通过 `Authorization: Bearer <token>` 传递
- Token 包含：`userId`, `username`, `role`
- `@RequireLogin` — 要求登录（任意角色）
- `@RequireRole("角色名")` — 要求特定角色
- 不加注解的接口 — 公开访问

### 7.3 前端权限

- 路由守卫：未登录自动跳转 `/login`
- 登录后按角色跳转：`ADMIN` → `/admin`，`COMPETITION_MANAGER` → `/manager`，`TEACHER` → `/teacher`，`STUDENT` → `/student`

---

## 8. UI 风格规范

- 主布局：`MainLayout.vue`，左侧可折叠侧边栏（背景 `#304156`，文字 `#bfcbd9`，选中 `#409EFF`）
- 页面文件放在 `src/views/角色/` 目录，命名 `XxxList.vue` / `XxxForm.vue`
- 列表页：`<el-table>` + 分页；表单页：`<el-form>` + `<el-card>`
- 侧边栏菜单项使用 Element Plus 图标（`@element-plus/icons-vue`）

---

## 9. 命名规范

| 类型 | 后端 | 前端 | 数据库 |
|------|------|------|--------|
| 文件/类 | 大驼峰 `CompetitionService` | 大驼峰 `CompetitionList.vue` | 下划线 `competition` |
| 方法/函数 | 小驼峰 `createCompetition()` | 小驼峰 `fetchData` | - |
| 变量 | 小驼峰 `competitionId` | 小驼峰 `tableData` | 下划线 `competition_id` |
| 包名 | 全小写 `com.competition.module.competition` | - | - |
| 常量 | 全大写 `MAX_PAGE_SIZE` | - | - |

DTO 命名：请求 `XxxReq.java`，响应 `XxxVO.java`，查询 `XxxQueryReq.java`

---

## 10. AI 修改代码注意事项

### 10.1 严格禁止事项

- ❌ 修改 `common/` 目录下的任何文件
- ❌ 修改 `request.js`, `auth.js`, `MainLayout.vue`, `router/index.js` 基础架构文件
- ❌ 引入新框架、UI 库或第三方依赖（需明确说明理由）
- ❌ 擅自重构项目结构或变更已有代码风格
- ❌ 修改 `application.yml` 中的数据库连接、JWT 密钥等配置
- ❌ 删除或修改已有的 `init.sql` 表结构（只能新增）

### 10.2 开发新模块

1. 后端：在 `module/` 下创建完整 5 层结构（无表模块可省略 Entity/Mapper）
2. 前端：在 `views/角色/` 下创建页面，在 `router/index.js` 添加路由，在 `api/` 添加接口
3. 数据库：在 `init.sql` 追加建表语句，字段风格与现有表一致
4. 跨组件共享数据：提取到 `src/constants/` 目录

### 10.3 修改现有文件

- **先读取文件**，理解现有代码后再修改
- **保持风格一致**：注释密度、命名方式、缩进格式必须与现有代码相同
- **最小化修改**：只修改需要变动的部分，不做无关调整
- **保留现有注释**：不要删除文件中原有的注释

### 10.4 Javadoc 注释风格

- 类级别注释：多行格式 `/** \n * ...\n */`
- 字段/方法级别注释：单行格式 `/** ... */`

---

## 附录：状态码对照

| 状态码 | 含义 | 使用场景 |
|--------|------|----------|
| 200 | 操作成功 | 所有成功响应 |
| 400 | 参数错误 | 参数校验失败 |
| 401 | 未登录/token过期 | 未携带token或token过期 |
| 403 | 无权限访问 | 角色权限不足 |
| 404 | 资源不存在 | 查询不到数据 |
| 500 | 操作失败 | 业务异常 |

---

## 附录：状态枚举

**竞赛状态：** `0 草稿 → 1 发布中 → 2 报名中 → 3 进行中 → 4 已结束`

**报名状态：** `0 待审核 → 1 已通过 / 2 已拒绝 / 3 已取消`

**通知类型：** `SYSTEM`（系统公告）、`COMPETITION`（竞赛公告）、`REGISTRATION`（报名相关）

**通知目标角色：** `STUDENT`（学生）、`TEACHER`（教师）、`ALL`（全员）
