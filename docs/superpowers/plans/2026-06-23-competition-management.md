# 竞赛管理 (Competition Management) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为竞赛负责人角色实现完整的竞赛管理功能，包括竞赛的增删改查、状态流转（发布/下架）、分页列表与条件筛选。

**Architecture:** 后端遵循 5 层架构（Entity → DTO → Mapper → Service → Controller），复用 common 模块的 BaseEntity、R 统一响应、JWT 认证拦截器。前端使用 Vue3 + Element Plus，页面放在 `views/manager/` 目录，API 放在 `src/api/competition.js`。

**Tech Stack:** Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.5, MySQL 8.x, Vue 3.5, Element Plus 2.14, Pinia 3, Axios 1.x

## Global Constraints

- 禁止修改 `common/` 目录下任何文件
- 禁止修改 `request.js`, `auth.js`, `MainLayout.vue`, `router/index.js` 基础架构文件（router 只允许追加路由，不可删除已有内容）
- 禁止引入新框架或 UI 库
- Entity 必须继承 `BaseEntity`，使用 `@Data` + `@EqualsAndHashCode(callSuper = true)` + `@TableName`
- Controller 使用 `@RestController` + `@RequestMapping("/api/competition")` + `@RequiredArgsConstructor`
- Service 使用接口 + Impl 分离，Impl 继承 `ServiceImpl<CompetitionMapper, Competition>`
- 所有响应使用 `R.ok()` / `R.fail()` 包装
- 前端 `.vue` 使用 `<script setup>` 语法
- 前端请求使用 `src/api/request.js` 中的 axios 实例
- 数据库字段下划线命名，自动映射驼峰

---

## File Structure

### 后端新增文件（`backend/src/main/java/com/competition/module/competition/`）

| 文件 | 职责 |
|------|------|
| `entity/Competition.java` | 竞赛实体，映射 competition 表 |
| `dto/CompetitionCreateReq.java` | 创建竞赛请求体 |
| `dto/CompetitionUpdateReq.java` | 编辑竞赛请求体 |
| `dto/CompetitionVO.java` | 竞赛详情响应体 |
| `dto/CompetitionQueryReq.java` | 竞赛列表查询参数 |
| `mapper/CompetitionMapper.java` | 数据库操作接口 |
| `service/CompetitionService.java` | 业务逻辑接口 |
| `service/impl/CompetitionServiceImpl.java` | 业务逻辑实现 |
| `controller/CompetitionController.java` | REST 接口 |

### 前端新增/修改文件

| 文件 | 职责 |
|------|------|
| `src/api/competition.js` | 竞赛 API 接口函数（已有，需补充） |
| `src/views/manager/CompetitionList.vue` | 竞赛列表页（表格+搜索+分页） |
| `src/views/manager/CompetitionForm.vue` | 竞赛创建/编辑表单弹窗 |
| `src/router/index.js` | 追加 manager 路由（不删除已有内容） |
| `layouts/MainLayout.vue` | 追加侧边栏菜单项（不删除已有内容） |

---

### Task 1: Competition Entity 实体类

**Files:**
- Create: `backend/src/main/java/com/competition/module/competition/entity/Competition.java`

**Interfaces:**
- Produces: `Competition` 实体类，供后续 Mapper/Service/Controller 使用

- [ ] **Step 1: 创建 Competition 实体类**

```java
package com.competition.module.competition.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 竞赛实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("competition")
public class Competition extends BaseEntity {

    /** 竞赛名称 */
    private String title;

    /** 竞赛描述 */
    private String description;

    /** 竞赛类别(学科竞赛/科创竞赛/文体竞赛等) */
    private String category;

    /** 竞赛级别(校级/省级/国家级) */
    private String level;

    /** 竞赛地点 */
    private String location;

    /** 最大参赛人数 */
    private Integer maxParticipants;

    /** 报名开始时间 */
    private LocalDateTime regStartTime;

    /** 报名结束时间 */
    private LocalDateTime regEndTime;

    /** 竞赛开始时间 */
    private LocalDateTime startTime;

    /** 竞赛结束时间 */
    private LocalDateTime endTime;

    /** 状态: 0草稿 1发布中 2报名中 3进行中 4已结束 */
    private Integer status;

    /** 负责人ID(关联sys_user.id) */
    private Long managerId;
}
```

- [ ] **Step 2: 确认编译无误**

Run: `cd backend && mvn compile -q`
Expected: BUILD SUCCESS（Entity 类无依赖，编译应直接通过）

---

### Task 2: DTO 数据传输对象

**Files:**
- Create: `backend/src/main/java/com/competition/module/competition/dto/CompetitionCreateReq.java`
- Create: `backend/src/main/java/com/competition/module/competition/dto/CompetitionUpdateReq.java`
- Create: `backend/src/main/java/com/competition/module/competition/dto/CompetitionVO.java`
- Create: `backend/src/main/java/com/competition/module/competition/dto/CompetitionQueryReq.java`

**Interfaces:**
- Produces: `CompetitionCreateReq`, `CompetitionUpdateReq`, `CompetitionVO`, `CompetitionQueryReq` — 供 Service 和 Controller 使用

- [ ] **Step 1: 创建 CompetitionCreateReq.java**

```java
package com.competition.module.competition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建竞赛请求
 */
@Data
public class CompetitionCreateReq {

    @NotBlank(message = "竞赛名称不能为空")
    private String title;

    /** 竞赛描述 */
    private String description;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 竞赛地点 */
    private String location;

    /** 最大参赛人数 */
    private Integer maxParticipants;

    /** 报名开始时间 */
    private LocalDateTime regStartTime;

    /** 报名结束时间 */
    private LocalDateTime regEndTime;

    /** 竞赛开始时间 */
    private LocalDateTime startTime;

    /** 竞赛结束时间 */
    private LocalDateTime endTime;
}
```

- [ ] **Step 2: 创建 CompetitionUpdateReq.java**

```java
package com.competition.module.competition.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 编辑竞赛请求
 */
@Data
public class CompetitionUpdateReq {

    /** 竞赛名称 */
    private String title;

    /** 竞赛描述 */
    private String description;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 竞赛地点 */
    private String location;

    /** 最大参赛人数 */
    private Integer maxParticipants;

    /** 报名开始时间 */
    private LocalDateTime regStartTime;

    /** 报名结束时间 */
    private LocalDateTime regEndTime;

    /** 竞赛开始时间 */
    private LocalDateTime startTime;

    /** 竞赛结束时间 */
    private LocalDateTime endTime;
}
```

- [ ] **Step 3: 创建 CompetitionVO.java**

```java
package com.competition.module.competition.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 竞赛详情响应
 */
@Data
public class CompetitionVO {

    private Long id;

    /** 竞赛名称 */
    private String title;

    /** 竞赛描述 */
    private String description;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 竞赛地点 */
    private String location;

    /** 最大参赛人数 */
    private Integer maxParticipants;

    /** 报名开始时间 */
    private LocalDateTime regStartTime;

    /** 报名结束时间 */
    private LocalDateTime regEndTime;

    /** 竞赛开始时间 */
    private LocalDateTime startTime;

    /** 竞赛结束时间 */
    private LocalDateTime endTime;

    /** 状态: 0草稿 1发布中 2报名中 3进行中 4已结束 */
    private Integer status;

    /** 负责人ID */
    private Long managerId;

    /** 负责人姓名(关联查询) */
    private String managerName;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
```

- [ ] **Step 4: 创建 CompetitionQueryReq.java**

```java
package com.competition.module.competition.dto;

import lombok.Data;

/**
 * 竞赛列表查询参数
 */
@Data
public class CompetitionQueryReq {

    /** 竞赛名称(模糊搜索) */
    private String title;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 状态 */
    private Integer status;

    /** 页码(默认1) */
    private Integer page = 1;

    /** 每页条数(默认10) */
    private Integer size = 10;
}
```

- [ ] **Step 5: 确认编译无误**

Run: `cd backend && mvn compile -q`
Expected: BUILD SUCCESS

---

### Task 3: CompetitionMapper 数据访问层

**Files:**
- Create: `backend/src/main/java/com/competition/module/competition/mapper/CompetitionMapper.java`

**Interfaces:**
- Produces: `CompetitionMapper extends BaseMapper<Competition>` — 供 ServiceImpl 注入使用

- [ ] **Step 1: 创建 CompetitionMapper.java**

```java
package com.competition.module.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.competition.entity.Competition;
import org.apache.ibatis.annotations.Mapper;

/**
 * 竞赛 Mapper
 */
@Mapper
public interface CompetitionMapper extends BaseMapper<Competition> {
}
```

- [ ] **Step 2: 确认编译无误**

Run: `cd backend && mvn compile -q`
Expected: BUILD SUCCESS

---

### Task 4: CompetitionService 业务逻辑层

**Files:**
- Create: `backend/src/main/java/com/competition/module/competition/service/CompetitionService.java`
- Create: `backend/src/main/java/com/competition/module/competition/service/impl/CompetitionServiceImpl.java`

**Interfaces:**
- Produces: `CompetitionService` 接口，定义以下方法供 Controller 调用：
  - `Long create(Long managerId, CompetitionCreateReq req)` — 创建竞赛
  - `void update(Long id, CompetitionUpdateReq req)` — 编辑竞赛
  - `void delete(Long id)` — 删除竞赛（逻辑删除）
  - `CompetitionVO getVOById(Long id)` — 查看竞赛详情
  - `IPage<CompetitionVO> page(CompetitionQueryReq req)` — 分页查询
  - `void publish(Long id)` — 发布竞赛（状态改为1）
  - `void unpublish(Long id)` — 下架竞赛（状态改回0）

- [ ] **Step 1: 创建 CompetitionService.java 接口**

```java
package com.competition.module.competition.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.competition.dto.*;
import com.competition.module.competition.entity.Competition;

/**
 * 竞赛 Service
 */
public interface CompetitionService extends IService<Competition> {

    /**
     * 创建竞赛
     * @param managerId 当前登录用户ID(负责人)
     * @param req 创建请求
     * @return 竞赛ID
     */
    Long create(Long managerId, CompetitionCreateReq req);

    /**
     * 编辑竞赛
     */
    void update(Long id, CompetitionUpdateReq req);

    /**
     * 删除竞赛(逻辑删除)
     */
    void delete(Long id);

    /**
     * 查看竞赛详情
     */
    CompetitionVO getVOById(Long id);

    /**
     * 分页查询竞赛列表
     */
    IPage<CompetitionVO> page(CompetitionQueryReq req);

    /**
     * 发布竞赛(状态 0→1)
     */
    void publish(Long id);

    /**
     * 下架竞赛(状态 1→0)
     */
    void unpublish(Long id);
}
```

- [ ] **Step 2: 创建 CompetitionServiceImpl.java 实现类**

```java
package com.competition.module.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.dto.*;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
import com.competition.module.competition.service.CompetitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 竞赛 Service 实现
 */
@Service
@RequiredArgsConstructor
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition>
        implements CompetitionService {

    @Override
    public Long create(Long managerId, CompetitionCreateReq req) {
        Competition competition = new Competition();
        BeanUtils.copyProperties(req, competition);
        competition.setManagerId(managerId);
        competition.setStatus(0); // 默认草稿状态
        save(competition);
        return competition.getId();
    }

    @Override
    public void update(Long id, CompetitionUpdateReq req) {
        Competition competition = getById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        BeanUtils.copyProperties(req, competition);
        updateById(competition);
    }

    @Override
    public void delete(Long id) {
        Competition competition = getById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        removeById(id);
    }

    @Override
    public CompetitionVO getVOById(Long id) {
        Competition competition = getById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        return toVO(competition);
    }

    @Override
    public IPage<CompetitionVO> page(CompetitionQueryReq req) {
        Page<Competition> page = new Page<>(req.getPage(), req.getSize());

        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(req.getTitle()), Competition::getTitle, req.getTitle())
                .eq(StringUtils.hasText(req.getCategory()), Competition::getCategory, req.getCategory())
                .eq(StringUtils.hasText(req.getLevel()), Competition::getLevel, req.getLevel())
                .eq(req.getStatus() != null, Competition::getStatus, req.getStatus())
                .orderByDesc(Competition::getCreateTime);

        IPage<Competition> pageResult = page(page, wrapper);

        // 转换为 VO 分页
        Page<CompetitionVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public void publish(Long id) {
        Competition competition = getById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        if (competition.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的竞赛才能发布");
        }
        competition.setStatus(1);
        updateById(competition);
    }

    @Override
    public void unpublish(Long id) {
        Competition competition = getById(id);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        if (competition.getStatus() != 1) {
            throw new BusinessException("只有发布中的竞赛才能下架");
        }
        competition.setStatus(0);
        updateById(competition);
    }

    /**
     * Entity 转 VO
     */
    private CompetitionVO toVO(Competition competition) {
        CompetitionVO vo = new CompetitionVO();
        BeanUtils.copyProperties(competition, vo);
        return vo;
    }
}
```

- [ ] **Step 3: 确认编译无误**

Run: `cd backend && mvn compile -q`
Expected: BUILD SUCCESS

---

### Task 5: CompetitionController 接口层

**Files:**
- Create: `backend/src/main/java/com/competition/module/competition/controller/CompetitionController.java`

**Interfaces:**
- Consumes: `CompetitionService` (Task 4)
- Produces: 7 个 REST API 端点：
  - `POST /api/competition` — 创建竞赛
  - `PUT /api/competition/{id}` — 编辑竞赛
  - `DELETE /api/competition/{id}` — 删除竞赛
  - `GET /api/competition/{id}` — 查看竞赛详情
  - `GET /api/competition` — 分页查询竞赛列表
  - `PUT /api/competition/{id}/publish` — 发布竞赛
  - `PUT /api/competition/{id}/unpublish` — 下架竞赛

- [ ] **Step 1: 创建 CompetitionController.java**

```java
package com.competition.module.competition.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.competition.dto.*;
import com.competition.module.competition.service.CompetitionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 竞赛控制器
 */
@RestController
@RequestMapping("/api/competition")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    /**
     * 创建竞赛
     */
    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid CompetitionCreateReq req,
                          HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(competitionService.create(managerId, req));
    }

    /**
     * 编辑竞赛
     */
    @PutMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> update(@PathVariable Long id,
                          @RequestBody CompetitionUpdateReq req) {
        competitionService.update(id, req);
        return R.ok();
    }

    /**
     * 删除竞赛
     */
    @DeleteMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> delete(@PathVariable Long id) {
        competitionService.delete(id);
        return R.ok();
    }

    /**
     * 查看竞赛详情
     */
    @GetMapping("/{id}")
    @RequireLogin
    public R<CompetitionVO> getById(@PathVariable Long id) {
        return R.ok(competitionService.getVOById(id));
    }

    /**
     * 分页查询竞赛列表
     */
    @GetMapping
    @RequireLogin
    public R<IPage<CompetitionVO>> page(CompetitionQueryReq req) {
        return R.ok(competitionService.page(req));
    }

    /**
     * 发布竞赛
     */
    @PutMapping("/{id}/publish")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> publish(@PathVariable Long id) {
        competitionService.publish(id);
        return R.ok();
    }

    /**
     * 下架竞赛
     */
    @PutMapping("/{id}/unpublish")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> unpublish(@PathVariable Long id) {
        competitionService.unpublish(id);
        return R.ok();
    }
}
```

- [ ] **Step 2: 确认编译无误**

Run: `cd backend && mvn compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: 启动后端验证接口注册**

Run: `cd backend && mvn spring-boot:run`
Expected: 控制台显示 `Started CompetitionApplication` 无报错
Then: 停止进程 (`Ctrl+C`)

---

### Task 6: 前端 API 接口函数

**Files:**
- Modify: `frontend/src/api/competition.js` — 补充完整的 API 函数

**Interfaces:**
- Produces: `createCompetition`, `updateCompetition`, `deleteCompetition`, `getCompetition`, `pageCompetition`, `publishCompetition`, `unpublishCompetition` — 供页面组件调用

- [ ] **Step 1: 重写 competition.js**

```javascript
import request from './request'

// 创建竞赛
export function createCompetition(data) {
  return request({ url: '/competition', method: 'post', data })
}

// 编辑竞赛
export function updateCompetition(id, data) {
  return request({ url: `/competition/${id}`, method: 'put', data })
}

// 删除竞赛
export function deleteCompetition(id) {
  return request({ url: `/competition/${id}`, method: 'delete' })
}

// 查询竞赛详情
export function getCompetition(id) {
  return request({ url: `/competition/${id}`, method: 'get' })
}

// 竞赛分页列表
export function pageCompetition(params) {
  return request({ url: '/competition', method: 'get', params })
}

// 发布竞赛
export function publishCompetition(id) {
  return request({ url: `/competition/${id}/publish`, method: 'put' })
}

// 下架竞赛
export function unpublishCompetition(id) {
  return request({ url: `/competition/${id}/unpublish`, method: 'put' })
}
```

---

### Task 7: 竞赛列表页 CompetitionList.vue

**Files:**
- Create: `frontend/src/views/manager/CompetitionList.vue`

**Interfaces:**
- Consumes: `pageCompetition`, `deleteCompetition`, `publishCompetition`, `unpublishCompetition` (Task 6)
- Produces: 竞赛列表页面，包含搜索栏、表格、分页、操作按钮

- [ ] **Step 1: 创建 CompetitionList.vue**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { pageCompetition, deleteCompetition, publishCompetition, unpublishCompetition } from '@/api/competition'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

// 搜索条件
const queryParams = ref({
  title: '',
  category: '',
  level: '',
  status: null,
  page: 1,
  size: 10
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 状态选项
const statusOptions = [
  { label: '草稿', value: 0 },
  { label: '发布中', value: 1 },
  { label: '报名中', value: 2 },
  { label: '进行中', value: 3 },
  { label: '已结束', value: 4 }
]

const categoryOptions = ['学科竞赛', '科创竞赛', '文体竞赛']
const levelOptions = ['校级', '省级', '国家级']

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await pageCompetition(queryParams.value)
    tableData.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.value.page = 1
  fetchData()
}

// 重置搜索
const handleReset = () => {
  queryParams.value = {
    title: '',
    category: '',
    level: '',
    status: null,
    page: 1,
    size: 10
  }
  fetchData()
}

// 分页变化
const handlePageChange = (page) => {
  queryParams.value.page = page
  fetchData()
}

const handleSizeChange = (size) => {
  queryParams.value.size = size
  queryParams.value.page = 1
  fetchData()
}

// 新增竞赛
const handleCreate = () => {
  router.push('/manager/competition/create')
}

// 编辑竞赛
const handleEdit = (row) => {
  router.push(`/manager/competition/edit/${row.id}`)
}

// 删除竞赛
const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该竞赛吗？', '提示', { type: 'warning' })
  await deleteCompetition(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

// 发布竞赛
const handlePublish = async (row) => {
  await ElMessageBox.confirm('确定要发布该竞赛吗？', '提示', { type: 'info' })
  await publishCompetition(row.id)
  ElMessage.success('发布成功')
  fetchData()
}

// 下架竞赛
const handleUnpublish = async (row) => {
  await ElMessageBox.confirm('确定要下架该竞赛吗？', '提示', { type: 'warning' })
  await unpublishCompetition(row.id)
  ElMessage.success('下架成功')
  fetchData()
}

// 状态标签样式
const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning', 3: 'primary', 4: 'danger' }
  return map[status] || 'info'
}

const getStatusLabel = (status) => {
  const map = { 0: '草稿', 1: '发布中', 2: '报名中', 3: '进行中', 4: '已结束' }
  return map[status] || '未知'
}

onMounted(() => fetchData())
</script>

<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" class="search-bar">
      <el-form-item label="竞赛名称">
        <el-input v-model="queryParams.title" placeholder="请输入竞赛名称" clearable />
      </el-form-item>
      <el-form-item label="类别">
        <el-select v-model="queryParams.category" placeholder="请选择类别" clearable>
          <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="级别">
        <el-select v-model="queryParams.level" placeholder="请选择级别" clearable>
          <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作栏 -->
    <el-row style="margin-bottom: 16px;">
      <el-button type="primary" @click="handleCreate">新增竞赛</el-button>
    </el-row>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="竞赛名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="category" label="类别" width="100" />
      <el-table-column prop="level" label="级别" width="80" />
      <el-table-column prop="location" label="地点" width="120" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名时间" width="160">
        <template #default="{ row }">
          {{ row.regStartTime?.substring(0, 10) }} ~ {{ row.regEndTime?.substring(0, 10) }}
        </template>
      </el-table-column>
      <el-table-column label="竞赛时间" width="160">
        <template #default="{ row }">
          {{ row.startTime?.substring(0, 10) }} ~ {{ row.endTime?.substring(0, 10) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button
            v-if="row.status === 0"
            type="success" link @click="handlePublish(row)">发布</el-button>
          <el-button
            v-if="row.status === 1"
            type="warning" link @click="handleUnpublish(row)">下架</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      style="margin-top: 16px; justify-content: flex-end;"
      :current-page="queryParams.page"
      :page-size="queryParams.size"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>

<style scoped>
.search-bar {
  padding: 16px;
  background: #fff;
  border-radius: 4px;
  margin-bottom: 16px;
}
</style>
```

---

### Task 8: 竞赛表单页 CompetitionForm.vue

**Files:**
- Create: `frontend/src/views/manager/CompetitionForm.vue`

**Interfaces:**
- Consumes: `createCompetition`, `updateCompetition`, `getCompetition` (Task 6)
- Produces: 竞赛创建/编辑表单页，通过路由参数 `id` 区分新增/编辑模式

- [ ] **Step 1: 创建 CompetitionForm.vue**

```vue
<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createCompetition, updateCompetition, getCompetition } from '@/api/competition'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)

const form = ref({
  title: '',
  description: '',
  category: '',
  level: '',
  location: '',
  maxParticipants: null,
  regStartTime: '',
  regEndTime: '',
  startTime: '',
  endTime: ''
})

const rules = {
  title: [{ required: true, message: '请输入竞赛名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择竞赛类别', trigger: 'change' }],
  level: [{ required: true, message: '请选择竞赛级别', trigger: 'change' }]
}

const categoryOptions = ['学科竞赛', '科创竞赛', '文体竞赛']
const levelOptions = ['校级', '省级', '国家级']

const formRef = ref(null)

// 如果是编辑模式，加载数据
const loadDetail = async () => {
  if (!route.params.id) return
  loading.value = true
  try {
    const data = await getCompetition(route.params.id)
    Object.keys(form.value).forEach(key => {
      if (data[key] !== undefined && data[key] !== null) {
        form.value[key] = data[key]
      }
    })
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isEdit.value) {
      await updateCompetition(route.params.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createCompetition(form.value)
      ElMessage.success('创建成功')
    }
    router.push('/manager/competitions')
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  router.push('/manager/competitions')
}

onMounted(() => loadDetail())
</script>

<template>
  <div class="page-container" v-loading="loading">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑竞赛' : '新增竞赛' }}</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 700px;"
      >
        <el-form-item label="竞赛名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入竞赛名称" />
        </el-form-item>

        <el-form-item label="竞赛类别" prop="category">
          <el-select v-model="form.category" placeholder="请选择类别" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>

        <el-form-item label="竞赛级别" prop="level">
          <el-select v-model="form.level" placeholder="请选择级别" style="width: 100%;">
            <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>

        <el-form-item label="竞赛地点">
          <el-input v-model="form.location" placeholder="请输入竞赛地点" />
        </el-form-item>

        <el-form-item label="最大参赛人数">
          <el-input-number v-model="form.maxParticipants" :min="1" :max="99999" style="width: 100%;" />
        </el-form-item>

        <el-form-item label="报名时间">
          <el-date-picker
            v-model="form.regStartTime"
            type="datetime"
            placeholder="报名开始时间"
            style="width: 48%;"
          />
          <span style="margin: 0 4px;">~</span>
          <el-date-picker
            v-model="form.regEndTime"
            type="datetime"
            placeholder="报名结束时间"
            style="width: 48%;"
          />
        </el-form-item>

        <el-form-item label="竞赛时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="竞赛开始时间"
            style="width: 48%;"
          />
          <span style="margin: 0 4px;">~</span>
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="竞赛结束时间"
            style="width: 48%;"
          />
        </el-form-item>

        <el-form-item label="竞赛描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入竞赛描述" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
```

---

### Task 9: 路由配置与侧边栏菜单

**Files:**
- Modify: `frontend/src/router/index.js` — 追加 manager 路由
- Modify: `frontend/src/layouts/MainLayout.vue` — 追加侧边栏菜单项

**Interfaces:**
- Consumes: `CompetitionList.vue` (Task 7), `CompetitionForm.vue` (Task 8)

- [ ] **Step 1: 在 router/index.js 的 children 数组中追加路由**

在 `src/router/index.js` 的 `children: [...]` 数组中，注释行下方追加：

```javascript
// 竞赛负责人路由
{ path: 'manager/competitions', component: () => import('@/views/manager/CompetitionList.vue') },
{ path: 'manager/competition/create', component: () => import('@/views/manager/CompetitionForm.vue') },
{ path: 'manager/competition/edit/:id', component: () => import('@/views/manager/CompetitionForm.vue') },
```

**注意：** 不删除已有内容，只在 children 数组末尾追加。

- [ ] **Step 2: 在 MainLayout.vue 的 el-menu 中追加侧边栏菜单**

在 `layouts/MainLayout.vue` 的 `<!-- 竞赛负责人菜单 - 你添加 -->` 注释处，替换为：

```html
<el-sub-menu index="/manager">
  <template #title>
    <el-icon><Trophy /></el-icon>
    <span>竞赛管理</span>
  </template>
  <el-menu-item index="/manager/competitions">竞赛列表</el-menu-item>
</el-sub-menu>
```

同时在 `<script setup>` 中导入图标：

```javascript
import { Trophy } from '@element-plus/icons-vue'
```

**注意：** 不删除已有的菜单注释和代码，只替换竞赛负责人部分的注释。

- [ ] **Step 3: 前端构建验证**

Run: `cd frontend && npm run build`
Expected: 构建成功，无报错

---

## Self-Review

### 1. Spec coverage

| 需求 | 覆盖 Task | 状态 |
|------|-----------|------|
| 创建竞赛 | Task 5 (POST), Task 8 (Form) | ✅ |
| 编辑竞赛 | Task 5 (PUT), Task 8 (Form) | ✅ |
| 删除竞赛 | Task 5 (DELETE), Task 7 (按钮) | ✅ |
| 查看竞赛详情 | Task 5 (GET /{id}), Task 8 (加载) | ✅ |
| 发布竞赛 | Task 5 (PUT /publish), Task 7 (按钮) | ✅ |
| 下架竞赛 | Task 5 (PUT /unpublish), Task 7 (按钮) | ✅ |
| 状态管理 | Task 7 (状态标签+条件按钮) | ✅ |
| 竞赛查询 | Task 5 (GET 分页), Task 7 (搜索栏) | ✅ |

### 2. Placeholder scan

- 无 TBD / TODO
- 无 "implement later"
- 所有代码步骤包含完整代码块

### 3. Type consistency

- Entity `Competition` 字段与 DTO 一致
- `CompetitionVO` 字段与 Entity 对应
- 前端 API 函数签名与后端 Controller URL 匹配
- 状态值 0/1/2/3/4 在前后端一致

---

## Execution Handoff

**Plan complete and saved to `docs/superpowers/plans/2026-06-23-competition-management.md`. Two execution options:**

**1. Subagent-Driven (recommended)** — I dispatch a fresh subagent per task, review between tasks, fast iteration

**2. Inline Execution** — Execute tasks in this session using executing-plans, batch execution with checkpoints

**Which approach?**
