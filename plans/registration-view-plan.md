# 报名查看功能执行计划

## 一、功能概述

竞赛负责人查看报名情况模块，包含以下功能：
- 查看报名情况（分页列表）
- 查看报名学生信息
- 查看审核状态
- 条件筛选（按竞赛、状态、学生姓名等）
- 导出报名名单

---

## 二、数据库表结构

报名表 `registration` 已存在，结构如下：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 报名ID |
| competition_id | BIGINT | 竞赛ID |
| user_id | BIGINT | 报名用户ID |
| status | TINYINT | 状态: 0待审核 1已通过 2已拒绝 3已取消 |
| remark | VARCHAR(500) | 备注 |
| deleted | TINYINT | 逻辑删除 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

---

## 三、后端实现步骤

### 步骤 1：创建 Registration 实体类

**文件路径**：`backend/src/main/java/com/competition/module/registration/entity/Registration.java`

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("registration")
public class Registration extends BaseEntity {
    private Long competitionId;
    private Long userId;
    private Integer status;  // 0待审核 1已通过 2已拒绝 3已取消
    private String remark;
}
```

---

### 步骤 2：创建 DTO 类

#### 2.1 RegistrationVO.java（响应DTO）

**文件路径**：`backend/src/main/java/com/competition/module/registration/dto/RegistrationVO.java`

```java
@Data
public class RegistrationVO {
    private Long id;
    private Long competitionId;
    private String competitionTitle;  // 竞赛名称（关联查询）
    private Long userId;
    private String realName;          // 学生姓名（关联查询）
    private String studentNo;         // 学号（关联查询）
    private String dept;              // 院系（关联查询）
    private Integer status;
    private String statusText;        // 状态文本
    private String remark;
    private LocalDateTime createTime;
}
```

#### 2.2 RegistrationQueryReq.java（查询请求DTO）

**文件路径**：`backend/src/main/java/com/competition/module/registration/dto/RegistrationQueryReq.java`

```java
@Data
public class RegistrationQueryReq {
    private Long competitionId;       // 竞赛ID（必填，负责人只能看自己管理的竞赛）
    private Integer status;           // 审核状态
    private String studentName;       // 学生姓名（模糊查询）
    private Integer page = 1;
    private Integer size = 10;
}
```

---

### 步骤 3：创建 Mapper

**文件路径**：`backend/src/main/java/com/competition/module/registration/mapper/RegistrationMapper.java`

```java
@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {
}
```

---

### 步骤 4：创建 Service 接口

**文件路径**：`backend/src/main/java/com/competition/module/registration/service/RegistrationService.java`

```java
public interface RegistrationService extends IService<Registration> {

    /**
     * 分页查询报名列表（关联用户和竞赛信息）
     */
    IPage<RegistrationVO> page(RegistrationQueryReq req, Long managerId);

    /**
     * 导出报名名单（返回列表数据）
     */
    List<RegistrationVO> exportList(Long competitionId, Long managerId);
}
```

---

### 步骤 5：创建 Service 实现

**文件路径**：`backend/src/main/java/com/competition/module/registration/service/impl/RegistrationServiceImpl.java`

关键实现逻辑：
1. 分页查询报名表
2. 关联查询用户表获取学生信息
3. 关联查询竞赛表获取竞赛名称
4. 校验竞赛是否属于当前负责人
5. 支持按状态、学生姓名筛选
6. 导出功能返回全量数据

---

### 步骤 6：创建 Controller

**文件路径**：`backend/src/main/java/com/competition/module/registration/controller/RegistrationController.java`

```java
@RestController
@RequestMapping("/api/registration")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    /**
     * 分页查询报名列表
     */
    @GetMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<IPage<RegistrationVO>> page(RegistrationQueryReq req,
                                         HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(registrationService.page(req, managerId));
    }

    /**
     * 导出报名名单
     */
    @GetMapping("/export/{competitionId}")
    @RequireRole("COMPETITION_MANAGER")
    public R<List<RegistrationVO>> export(@PathVariable Long competitionId,
                                          HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(registrationService.exportList(competitionId, managerId));
    }
}
```

---

## 四、前端实现步骤

### 步骤 7：创建 API 接口文件

**文件路径**：`frontend/src/api/registration.js`

```javascript
import request from './request'

// 分页查询报名列表
export function pageRegistration(params) {
  return request({ url: '/registration', method: 'get', params })
}

// 导出报名名单
export function exportRegistration(competitionId) {
  return request({ url: `/registration/export/${competitionId}`, method: 'get' })
}
```

---

### 步骤 8：创建报名列表页面

**文件路径**：`frontend/src/views/manager/RegistrationList.vue`

页面功能：
1. 搜索栏：竞赛选择、审核状态、学生姓名
2. 表格列：竞赛名称、学生姓名、学号、院系、报名时间、状态、操作
3. 状态标签：待审核(info)、已通过(success)、已拒绝(danger)、已取消(warning)
4. 导出按钮：导出当前竞赛报名名单为 Excel

---

### 步骤 9：更新路由配置

**修改文件**：`frontend/src/router/index.js`

在竞赛负责人路由下添加：

```javascript
{
  path: 'registrations',
  name: 'ManagerRegistrations',
  component: () => import('@/views/manager/RegistrationList.vue'),
  meta: { title: '报名查看' }
}
```

---

## 五、文件清单

| 序号 | 文件路径 | 操作 |
|------|----------|------|
| 1 | `backend/.../registration/entity/Registration.java` | 新增 |
| 2 | `backend/.../registration/dto/RegistrationVO.java` | 新增 |
| 3 | `backend/.../registration/dto/RegistrationQueryReq.java` | 新增 |
| 4 | `backend/.../registration/mapper/RegistrationMapper.java` | 新增 |
| 5 | `backend/.../registration/service/RegistrationService.java` | 新增 |
| 6 | `backend/.../registration/service/impl/RegistrationServiceImpl.java` | 新增 |
| 7 | `backend/.../registration/controller/RegistrationController.java` | 新增 |
| 8 | `frontend/src/api/registration.js` | 新增 |
| 9 | `frontend/src/views/manager/RegistrationList.vue` | 新增 |
| 10 | `frontend/src/router/index.js` | 修改（添加路由） |

---

## 六、注意事项

1. **权限控制**：竞赛负责人只能查看自己管理的竞赛报名
2. **数据关联**：需要关联查询 `sys_user` 和 `competition` 表
3. **导出功能**：前端使用 JSON 数据，后续可扩展为 Excel 导出
4. **代码风格**：严格遵循 CLAUDE.md 中的开发规范
