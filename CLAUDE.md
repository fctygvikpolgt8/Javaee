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

## 2. 目录结构说明

### 后端目录结构 (`backend/`)

```
src/main/java/com/competition/
├── CompetitionApplication.java              # 启动类（不可修改）
│
├── common/                                  # 公共模块（架构层，不可随意修改）
│   ├── config/
│   │   ├── WebMvcConfig.java                # 跨域 & 拦截器注册
│   │   └── MybatisPlusConfig.java           # 分页插件 & 自动填充
│   ├── enums/
│   │   ├── ResultCode.java                  # 统一状态码枚举
│   │   └── UserRole.java                    # 用户角色枚举
│   ├── exception/
│   │   ├── BusinessException.java           # 业务异常（主动抛出）
│   │   └── GlobalExceptionHandler.java      # 全局异常捕获
│   ├── interceptor/
│   │   └── AuthInterceptor.java             # JWT 认证拦截器
│   ├── annotation/
│   │   ├── RequireLogin.java                # 登录校验注解
│   │   └── RequireRole.java                 # 角色校验注解
│   ├── result/
│   │   └── R.java                           # 统一响应包装类
│   ├── utils/
│   │   └── JwtUtils.java                    # JWT 工具类
│   └── base/
│       └── BaseEntity.java                  # 实体基类 (id, deleted, createTime, updateTime)
│
├── module/                                  # 业务模块（开发区域）
│   ├── user/                                # 用户模块（已完成）
│   │   ├── controller/UserController.java
│   │   ├── service/UserService.java
│   │   ├── service/impl/UserServiceImpl.java
│   │   ├── mapper/UserMapper.java
│   │   ├── entity/User.java
│   │   └── dto/LoginReq.java, LoginVO.java, RegisterReq.java
│   │
│   ├── competition/                         # 竞赛模块（已完成）
│   │   ├── controller/CompetitionController.java
│   │   ├── service/CompetitionService.java
│   │   ├── service/impl/CompetitionServiceImpl.java
│   │   ├── mapper/CompetitionMapper.java
│   │   ├── entity/Competition.java
│   │   └── dto/CompetitionCreateReq.java, CompetitionUpdateReq.java, CompetitionVO.java, CompetitionQueryReq.java
│   │
│   ├── registration/                        # 报名模块（已完成）
│   │   ├── controller/RegistrationController.java
│   │   ├── service/RegistrationService.java
│   │   ├── service/impl/RegistrationServiceImpl.java
│   │   ├── mapper/RegistrationMapper.java
│   │   ├── entity/Registration.java
│   │   └── dto/RegistrationVO.java, RegistrationQueryReq.java
│   │
│   ├── score/                               # 成绩模块
│   └── notification/                        # 通知模块
```

### 前端目录结构 (`frontend/`)

```
src/
├── api/                                     # API 接口层（按模块分文件）
│   ├── request.js                           # Axios 实例封装（不可修改）
│   ├── user.js                              # 用户接口（已完成）
│   ├── competition.js                       # 竞赛接口（已完成）
│   ├── registration.js                      # 报名接口（已完成）
│   ├── score.js                             # 成绩接口
│   └── notification.js                      # 通知接口
│
├── assets/styles/                           # 样式资源
├── components/                              # 公共组件
│
├── layouts/
│   └── MainLayout.vue                       # 主布局（侧边栏 + 顶栏 + 内容区）
│
├── router/index.js                          # 路由配置（含路由守卫）
├── stores/user.js                           # Pinia 用户状态管理
├── utils/auth.js                            # token 存取工具
│
├── views/                                   # 页面（按角色分目录）
│   ├── login/LoginView.vue                  # 登录页（公共）
│   ├── student/                             # 学生页面
│   ├── teacher/                             # 教师页面
│   ├── admin/                               # 管理员页面
│   └── manager/                             # 竞赛负责人页面
│       ├── CompetitionList.vue              # 竞赛列表
│       ├── CompetitionForm.vue              # 竞赛表单
│       └── RegistrationList.vue             # 报名列表
│
├── App.vue
└── main.js
```

### 数据库初始化脚本

- `backend/src/main/resources/db/init.sql` — 包含全部 5 张表建表语句和测试数据

---

## 3. 前端开发规范

### 3.1 Vue 文件规范

- **必须使用** `<script setup>` 语法，禁止使用 Options API
- 单文件组件顺序：`<script setup>` → `<template>` → `<style>`
- 使用 Composition API（`ref`, `reactive`, `computed`, `onMounted` 等）

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { pageCompetition } from '@/api/competition'

const tableData = ref([])
const loading = ref(false)

const fetchData = async () => {
  loading.value = true
  try {
    tableData.value = await pageCompetition({ page: 1, size: 10 })
  } finally {
    loading.value = false
  }
}

onMounted(() => fetchData())
</script>

<template>
  <div class="page-container">
    <el-table :data="tableData" v-loading="loading">
      <!-- 表格列 -->
    </el-table>
  </div>
</template>
```

### 3.2 API 接口规范

- 所有接口函数放在 `src/api/` 目录下，按模块分文件
- 使用 `src/api/request.js` 中封装的 axios 实例（`baseURL: '/api'`）
- 函数命名：动词 + 名词，如 `createCompetition`, `pageCompetition`, `getCompetition`

```javascript
import request from './request'

export function createCompetition(data) {
  return request({ url: '/competition', method: 'post', data })
}

export function getCompetition(id) {
  return request({ url: `/competition/${id}`, method: 'get' })
}

export function pageCompetition(params) {
  return request({ url: '/competition', method: 'get', params })
}
```

### 3.3 状态管理规范

- 使用 Pinia，按功能模块拆分 store
- store 文件放在 `src/stores/` 下
- 使用 Composition API 风格（`defineStore('name', () => { ... })`）

### 3.4 路由规范

- 路由定义在 `src/router/index.js`
- 页面路由按角色前缀区分：`/student/...`, `/teacher/...`, `/admin/...`, `/manager/...`
- 所有页面组件使用懒加载：`() => import('@/views/xxx/XxxView.vue')`

### 3.5 UI 组件规范

- **必须使用 Element Plus 组件**，禁止引入其他 UI 库
- 表格使用 `<el-table>`, 表单使用 `<el-form>`, 弹窗使用 `<el-dialog>`
- 消息提示使用 `ElMessage`（已在 `request.js` 中全局处理错误）
- 按钮、输入框等使用 Element Plus 提供的组件

---

## 4. 后端开发规范

### 4.1 分层架构

每个业务模块严格遵循 5 层结构：

| 层 | 职责 | 依赖 |
|----|------|------|
| Controller | 接收请求、参数校验、调用 Service | Service |
| Service (接口) | 定义业务方法 | - |
| ServiceImpl | 实现业务逻辑 | Mapper |
| Mapper | 数据库操作（继承 BaseMapper） | - |
| Entity/DTO | 数据模型 | - |

### 4.2 Entity 规范

- 所有实体**必须继承** `BaseEntity`（提供 id, deleted, createTime, updateTime）
- 使用 `@TableName` 注解指定表名
- 使用 `@Data` + `@EqualsAndHashCode(callSuper = true)` 注解

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("competition")
public class Competition extends BaseEntity {
    private String title;
    private String description;
    // ...
}
```

### 4.3 DTO 规范

- 请求 DTO 命名：`XxxReq.java`，使用 `@NotBlank`, `@NotNull` 等校验注解
- 响应 DTO 命名：`XxxVO.java`
- DTO 文件放在对应模块的 `dto/` 包下

```java
@Data
public class CompetitionCreateReq {
    @NotBlank(message = "竞赛名称不能为空")
    private String title;
    // ...
}
```

### 4.4 Service 规范

- 接口继承 `IService<Entity>`
- 实现类继承 `ServiceImpl<Mapper, Entity>` 并实现接口
- 使用 `@Service` + `@RequiredArgsConstructor` 注解
- 查询使用 MyBatis-Plus 的 `lambdaQuery()` 链式调用

```java
// 接口
public interface CompetitionService extends IService<Competition> {
    Long create(CompetitionCreateReq req);
    CompetitionVO getVOById(Long id);
}

// 实现
@Service
@RequiredArgsConstructor
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition>
        implements CompetitionService {
    // 实现方法...
}
```

### 4.5 Mapper 规范

- 继承 `BaseMapper<Entity>`
- 使用 `@Mapper` 注解
- 简单查询用 MyBatis-Plus 自带方法，复杂查询用 `@Select` 注解或 XML

```java
@Mapper
public interface CompetitionMapper extends BaseMapper<Competition> {
}
```

### 4.6 Controller 规范

- 使用 `@RestController` + `@RequestMapping("/api/模块名")`
- 使用 `@RequiredArgsConstructor` 注入 Service
- 需要登录的接口加 `@RequireLogin`
- 需要特定角色的接口加 `@RequireRole("角色名")`
- 获取当前用户信息从 `request.getAttribute("userId")` 获取

```java
@RestController
@RequestMapping("/api/competition")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid CompetitionCreateReq req) {
        return R.ok(competitionService.create(req));
    }

    @GetMapping("/{id}")
    @RequireLogin
    public R<CompetitionVO> getById(@PathVariable Long id) {
        return R.ok(competitionService.getVOById(id));
    }
}
```

### 4.7 异常处理规范

- 业务异常统一使用 `throw new BusinessException("错误信息")`
- 或使用状态码：`throw new BusinessException(ResultCode.NOT_FOUND)`
- **禁止**在 Controller 中 try-catch，全局异常处理器会统一捕获

### 4.8 响应规范

- 所有 Controller 方法返回 `R<T>` 类型
- 成功：`R.ok(data)` 或 `R.ok()`
- 失败：`R.fail("message")` 或 `R.fail(ResultCode.XXX)`

---

## 5. 数据库规范

### 5.1 数据库配置

- 数据库名：`competition_db`
- 字符集：`utf8mb4`
- 连接地址：`jdbc:mysql://localhost:3306/competition_db`

### 5.2 表设计规范

- 表名：下划线命名，如 `sys_user`, `competition`, `registration`
- 字段名：下划线命名，如 `create_time`, `user_id`
- 所有表必须包含：`id`(主键自增), `deleted`(逻辑删除), `create_time`, `update_time`
- MyBatis-Plus 自动映射：下划线 → 驼峰（已配置 `map-underscore-to-camel-case: true`）

### 5.3 现有表结构

| 表名 | 说明 | 关键字段 |
|------|------|----------|
| `sys_user` | 用户表 | username, password, real_name, role, student_no, dept |
| `competition` | 竞赛表 | title, category, level, status, manager_id |
| `registration` | 报名表 | competition_id, user_id, status |
| `score` | 成绩表 | competition_id, user_id, score_value, ranking, award |
| `notification` | 通知表 | title, content, type, target_role, target_user_id, is_read |

### 5.4 逻辑删除

- 已配置全局逻辑删除：`deleted` 字段，0=正常，1=删除
- 调用 MyBatis-Plus 的 `remove()` 方法会自动设置 `deleted=1`
- 查询会自动过滤 `deleted=1` 的记录

### 5.5 自动填充

- `createTime`：插入时自动填充
- `updateTime`：插入和更新时自动填充
- **不要手动设置** createTime 和 updateTime

### 5.6 E-R 关系

```
sys_user 1──N competition      (负责人管理多个竞赛)
sys_user 1──N registration     (学生报名多条记录)
sys_user 1──N score            (学生有多条成绩)
competition 1──N registration  (竞赛有多条报名)
competition 1──N score         (竞赛有多条成绩)
```

---

## 6. API 规范

### 6.1 URL 设计

- 统一前缀：`/api/`
- 资源命名使用名词复数：`/api/competition`, `/api/registration`
- 遵循 RESTful 风格：

| 操作 | HTTP 方法 | URL 示例 | 说明 |
|------|-----------|----------|------|
| 创建 | POST | `/api/competition` | - |
| 详情 | GET | `/api/competition/{id}` | - |
| 分页列表 | GET | `/api/competition?page=1&size=10` | - |
| 更新 | PUT | `/api/competition/{id}` | - |
| 删除 | DELETE | `/api/competition/{id}` | - |

### 6.2 请求规范

- POST/PUT 请求体使用 JSON（`@RequestBody`）
- GET 查询参数使用 `@RequestParam` 或 `@PathVariable`
- 参数校验使用 `@Valid` + Jakarta Validation 注解

### 6.3 响应格式

所有接口统一返回以下格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 6.4 分页请求/响应

请求参数：`page`（页码，默认1）、`size`（每页条数，默认10）

响应使用 MyBatis-Plus 的 `IPage<T>` 格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [...],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

## 7. 权限体系

### 7.1 角色定义

| 角色 | 枚举值 | 说明 |
|------|--------|------|
| 学生 | `STUDENT` | 报名竞赛、查看成绩 |
| 教师 | `TEACHER` | 管理成绩、审核报名 |
| 管理员 | `ADMIN` | 系统管理、用户管理 |
| 竞赛负责人 | `COMPETITION_MANAGER` | 创建管理竞赛 |

### 7.2 认证机制

- 使用 JWT Token 认证
- Token 通过 `Authorization: Bearer <token>` 请求头传递
- Token 有效期：24 小时（86400000ms）
- Token 中包含：`userId`, `username`, `role`

### 7.3 权限控制

- `@RequireLogin` — 要求登录（任意角色）
- `@RequireRole("ADMIN")` — 要求特定角色
- 不加注解的接口 — 公开访问（如登录、注册）
- 拦截器自动将 `userId`, `username`, `role` 存入 `request.setAttribute()`

### 7.4 前端权限

- 路由守卫：未登录用户访问非 `/login` 页面时自动跳转登录页
- 登录后根据角色跳转到不同首页：
  - `ADMIN` → `/admin`
  - `COMPETITION_MANAGER` → `/manager`
  - `TEACHER` → `/teacher`
  - `STUDENT` → `/student`

---

## 8. UI 风格规范

### 8.1 布局结构

- 使用 `MainLayout.vue` 作为主布局
- 左侧：可折叠侧边栏（背景色 `#304156`，文字 `#bfcbd9`，选中 `#409EFF`）
- 右侧：顶部导航栏 + 内容区
- 使用 Element Plus 的 `el-container`, `el-aside`, `el-header`, `el-main`

### 8.2 页面开发风格

- 页面文件放在 `src/views/角色/` 目录下
- 文件命名：`XxxView.vue`（如 `CompetitionList.vue`, `CompetitionForm.vue`）
- 列表页使用 `<el-table>` + 分页
- 表单页使用 `<el-form>` + `<el-dialog>`
- 操作确认使用 `ElMessageBox.confirm()`
- 操作结果使用 `ElMessage.success()` / `ElMessage.error()`

### 8.3 色彩规范

- 主色调：Element Plus 默认蓝色 `#409EFF`
- 侧边栏背景：`#304156`
- 成功：`#67C23A`
- 警告：`#E6A23C`
- 危险：`#F56C6C`

---

## 9. 命名规范

### 9.1 后端命名

| 类型 | 规范 | 示例 |
|------|------|------|
| 包名 | 全小写 | `com.competition.module.competition` |
| 类名 | 大驼峰 | `CompetitionService`, `CompetitionController` |
| 方法名 | 小驼峰 | `createCompetition()`, `getVOById()` |
| 变量名 | 小驼峰 | `competitionId`, `userId` |
| 常量 | 全大写下划线 | `MAX_PAGE_SIZE` |
| Entity | 名词单数 | `Competition.java` |
| DTO(请求) | 名词 + Req | `CompetitionCreateReq.java` |
| DTO(响应) | 名词 + VO | `CompetitionVO.java` |
| Mapper | 名词 + Mapper | `CompetitionMapper.java` |
| Service | 名词 + Service | `CompetitionService.java` |
| Controller | 名词 + Controller | `CompetitionController.java` |

### 9.2 前端命名

| 类型 | 规范 | 示例 |
|------|------|------|
| 组件文件 | 大驼峰 | `CompetitionList.vue` |
| 页面文件 | 大驼峰 + View | `LoginView.vue` |
| API 函数 | 动词 + 名词 | `createCompetition()`, `pageCompetition()` |
| Store | use + 名词 + Store | `useUserStore` |
| 变量/函数 | 小驼峰 | `tableData`, `fetchData` |
| CSS 类名 | 短横线 | `.page-container`, `.search-bar` |

### 9.3 数据库命名

| 类型 | 规范 | 示例 |
|------|------|------|
| 表名 | 下划线 | `sys_user`, `competition` |
| 字段名 | 下划线 | `create_time`, `user_id` |
| 主键 | `id` | `BIGINT PRIMARY KEY AUTO_INCREMENT` |
| 外键字段 | `关联表_id` | `competition_id`, `user_id` |

---

## 10. AI 修改代码注意事项

### 10.1 严格禁止事项

- ❌ **禁止修改** `common/` 目录下的任何文件（架构层已搭建完成）
- ❌ **禁止修改** `request.js`, `auth.js`, `MainLayout.vue`, `router/index.js` 等基础架构文件
- ❌ **禁止**引入新的框架、UI 库或第三方依赖（如需引入必须明确说明理由）
- ❌ **禁止**擅自重构项目结构或变更已有代码风格
- ❌ **禁止**修改 `application.yml` 中的数据库连接、JWT 密钥等配置
- ❌ **禁止**删除或修改已有的 `init.sql` 表结构（只能新增）

### 10.2 开发新模块时必须遵守

1. **后端新模块**：在 `module/` 下创建新包，包含完整的 `controller/`, `service/`, `mapper/`, `entity/`, `dto/` 五层
2. **前端新页面**：在 `views/角色/` 目录下创建 `.vue` 文件，在 `router/index.js` 中添加路由
3. **新 API 接口**：在 `src/api/` 下对应模块文件中添加函数
4. **新数据库表**：在 `init.sql` 中追加建表语句，字段风格与现有表一致

### 10.3 代码风格保持一致

- Controller 必须使用 `@RequiredArgsConstructor` 构造器注入
- Service 必须使用接口 + 实现类分离
- Entity 必须继承 `BaseEntity`
- 所有响应必须使用 `R.ok()` / `R.fail()` 包装
- 前端 `.vue` 文件必须使用 `<script setup>` 语法
- 前端请求必须使用 `src/api/request.js` 中的 axios 实例

### 10.4 修改现有文件时

- **先读取文件**，理解现有代码后再修改
- **保持风格一致**：注释密度、命名方式、缩进格式必须与现有代码相同
- **最小化修改**：只修改需要变动的部分，不做无关的格式调整或代码优化
- **保留现有注释**：不要删除文件中原有的注释

### 10.5 新增文件时

- 参照同模块已有文件的写法
- 文件头部添加简洁的中文注释说明文件用途
- Entity 类添加 `@Data`, `@EqualsAndHashCode(callSuper = true)`, `@TableName` 注解
- DTO 类只添加 `@Data` 注解
- Controller 类添加 `@RestController`, `@RequestMapping`, `@RequiredArgsConstructor` 注解

---

## 附录：角色对照表

| 中文 | 英文枚举 | 路由前缀 | 侧边栏菜单 |
|------|----------|----------|------------|
| 学生 | STUDENT | `/student/` | 组员A负责 |
| 教师 | TEACHER | `/teacher/` | 组员B负责 |
| 管理员 | ADMIN | `/admin/` | 组员C负责 |
| 竞赛负责人 | COMPETITION_MANAGER | `/manager/` | 主开发者负责 |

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

## 附录：竞赛状态流转

```
0 草稿 → 1 发布中 → 2 报名中 → 3 进行中 → 4 已结束
```

## 附录：报名状态

```
0 待审核 → 1 已通过 / 2 已拒绝 / 3 已取消
```
