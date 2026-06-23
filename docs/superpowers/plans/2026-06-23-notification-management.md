# 公告管理功能实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为竞赛负责人模块实现公告管理功能，支持发布公告、编辑公告、删除公告、查看公告列表和详情。

**Architecture:** 后端使用 Spring Boot + MyBatis-Plus 实现 RESTful API，前端使用 Vue 3 + Element Plus 实现管理界面。遵循现有模块的分层架构：Controller → Service → Mapper → Entity/DTO。

**Tech Stack:** Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.5, Vue 3.5.x, Element Plus 2.14.x

## Global Constraints

- 后端 Controller 使用 `@RequiredArgsConstructor` 构造器注入
- Service 使用接口 + 实现类分离
- Entity 继承 `BaseEntity`
- 所有响应使用 `R.ok()` / `R.fail()` 包装
- 前端 `.vue` 文件使用 `<script setup>` 语法
- 前端请求使用 `src/api/request.js` 中的 axios 实例
- 公告类型：SYSTEM（系统公告）、COMPETITION（竞赛公告）
- 目标角色：STUDENT、TEACHER、ALL（全员）

---

## Task 1: 创建后端 Entity 和 DTO

**Files:**
- Create: `backend/src/main/java/com/competition/module/notification/entity/Notification.java`
- Create: `backend/src/main/java/com/competition/module/notification/dto/NotificationCreateReq.java`
- Create: `backend/src/main/java/com/competition/module/notification/dto/NotificationUpdateReq.java`
- Create: `backend/src/main/java/com/competition/module/notification/dto/NotificationVO.java`
- Create: `backend/src/main/java/com/competition/module/notification/dto/NotificationQueryReq.java`

**Interfaces:**
- Produces: `Notification` entity with fields: title, content, type, targetRole, targetUserId, isRead
- Produces: `NotificationCreateReq` with validation annotations
- Produces: `NotificationUpdateReq` with validation annotations
- Produces: `NotificationVO` for response
- Produces: `NotificationQueryReq` for query parameters

- [ ] **Step 1: 创建 Notification 实体类**

```java
package com.competition.module.notification.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
public class Notification extends BaseEntity {
    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    private String type;

    /**
     * 目标角色(为空表示全员)
     */
    private String targetRole;

    /**
     * 指定用户ID(为空表示群发)
     */
    private Long targetUserId;

    /**
     * 是否已读: 0未读 1已读
     */
    private Integer isRead;
}
```

- [ ] **Step 2: 创建 NotificationCreateReq 请求 DTO**

```java
package com.competition.module.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建公告请求
 */
@Data
public class NotificationCreateReq {
    /**
     * 通知标题
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "公告标题不能超过200个字符")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "公告内容不能为空")
    private String content;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    @NotBlank(message = "公告类型不能为空")
    private String type;

    /**
     * 目标角色: STUDENT/TEACHER/ALL
     */
    private String targetRole;
}
```

- [ ] **Step 3: 创建 NotificationUpdateReq 请求 DTO**

```java
package com.competition.module.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新公告请求
 */
@Data
public class NotificationUpdateReq {
    /**
     * 通知标题
     */
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "公告标题不能超过200个字符")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "公告内容不能为空")
    private String content;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    @NotBlank(message = "公告类型不能为空")
    private String type;

    /**
     * 目标角色: STUDENT/TEACHER/ALL
     */
    private String targetRole;
}
```

- [ ] **Step 4: 创建 NotificationVO 响应 DTO**

```java
package com.competition.module.notification.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告响应 VO
 */
@Data
public class NotificationVO {
    /**
     * 通知ID
     */
    private Long id;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    private String type;

    /**
     * 目标角色
     */
    private String targetRole;

    /**
     * 指定用户ID
     */
    private Long targetUserId;

    /**
     * 是否已读: 0未读 1已读
     */
    private Integer isRead;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
```

- [ ] **Step 5: 创建 NotificationQueryReq 查询 DTO**

```java
package com.competition.module.notification.dto;

import lombok.Data;

/**
 * 公告查询请求
 */
@Data
public class NotificationQueryReq {
    /**
     * 通知标题（模糊查询）
     */
    private String title;

    /**
     * 类型: SYSTEM/COMPETITION
     */
    private String type;

    /**
     * 目标角色
     */
    private String targetRole;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页条数
     */
    private Integer size = 10;
}
```

- [ ] **Step 6: 提交代码**

```bash
git add backend/src/main/java/com/competition/module/notification/
git commit -m "feat(notification): add entity and DTO classes"
```

---

## Task 2: 创建后端 Mapper 和 Service

**Files:**
- Create: `backend/src/main/java/com/competition/module/notification/mapper/NotificationMapper.java`
- Create: `backend/src/main/java/com/competition/module/notification/service/NotificationService.java`
- Create: `backend/src/main/java/com/competition/module/notification/service/impl/NotificationServiceImpl.java`

**Interfaces:**
- Consumes: `Notification` entity from Task 1
- Consumes: `NotificationCreateReq`, `NotificationUpdateReq`, `NotificationVO`, `NotificationQueryReq` from Task 1
- Produces: `NotificationMapper` with BaseMapper interface
- Produces: `NotificationService` with CRUD methods
- Produces: `NotificationServiceImpl` with business logic

- [ ] **Step 1: 创建 NotificationMapper 接口**

```java
package com.competition.module.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知公告 Mapper
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
```

- [ ] **Step 2: 创建 NotificationService 接口**

```java
package com.competition.module.notification.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.notification.dto.*;
import com.competition.module.notification.entity.Notification;

/**
 * 通知公告 Service 接口
 */
public interface NotificationService extends IService<Notification> {
    /**
     * 创建公告
     */
    Long create(NotificationCreateReq req);

    /**
     * 更新公告
     */
    void update(Long id, NotificationUpdateReq req);

    /**
     * 删除公告
     */
    void delete(Long id);

    /**
     * 根据ID获取公告VO
     */
    NotificationVO getVOById(Long id);

    /**
     * 分页查询公告
     */
    IPage<NotificationVO> page(NotificationQueryReq req);
}
```

- [ ] **Step 3: 创建 NotificationServiceImpl 实现类**

```java
package com.competition.module.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.notification.dto.*;
import com.competition.module.notification.entity.Notification;
import com.competition.module.notification.mapper.NotificationMapper;
import com.competition.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 通知公告 Service 实现
 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification>
        implements NotificationService {

    @Override
    public Long create(NotificationCreateReq req) {
        Notification notification = new Notification();
        BeanUtils.copyProperties(req, notification);
        notification.setIsRead(0);
        save(notification);
        return notification.getId();
    }

    @Override
    public void update(Long id, NotificationUpdateReq req) {
        Notification notification = getById(id);
        if (notification == null) {
            throw new BusinessException("公告不存在");
        }
        BeanUtils.copyProperties(req, notification);
        updateById(notification);
    }

    @Override
    public void delete(Long id) {
        Notification notification = getById(id);
        if (notification == null) {
            throw new BusinessException("公告不存在");
        }
        removeById(id);
    }

    @Override
    public NotificationVO getVOById(Long id) {
        Notification notification = getById(id);
        if (notification == null) {
            throw new BusinessException("公告不存在");
        }
        NotificationVO vo = new NotificationVO();
        BeanUtils.copyProperties(notification, vo);
        return vo;
    }

    @Override
    public IPage<NotificationVO> page(NotificationQueryReq req) {
        Page<Notification> page = new Page<>(req.getPage(), req.getSize());
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(req.getTitle())) {
            wrapper.like(Notification::getTitle, req.getTitle());
        }
        if (StringUtils.hasText(req.getType())) {
            wrapper.eq(Notification::getType, req.getType());
        }
        if (StringUtils.hasText(req.getTargetRole())) {
            wrapper.eq(Notification::getTargetRole, req.getTargetRole());
        }

        wrapper.orderByDesc(Notification::getCreateTime);

        IPage<Notification> pageResult = page(page, wrapper);

        // 转换为 VO
        Page<NotificationVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(notification -> {
            NotificationVO vo = new NotificationVO();
            BeanUtils.copyProperties(notification, vo);
            return vo;
        }).toList());

        return voPage;
    }
}
```

- [ ] **Step 4: 提交代码**

```bash
git add backend/src/main/java/com/competition/module/notification/mapper/
git add backend/src/main/java/com/competition/module/notification/service/
git commit -m "feat(notification): add mapper and service layer"
```

---

## Task 3: 创建后端 Controller

**Files:**
- Create: `backend/src/main/java/com/competition/module/notification/controller/NotificationController.java`

**Interfaces:**
- Consumes: `NotificationService` from Task 2
- Consumes: `NotificationCreateReq`, `NotificationUpdateReq`, `NotificationVO`, `NotificationQueryReq` from Task 1
- Produces: RESTful API endpoints for CRUD operations
- Produces: `R<NotificationVO>`, `R<Long>`, `R<Void>`, `R<IPage<NotificationVO>>` responses

- [ ] **Step 1: 创建 NotificationController**

```java
package com.competition.module.notification.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.notification.dto.*;
import com.competition.module.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通知公告 Controller
 */
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 创建公告
     */
    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid NotificationCreateReq req) {
        return R.ok(notificationService.create(req));
    }

    /**
     * 更新公告
     */
    @PutMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid NotificationUpdateReq req) {
        notificationService.update(id, req);
        return R.ok();
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return R.ok();
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    @RequireLogin
    public R<NotificationVO> getById(@PathVariable Long id) {
        return R.ok(notificationService.getVOById(id));
    }

    /**
     * 分页查询公告
     */
    @GetMapping
    @RequireLogin
    public R<IPage<NotificationVO>> page(NotificationQueryReq req) {
        return R.ok(notificationService.page(req));
    }
}
```

- [ ] **Step 2: 提交代码**

```bash
git add backend/src/main/java/com/competition/module/notification/controller/
git commit -m "feat(notification): add notification controller"
```

---

## Task 4: 创建前端 API 接口

**Files:**
- Create: `frontend/src/api/notification.js`

**Interfaces:**
- Produces: `createNotification(data)`, `updateNotification(id, data)`, `deleteNotification(id)`, `getNotification(id)`, `pageNotification(params)` functions

- [ ] **Step 1: 创建 notification.js API 文件**

```javascript
import request from './request'

// 创建公告
export function createNotification(data) {
  return request({ url: '/notification', method: 'post', data })
}

// 更新公告
export function updateNotification(id, data) {
  return request({ url: `/notification/${id}`, method: 'put', data })
}

// 删除公告
export function deleteNotification(id) {
  return request({ url: `/notification/${id}`, method: 'delete' })
}

// 查询公告详情
export function getNotification(id) {
  return request({ url: `/notification/${id}`, method: 'get' })
}

// 公告分页列表
export function pageNotification(params) {
  return request({ url: '/notification', method: 'get', params })
}
```

- [ ] **Step 2: 提交代码**

```bash
git add frontend/src/api/notification.js
git commit -m "feat(notification): add notification API"
```

---

## Task 5: 创建公告列表页面

**Files:**
- Create: `frontend/src/views/manager/NotificationList.vue`

**Interfaces:**
- Consumes: `pageNotification`, `deleteNotification` from Task 4
- Produces: 公告列表页面，支持搜索、分页、删除操作

- [ ] **Step 1: 创建 NotificationList.vue**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { pageNotification, deleteNotification } from '@/api/notification'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

// 搜索条件
const queryParams = ref({
  title: '',
  type: '',
  targetRole: '',
  page: 1,
  size: 10
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 类型选项
const typeOptions = [
  { label: '系统公告', value: 'SYSTEM' },
  { label: '竞赛公告', value: 'COMPETITION' }
]

// 目标角色选项
const roleOptions = [
  { label: '全员', value: 'ALL' },
  { label: '学生', value: 'STUDENT' },
  { label: '教师', value: 'TEACHER' }
]

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await pageNotification(queryParams.value)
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
    type: '',
    targetRole: '',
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

// 新增公告
const handleCreate = () => {
  router.push('/manager/notification/create')
}

// 编辑公告
const handleEdit = (row) => {
  router.push(`/manager/notification/edit/${row.id}`)
}

// 删除公告
const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该公告吗？', '提示', { type: 'warning' })
  await deleteNotification(row.id)
  ElMessage.success('删除成功')
  fetchData()
}

// 类型标签
const getTypeLabel = (type) => {
  const map = { SYSTEM: '系统公告', COMPETITION: '竞赛公告' }
  return map[type] || '未知'
}

const getTypeType = (type) => {
  const map = { SYSTEM: 'primary', COMPETITION: 'success' }
  return map[type] || 'info'
}

// 目标角色标签
const getRoleLabel = (role) => {
  const map = { ALL: '全员', STUDENT: '学生', TEACHER: '教师' }
  return map[role] || '全员'
}

onMounted(() => fetchData())
</script>

<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" class="search-bar">
      <el-form-item label="公告标题">
        <el-input v-model="queryParams.title" placeholder="请输入公告标题" clearable />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="queryParams.type" placeholder="请选择类型" clearable>
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="目标角色">
        <el-select v-model="queryParams.targetRole" placeholder="请选择目标角色" clearable>
          <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作栏 -->
    <el-row style="margin-bottom: 16px;">
      <el-button type="primary" @click="handleCreate">发布公告</el-button>
    </el-row>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTypeType(row.type)">{{ getTypeLabel(row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="目标角色" width="100">
        <template #default="{ row }">
          {{ getRoleLabel(row.targetRole) }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="180" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

- [ ] **Step 2: 提交代码**

```bash
git add frontend/src/views/manager/NotificationList.vue
git commit -m "feat(notification): add notification list page"
```

---

## Task 6: 创建公告表单页面

**Files:**
- Create: `frontend/src/views/manager/NotificationForm.vue`

**Interfaces:**
- Consumes: `createNotification`, `updateNotification`, `getNotification` from Task 4
- Produces: 公告表单页面，支持创建和编辑模式

- [ ] **Step 1: 创建 NotificationForm.vue**

```vue
<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createNotification, updateNotification, getNotification } from '@/api/notification'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 判断是否为编辑模式
const isEdit = computed(() => !!route.params.id)

// 表单数据
const form = ref({
  title: '',
  content: '',
  type: 'COMPETITION',
  targetRole: 'ALL'
})

// 表单规则
const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 200, message: '公告标题不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择公告类型', trigger: 'change' }
  ]
}

// 类型选项
const typeOptions = [
  { label: '系统公告', value: 'SYSTEM' },
  { label: '竞赛公告', value: 'COMPETITION' }
]

// 目标角色选项
const roleOptions = [
  { label: '全员', value: 'ALL' },
  { label: '学生', value: 'STUDENT' },
  { label: '教师', value: 'TEACHER' }
]

// 加载数据（编辑模式）
const loadData = async () => {
  if (isEdit.value) {
    const data = await getNotification(route.params.id)
    form.value = {
      title: data.title,
      content: data.content,
      type: data.type,
      targetRole: data.targetRole || 'ALL'
    }
  }
}

// 提交表单
const formRef = ref(null)
const submitting = ref(false)

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateNotification(route.params.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createNotification(form.value)
      ElMessage.success('创建成功')
    }
    router.push('/manager/notifications')
  } finally {
    submitting.value = false
  }
}

// 返回列表
const handleBack = () => {
  router.push('/manager/notifications')
}

onMounted(() => loadData())
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑公告' : '发布公告' }}</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px;"
      >
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>

        <el-form-item label="公告类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择公告类型">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="目标角色" prop="targetRole">
          <el-select v-model="form.targetRole" placeholder="请选择目标角色">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '更新' : '发布' }}
          </el-button>
          <el-button @click="handleBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
```

- [ ] **Step 2: 提交代码**

```bash
git add frontend/src/views/manager/NotificationForm.vue
git commit -m "feat(notification): add notification form page"
```

---

## Task 7: 更新路由配置

**Files:**
- Modify: `frontend/src/router/index.js`

**Interfaces:**
- Consumes: `NotificationList.vue` from Task 5
- Consumes: `NotificationForm.vue` from Task 6
- Produces: 公告管理路由配置

- [ ] **Step 1: 添加公告管理路由**

在 `frontend/src/router/index.js` 的 children 数组中，在竞赛负责人路由部分添加：

```javascript
// 竞赛负责人路由
{ path: 'manager', redirect: '/manager/competitions' },
{ path: 'manager/competitions', component: () => import('@/views/manager/CompetitionList.vue') },
{ path: 'manager/competition/create', component: () => import('@/views/manager/CompetitionForm.vue') },
{ path: 'manager/competition/edit/:id', component: () => import('@/views/manager/CompetitionForm.vue') },
{ path: 'manager/registrations', component: () => import('@/views/manager/RegistrationList.vue') },
// 公告管理路由
{ path: 'manager/notifications', component: () => import('@/views/manager/NotificationList.vue') },
{ path: 'manager/notification/create', component: () => import('@/views/manager/NotificationForm.vue') },
{ path: 'manager/notification/edit/:id', component: () => import('@/views/manager/NotificationForm.vue') },
```

- [ ] **Step 2: 提交代码**

```bash
git add frontend/src/router/index.js
git commit -m "feat(notification): add notification routes"
```

---

## Task 8: 更新侧边栏菜单

**Files:**
- Modify: `frontend/src/layouts/MainLayout.vue`

**Interfaces:**
- Produces: 在侧边栏添加公告管理菜单项

- [ ] **Step 1: 添加公告管理菜单项**

在 `frontend/src/layouts/MainLayout.vue` 的 `managerMenuItems` 数组中添加：

```javascript
const managerMenuItems = [
  { index: '/manager/competitions', title: '竞赛管理' },
  { index: '/manager/registrations', title: '报名查看' },
  { index: '/manager/notifications', title: '公告管理' },
]
```

- [ ] **Step 2: 提交代码**

```bash
git add frontend/src/layouts/MainLayout.vue
git commit -m "feat(notification): add notification menu to sidebar"
```

---

## Task 9: 测试和验证

**Files:**
- Test: 后端 API 接口
- Test: 前端页面功能

- [ ] **Step 1: 启动后端服务**

```bash
cd backend
mvn spring-boot:run
```

- [ ] **Step 2: 测试创建公告 API**

```bash
curl -X POST http://localhost:8080/api/notification \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "title": "测试公告",
    "content": "这是一条测试公告",
    "type": "COMPETITION",
    "targetRole": "ALL"
  }'
```

Expected: 返回 `{"code":200,"message":"操作成功","data":1}`

- [ ] **Step 3: 测试查询公告列表 API**

```bash
curl -X GET "http://localhost:8080/api/notification?page=1&size=10" \
  -H "Authorization: Bearer <token>"
```

Expected: 返回分页数据，包含刚创建的公告

- [ ] **Step 4: 测试更新公告 API**

```bash
curl -X PUT http://localhost:8080/api/notification/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "title": "更新后的公告标题",
    "content": "更新后的公告内容",
    "type": "COMPETITION",
    "targetRole": "STUDENT"
  }'
```

Expected: 返回 `{"code":200,"message":"操作成功","data":null}`

- [ ] **Step 5: 测试删除公告 API**

```bash
curl -X DELETE http://localhost:8080/api/notification/1 \
  -H "Authorization: Bearer <token>"
```

Expected: 返回 `{"code":200,"message":"操作成功","data":null}`

- [ ] **Step 6: 启动前端服务**

```bash
cd frontend
npm run dev
```

- [ ] **Step 7: 测试前端页面功能**

1. 访问 http://localhost:5173/manager/notifications
2. 点击"发布公告"按钮，填写表单并提交
3. 在列表页面搜索、编辑、删除公告
4. 验证分页功能

- [ ] **Step 8: 提交最终代码**

```bash
git add .
git commit -m "feat(notification): complete notification management feature"
```

---

## 自检清单

- [ ] 所有 Entity 继承 BaseEntity
- [ ] 所有 Controller 使用 @RequiredArgsConstructor
- [ ] 所有 Service 使用接口 + 实现类分离
- [ ] 所有响应使用 R.ok() / R.fail() 包装
- [ ] 前端 .vue 文件使用 <script setup> 语法
- [ ] 前端请求使用 src/api/request.js 中的 axios 实例
- [ ] 路由配置正确，支持懒加载
- [ ] 侧边栏菜单项已添加
- [ ] API 接口测试通过
- [ ] 前端页面功能正常
