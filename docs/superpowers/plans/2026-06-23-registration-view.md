# 报名查看功能 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现竞赛负责人查看报名情况功能，包括分页查询、条件筛选、导出报名名单

**Architecture:** 后端新建 registration 模块，遵循 5 层架构（Controller → Service → Mapper → Entity → DTO），前端新建 API 接口和报名列表页面，使用 Element Plus 组件库

**Tech Stack:** Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.5, Vue 3.5, Element Plus 2.14, Axios

## Global Constraints

- 所有实体必须继承 `BaseEntity`
- Controller 使用 `@RequiredArgsConstructor` 构造器注入
- Service 使用接口 + 实现类分离
- 前端使用 `<script setup>` 语法
- 前端请求使用 `src/api/request.js` 中的 axios 实例
- 竞赛负责人只能查看自己管理的竞赛报名
- 响应统一使用 `R.ok()` / `R.fail()` 包装

---

## File Structure

### 后端文件（新增）
- `backend/src/main/java/com/competition/module/registration/entity/Registration.java` - 报名实体
- `backend/src/main/java/com/competition/module/registration/dto/RegistrationVO.java` - 报名响应 DTO
- `backend/src/main/java/com/competition/module/registration/dto/RegistrationQueryReq.java` - 查询请求 DTO
- `backend/src/main/java/com/competition/module/registration/mapper/RegistrationMapper.java` - Mapper 接口
- `backend/src/main/java/com/competition/module/registration/service/RegistrationService.java` - Service 接口
- `backend/src/main/java/com/competition/module/registration/service/impl/RegistrationServiceImpl.java` - Service 实现
- `backend/src/main/java/com/competition/module/registration/controller/RegistrationController.java` - Controller

### 前端文件（新增）
- `frontend/src/api/registration.js` - API 接口
- `frontend/src/views/manager/RegistrationList.vue` - 报名列表页面

### 前端文件（修改）
- `frontend/src/router/index.js` - 添加报名查看路由

---

## Task 1: 创建 Registration 实体类

**Files:**
- Create: `backend/src/main/java/com/competition/module/registration/entity/Registration.java`

**Interfaces:**
- Produces: `Registration` 实体类，包含 `competitionId`, `userId`, `status`, `remark` 字段

- [ ] **Step 1: 创建 registration 包目录**

```bash
mkdir -p backend/src/main/java/com/competition/module/registration/entity
mkdir -p backend/src/main/java/com/competition/module/registration/dto
mkdir -p backend/src/main/java/com/competition/module/registration/mapper
mkdir -p backend/src/main/java/com/competition/module/registration/service/impl
mkdir -p backend/src/main/java/com/competition/module/registration/controller
```

- [ ] **Step 2: 创建 Registration.java 实体类**

```java
package com.competition.module.registration.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报名实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("registration")
public class Registration extends BaseEntity {

    /** 竞赛ID(关联competition.id) */
    private Long competitionId;

    /** 报名用户ID(关联sys_user.id) */
    private Long userId;

    /** 状态: 0待审核 1已通过 2已拒绝 3已取消 */
    private Integer status;

    /** 备注 */
    private String remark;
}
```

- [ ] **Step 3: 验证文件创建成功**

```bash
ls -la backend/src/main/java/com/competition/module/registration/entity/
```

Expected: 看到 `Registration.java` 文件

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/competition/module/registration/entity/Registration.java
git commit -m "feat(registration): add Registration entity"
```

---

## Task 2: 创建 Registration DTO 类

**Files:**
- Create: `backend/src/main/java/com/competition/module/registration/dto/RegistrationVO.java`
- Create: `backend/src/main/java/com/competition/module/registration/dto/RegistrationQueryReq.java`

**Interfaces:**
- Produces: `RegistrationVO` 响应 DTO（包含关联查询的学生和竞赛信息）
- Produces: `RegistrationQueryReq` 查询请求 DTO

- [ ] **Step 1: 创建 RegistrationVO.java**

```java
package com.competition.module.registration.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报名详情响应
 */
@Data
public class RegistrationVO {

    private Long id;

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称(关联查询) */
    private String competitionTitle;

    /** 报名用户ID */
    private Long userId;

    /** 学生姓名(关联查询) */
    private String realName;

    /** 学号(关联查询) */
    private String studentNo;

    /** 院系(关联查询) */
    private String dept;

    /** 状态: 0待审核 1已通过 2已拒绝 3已取消 */
    private Integer status;

    /** 状态文本 */
    private String statusText;

    /** 备注 */
    private String remark;

    /** 报名时间 */
    private LocalDateTime createTime;
}
```

- [ ] **Step 2: 创建 RegistrationQueryReq.java**

```java
package com.competition.module.registration.dto;

import lombok.Data;

/**
 * 报名列表查询参数
 */
@Data
public class RegistrationQueryReq {

    /** 竞赛ID(必填，负责人只能看自己管理的竞赛) */
    private Long competitionId;

    /** 审核状态 */
    private Integer status;

    /** 学生姓名(模糊查询) */
    private String studentName;

    /** 页码(默认1) */
    private Integer page = 1;

    /** 每页条数(默认10) */
    private Integer size = 10;
}
```

- [ ] **Step 3: 验证文件创建成功**

```bash
ls -la backend/src/main/java/com/competition/module/registration/dto/
```

Expected: 看到 `RegistrationVO.java` 和 `RegistrationQueryReq.java` 文件

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/competition/module/registration/dto/
git commit -m "feat(registration): add DTO classes"
```

---

## Task 3: 创建 RegistrationMapper

**Files:**
- Create: `backend/src/main/java/com/competition/module/registration/mapper/RegistrationMapper.java`

**Interfaces:**
- Produces: `RegistrationMapper` 继承 `BaseMapper<Registration>`

- [ ] **Step 1: 创建 RegistrationMapper.java**

```java
package com.competition.module.registration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.registration.entity.Registration;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报名 Mapper
 */
@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {
}
```

- [ ] **Step 2: 验证文件创建成功**

```bash
ls -la backend/src/main/java/com/competition/module/registration/mapper/
```

Expected: 看到 `RegistrationMapper.java` 文件

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/registration/mapper/RegistrationMapper.java
git commit -m "feat(registration): add RegistrationMapper"
```

---

## Task 4: 创建 RegistrationService 接口

**Files:**
- Create: `backend/src/main/java/com/competition/module/registration/service/RegistrationService.java`

**Interfaces:**
- Produces: `RegistrationService` 接口，定义 `page()` 和 `exportList()` 方法

- [ ] **Step 1: 创建 RegistrationService.java**

```java
package com.competition.module.registration.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.registration.dto.RegistrationQueryReq;
import com.competition.module.registration.dto.RegistrationVO;
import com.competition.module.registration.entity.Registration;

import java.util.List;

/**
 * 报名 Service
 */
public interface RegistrationService extends IService<Registration> {

    /**
     * 分页查询报名列表(关联用户和竞赛信息)
     * @param req 查询参数
     * @param managerId 当前负责人ID
     * @return 分页结果
     */
    IPage<RegistrationVO> page(RegistrationQueryReq req, Long managerId);

    /**
     * 导出报名名单(返回列表数据)
     * @param competitionId 竞赛ID
     * @param managerId 当前负责人ID
     * @return 报名列表
     */
    List<RegistrationVO> exportList(Long competitionId, Long managerId);
}
```

- [ ] **Step 2: 验证文件创建成功**

```bash
ls -la backend/src/main/java/com/competition/module/registration/service/
```

Expected: 看到 `RegistrationService.java` 文件

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/registration/service/RegistrationService.java
git commit -m "feat(registration): add RegistrationService interface"
```

---

## Task 5: 创建 RegistrationServiceImpl 实现类

**Files:**
- Create: `backend/src/main/java/com/competition/module/registration/service/impl/RegistrationServiceImpl.java`

**Interfaces:**
- Consumes: `RegistrationMapper`, `CompetitionService`, `UserService`
- Produces: `RegistrationServiceImpl` 实现 `RegistrationService`

- [ ] **Step 1: 创建 RegistrationServiceImpl.java**

```java
package com.competition.module.registration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.service.CompetitionService;
import com.competition.module.registration.dto.RegistrationQueryReq;
import com.competition.module.registration.dto.RegistrationVO;
import com.competition.module.registration.entity.Registration;
import com.competition.module.registration.mapper.RegistrationMapper;
import com.competition.module.registration.service.RegistrationService;
import com.competition.module.user.entity.User;
import com.competition.module.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报名 Service 实现
 */
@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl extends ServiceImpl<RegistrationMapper, Registration>
        implements RegistrationService {

    private final CompetitionService competitionService;
    private final UserService userService;

    @Override
    public IPage<RegistrationVO> page(RegistrationQueryReq req, Long managerId) {
        // 校验竞赛是否存在且属于当前负责人
        validateCompetitionManager(req.getCompetitionId(), managerId);

        // 构建查询条件
        Page<Registration> page = new Page<>(req.getPage(), req.getSize());
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getCompetitionId, req.getCompetitionId())
                .eq(req.getStatus() != null, Registration::getStatus, req.getStatus())
                .orderByDesc(Registration::getCreateTime);

        // 分页查询
        IPage<Registration> pageResult = page(page, wrapper);

        // 批量查询关联数据
        List<Long> userIds = pageResult.getRecords().stream()
                .map(Registration::getUserId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        }

        Competition competition = competitionService.getById(req.getCompetitionId());

        // 按学生姓名筛选（内存过滤）
        List<RegistrationVO> voList = pageResult.getRecords().stream()
                .map(reg -> {
                    User user = userMap.get(reg.getUserId());
                    if (user == null) return null;
                    // 学生姓名筛选
                    if (StringUtils.hasText(req.getStudentName())
                            && !user.getRealName().contains(req.getStudentName())) {
                        return null;
                    }
                    return toVO(reg, user, competition);
                })
                .filter(vo -> vo != null)
                .collect(Collectors.toList());

        // 构建返回分页
        Page<RegistrationVO> voPage = new Page<>(
                pageResult.getCurrent(),
                pageResult.getSize(),
                StringUtils.hasText(req.getStudentName()) ? voList.size() : pageResult.getTotal()
        );
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<RegistrationVO> exportList(Long competitionId, Long managerId) {
        // 校验竞赛是否存在且属于当前负责人
        validateCompetitionManager(competitionId, managerId);

        // 查询所有报名记录
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getCompetitionId, competitionId)
                .orderByAsc(Registration::getCreateTime);

        List<Registration> registrations = list(wrapper);

        // 批量查询用户信息
        List<Long> userIds = registrations.stream()
                .map(Registration::getUserId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        }

        Competition competition = competitionService.getById(competitionId);

        // 转换为 VO
        return registrations.stream()
                .map(reg -> {
                    User user = userMap.get(reg.getUserId());
                    return user != null ? toVO(reg, user, competition) : null;
                })
                .filter(vo -> vo != null)
                .collect(Collectors.toList());
    }

    /**
     * 校验竞赛是否属于当前负责人
     */
    private void validateCompetitionManager(Long competitionId, Long managerId) {
        if (competitionId == null) {
            throw new BusinessException("竞赛ID不能为空");
        }
        Competition competition = competitionService.getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }
        if (!competition.getManagerId().equals(managerId)) {
            throw new BusinessException("无权查看该竞赛的报名信息");
        }
    }

    /**
     * Entity 转 VO
     */
    private RegistrationVO toVO(Registration registration, User user, Competition competition) {
        RegistrationVO vo = new RegistrationVO();
        vo.setId(registration.getId());
        vo.setCompetitionId(registration.getCompetitionId());
        vo.setCompetitionTitle(competition.getTitle());
        vo.setUserId(registration.getUserId());
        vo.setRealName(user.getRealName());
        vo.setStudentNo(user.getStudentNo());
        vo.setDept(user.getDept());
        vo.setStatus(registration.getStatus());
        vo.setStatusText(getStatusText(registration.getStatus()));
        vo.setRemark(registration.getRemark());
        vo.setCreateTime(registration.getCreateTime());
        return vo;
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            case 3: return "已取消";
            default: return "未知";
        }
    }
}
```

- [ ] **Step 2: 验证文件创建成功**

```bash
ls -la backend/src/main/java/com/competition/module/registration/service/impl/
```

Expected: 看到 `RegistrationServiceImpl.java` 文件

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/registration/service/impl/RegistrationServiceImpl.java
git commit -m "feat(registration): add RegistrationServiceImpl"
```

---

## Task 6: 创建 RegistrationController

**Files:**
- Create: `backend/src/main/java/com/competition/module/registration/controller/RegistrationController.java`

**Interfaces:**
- Consumes: `RegistrationService`
- Produces: REST API endpoints for registration operations

- [ ] **Step 1: 创建 RegistrationController.java**

```java
package com.competition.module.registration.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.registration.dto.RegistrationQueryReq;
import com.competition.module.registration.dto.RegistrationVO;
import com.competition.module.registration.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报名控制器
 */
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

- [ ] **Step 2: 验证文件创建成功**

```bash
ls -la backend/src/main/java/com/competition/module/registration/controller/
```

Expected: 看到 `RegistrationController.java` 文件

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/registration/controller/RegistrationController.java
git commit -m "feat(registration): add RegistrationController"
```

---

## Task 7: 创建前端 API 接口文件

**Files:**
- Create: `frontend/src/api/registration.js`

**Interfaces:**
- Produces: `pageRegistration()`, `exportRegistration()` API 函数

- [ ] **Step 1: 创建 registration.js API 文件**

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

- [ ] **Step 2: 验证文件创建成功**

```bash
ls -la frontend/src/api/
```

Expected: 看到 `registration.js` 文件

- [ ] **Step 3: Commit**

```bash
git add frontend/src/api/registration.js
git commit -m "feat(registration): add registration API"
```

---

## Task 8: 创建报名列表页面

**Files:**
- Create: `frontend/src/views/manager/RegistrationList.vue`

**Interfaces:**
- Consumes: `pageRegistration()`, `exportRegistration()`, `pageCompetition()` API
- Produces: 报名列表页面组件

- [ ] **Step 1: 创建 RegistrationList.vue**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { pageRegistration, exportRegistration } from '@/api/registration'
import { pageCompetition } from '@/api/competition'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'

// 搜索条件
const queryParams = ref({
  competitionId: null,
  status: null,
  studentName: '',
  page: 1,
  size: 10
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 竞赛列表（负责人管理的）
const competitionList = ref([])

// 状态选项
const statusOptions = [
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已拒绝', value: 2 },
  { label: '已取消', value: 3 }
]

// 获取竞赛列表
const fetchCompetitions = async () => {
  try {
    const res = await pageCompetition({ page: 1, size: 100 })
    competitionList.value = res.records || []
  } catch (error) {
    console.error('获取竞赛列表失败', error)
  }
}

// 获取报名列表数据
const fetchData = async () => {
  if (!queryParams.value.competitionId) {
    ElMessage.warning('请先选择竞赛')
    return
  }
  loading.value = true
  try {
    const res = await pageRegistration(queryParams.value)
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
    competitionId: queryParams.value.competitionId,
    status: null,
    studentName: '',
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

// 导出报名名单
const handleExport = async () => {
  if (!queryParams.value.competitionId) {
    ElMessage.warning('请先选择竞赛')
    return
  }
  try {
    const data = await exportRegistration(queryParams.value.competitionId)
    // 简单的 CSV 导出
    const headers = ['姓名', '学号', '院系', '状态', '报名时间', '备注']
    const rows = data.map(item => [
      item.realName,
      item.studentNo,
      item.dept,
      item.statusText,
      item.createTime?.replace('T', ' ').substring(0, 19),
      item.remark || ''
    ])

    let csvContent = '﻿' // BOM for Chinese characters
    csvContent += headers.join(',') + '\n'
    rows.forEach(row => {
      csvContent += row.map(cell => `"${cell}"`).join(',') + '\n'
    })

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = `报名名单_${new Date().toISOString().substring(0, 10)}.csv`
    link.click()
    URL.revokeObjectURL(link.href)

    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 状态标签样式
const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger', 3: 'warning' }
  return map[status] || 'info'
}

onMounted(() => {
  fetchCompetitions()
})
</script>

<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" class="search-bar">
      <el-form-item label="选择竞赛">
        <el-select
          v-model="queryParams.competitionId"
          placeholder="请选择竞赛"
          filterable
          style="width: 300px;"
          @change="handleSearch"
        >
          <el-option
            v-for="item in competitionList"
            :key="item.id"
            :label="item.title"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="学生姓名">
        <el-input
          v-model="queryParams.studentName"
          placeholder="请输入学生姓名"
          clearable
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button
          type="success"
          :icon="Download"
          @click="handleExport"
        >
          导出名单
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 统计信息 -->
    <el-row :gutter="20" style="margin-bottom: 16px;">
      <el-col :span="6">
        <el-statistic title="总报名数" :value="total" />
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="competitionTitle" label="竞赛名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="realName" label="学生姓名" width="100" />
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="dept" label="院系" width="150" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="报名时间" width="180">
        <template #default="{ row }">
          {{ row.createTime?.replace('T', ' ').substring(0, 19) }}
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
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

.el-statistic {
  padding: 16px;
  background: #fff;
  border-radius: 4px;
}
</style>
```

- [ ] **Step 2: 验证文件创建成功**

```bash
ls -la frontend/src/views/manager/
```

Expected: 看到 `RegistrationList.vue` 文件

- [ ] **Step 3: Commit**

```bash
git add frontend/src/views/manager/RegistrationList.vue
git commit -m "feat(registration): add RegistrationList page"
```

---

## Task 9: 更新路由配置

**Files:**
- Modify: `frontend/src/router/index.js`

**Interfaces:**
- Adds route for RegistrationList component

- [ ] **Step 1: 读取当前路由文件**

```bash
cat frontend/src/router/index.js
```

- [ ] **Step 2: 添加报名查看路由**

在竞赛负责人路由区域添加：

```javascript
{ path: 'manager/registrations', component: () => import('@/views/manager/RegistrationList.vue') },
```

完整路由配置应为：

```javascript
// 竞赛负责人路由
{ path: 'manager/competitions', component: () => import('@/views/manager/CompetitionList.vue') },
{ path: 'manager/competition/create', component: () => import('@/views/manager/CompetitionForm.vue') },
{ path: 'manager/competition/edit/:id', component: () => import('@/views/manager/CompetitionForm.vue') },
{ path: 'manager/registrations', component: () => import('@/views/manager/RegistrationList.vue') },
```

- [ ] **Step 3: 验证路由配置正确**

```bash
cat frontend/src/router/index.js | grep -A 5 "竞赛负责人路由"
```

Expected: 看到新增的 `manager/registrations` 路由

- [ ] **Step 4: Commit**

```bash
git add frontend/src/router/index.js
git commit -m "feat(registration): add registration route"
```

---

## Task 10: 验证后端编译

**Files:**
- Test: 后端项目编译

- [ ] **Step 1: 进入后端目录**

```bash
cd backend
```

- [ ] **Step 2: 编译后端项目**

```bash
./mvnw compile
```

Expected: BUILD SUCCESS

- [ ] **Step 3: 如果编译失败，检查错误并修复**

常见问题：
- UserService 是否有 `listByIds` 方法
- 包导入是否正确

- [ ] **Step 4: Commit（如有修复）**

```bash
git add -A
git commit -m "fix(registration): fix compilation errors"
```

---

## Task 11: 验证前端编译

**Files:**
- Test: 前端项目编译

- [ ] **Step 1: 进入前端目录**

```bash
cd frontend
```

- [ ] **Step 2: 安装依赖（如需要）**

```bash
npm install
```

- [ ] **Step 3: 编译前端项目**

```bash
npm run build
```

Expected: 编译成功，无错误

- [ ] **Step 4: 如果编译失败，检查错误并修复**

- [ ] **Step 5: Commit（如有修复）**

```bash
git add -A
git commit -m "fix(registration): fix frontend compilation errors"
```

---

## Self-Review Checklist

**1. Spec coverage:**
- ✅ 查看报名情况 - Task 5 (RegistrationServiceImpl.page)
- ✅ 查看报名学生 - Task 8 (RegistrationList.vue 显示学生信息)
- ✅ 查看审核状态 - Task 8 (状态标签显示)
- ✅ 条件筛选 - Task 8 (搜索栏：竞赛、状态、学生姓名)
- ✅ 导出报名名单 - Task 5 & 8 (exportList + CSV 导出)

**2. Placeholder scan:**
- ✅ 无 TBD/TODO
- ✅ 无 "implement later"
- ✅ 所有代码完整

**3. Type consistency:**
- ✅ RegistrationVO 字段一致
- ✅ RegistrationQueryReq 字段一致
- ✅ API 函数名一致

---

## Execution Handoff

Plan complete and saved to `docs/superpowers/plans/2026-06-23-registration-view.md`. Two execution options:

**1. Subagent-Driven (recommended)** - I dispatch a fresh subagent per task, review between tasks, fast iteration

**2. Inline Execution** - Execute tasks in this session using executing-plans, batch execution with checkpoints

Which approach?
