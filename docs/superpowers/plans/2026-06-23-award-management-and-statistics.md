# 获奖管理 & 数据统计 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为竞赛负责人模块新增「获奖管理」和「数据统计」两大功能，复用已有 score 表的 award 字段，新建 statistics 模块提供数据聚合接口。

**Architecture:**
- 获奖管理复用 `score` 表（已有 `award` 字段），在 score 模块新增发布获奖名单和导出获奖名单的接口
- 数据统计新建 `statistics` 模块，提供竞赛数量、报名人数、审核通过率、获奖情况、热门竞赛排行等聚合查询接口
- 前端新增 `AwardList.vue` 和 `Statistics.vue` 两个页面

**Tech Stack:** Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.5, MySQL 8.x, Vue 3.5, Element Plus 2.14

## Global Constraints

- 遵循 CLAUDE.md 所有规范，不修改 `common/` 目录
- 不修改 `request.js`, `auth.js`, `MainLayout.vue`, `router/index.js` 基础架构（仅追加路由和菜单项）
- 不引入新框架或第三方依赖
- Entity 继承 `BaseEntity`，使用 `@Data` + `@EqualsAndHashCode(callSuper = true)` + `@TableName`
- Controller 使用 `@RestController` + `@RequiredArgsConstructor`，写操作 `@RequireRole("COMPETITION_MANAGER")`，读操作 `@RequireLogin`
- 分页使用 `IPage<T>` 格式，响应使用 `R<T>` 统一封装
- 数据库字段下划线命名，自动填充 `createTime`/`updateTime`
- 前端使用 `<script setup>` + Composition API + Element Plus

---

## Part 1: 获奖管理

### Task 1: 后端 — 新增发布获奖名单接口

**Files:**
- Modify: `backend/src/main/java/com/competition/module/score/service/ScoreService.java`
- Modify: `backend/src/main/java/com/competition/module/score/service/impl/ScoreServiceImpl.java`
- Modify: `backend/src/main/java/com/competition/module/score/controller/ScoreController.java`

**Interfaces:**
- Produces: `void publishAwards(Long competitionId, Long managerId)` — 发布获奖名单，向获奖学生发送通知

- [ ] **Step 1: 在 ScoreService 接口添加 publishAwards 方法**

```java
// 在 ScoreService.java 末尾添加

/**
 * 发布获奖名单（向获奖学生发送通知）
 * @param competitionId 竞赛ID
 * @param managerId 当前负责人ID（用于权限校验）
 */
void publishAwards(Long competitionId, Long managerId);
```

- [ ] **Step 2: 在 ScoreServiceImpl 实现 publishAwards 方法**

需要注入 `NotificationMapper`（复用 notification 模块的 Mapper）。在 `ScoreServiceImpl` 中添加：

```java
// 在 ScoreServiceImpl 中添加依赖注入
private final NotificationMapper notificationMapper;

// 添加方法实现
@Override
@Transactional(rollbackFor = Exception.class)
public void publishAwards(Long competitionId, Long managerId) {
    // 验证竞赛存在
    Competition competition = competitionMapper.selectById(competitionId);
    if (competition == null) {
        throw new BusinessException("竞赛不存在");
    }

    // 验证竞赛归属权
    if (!competition.getManagerId().equals(managerId)) {
        throw new BusinessException("无权发布该竞赛获奖名单");
    }

    // 查询该竞赛有获奖的成绩记录
    List<Score> awardedScores = lambdaQuery()
            .eq(Score::getCompetitionId, competitionId)
            .isNotNull(Score::getAward)
            .ne(Score::getAward, "")
            .list();

    if (awardedScores.isEmpty()) {
        throw new BusinessException("该竞赛暂无获奖数据，无法发布");
    }

    // 向每位获奖学生发送通知
    for (Score score : awardedScores) {
        Notification notification = new Notification();
        notification.setTitle("获奖通知 - " + competition.getTitle());
        notification.setContent("恭喜您在「" + competition.getTitle() + "」中获得「" + score.getAward() + "」，排名：" + score.getRanking());
        notification.setType("COMPETITION");
        notification.setTargetUserId(score.getUserId());
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }
}
```

需要在文件顶部添加 import：
```java
import com.competition.module.notification.entity.Notification;
import com.competition.module.notification.mapper.NotificationMapper;
```

- [ ] **Step 3: 在 ScoreController 添加 publishAwards 接口**

```java
// 在 ScoreController.java 中添加

/**
 * 发布获奖名单
 */
@PutMapping("/publish-awards/{competitionId}")
@RequireRole("COMPETITION_MANAGER")
public R<Void> publishAwards(@PathVariable Long competitionId,
                             HttpServletRequest request) {
    Long managerId = (Long) request.getAttribute("userId");
    scoreService.publishAwards(competitionId, managerId);
    return R.ok();
}
```

- [ ] **Step 4: 编译验证**

Run: `cd backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/
git commit -m "feat(score): add publish awards API"
```

---

### Task 2: 前端 — 获奖管理 API 接口

**Files:**
- Modify: `frontend/src/api/score.js`

**Interfaces:**
- Produces: `publishAwards(competitionId)` — 发布获奖名单

- [ ] **Step 1: 在 score.js 添加发布获奖名单接口**

```javascript
// 在 frontend/src/api/score.js 末尾添加

// 发布获奖名单
export function publishAwards(competitionId) {
  return request({ url: `/score/publish-awards/${competitionId}`, method: 'put' })
}
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/api/score.js
git commit -m "feat(score): add publish awards API call"
```

---

### Task 3: 前端 — 获奖管理列表页面

**Files:**
- Create: `frontend/src/views/manager/AwardList.vue`

**Interfaces:**
- Consumes: `pageScore(params)`, `publishAwards(competitionId)` from `@/api/score`
- Consumes: `pageCompetition(params)` from `@/api/competition`
- Consumes: `awardOptions` from `@/constants/score`

- [ ] **Step 1: 创建 AwardList.vue 页面**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { pageScore, publishAwards } from '@/api/score'
import { pageCompetition } from '@/api/competition'
import { awardOptions } from '@/constants/score'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TrophyBase } from '@element-plus/icons-vue'

// 搜索条件
const queryParams = ref({
  competitionId: null,
  studentName: '',
  award: '',
  page: 1,
  size: 10
})

// 表格数据
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// 竞赛列表
const competitionList = ref([])

// 获取竞赛列表
const fetchCompetitions = async () => {
  try {
    const res = await pageCompetition({ page: 1, size: 100 })
    competitionList.value = res.records || []
  } catch (error) {
    console.error('获取竞赛列表失败', error)
  }
}

// 获取获奖列表数据（只查有 award 的记录）
const fetchData = async () => {
  loading.value = true
  try {
    const res = await pageScore(queryParams.value)
    // 过滤出有获奖等级的记录
    tableData.value = (res.records || []).filter(item => item.award)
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
    competitionId: null,
    studentName: '',
    award: '',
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

// 发布获奖名单
const handlePublishAwards = async () => {
  if (!queryParams.value.competitionId) {
    ElMessage.warning('请先选择竞赛')
    return
  }
  try {
    await ElMessageBox.confirm('确定要发布该竞赛的获奖名单吗？发布后将通知所有获奖学生。', '提示', { type: 'warning' })
    await publishAwards(queryParams.value.competitionId)
    ElMessage.success('获奖名单发布成功')
  } catch {
    // user cancelled or API error
  }
}

onMounted(() => {
  fetchCompetitions()
  fetchData()
})
</script>

<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" class="search-bar">
      <el-form-item label="选择竞赛">
        <el-select
          v-model="queryParams.competitionId"
          placeholder="全部竞赛"
          filterable
          clearable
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
      <el-form-item label="学生姓名">
        <el-input
          v-model="queryParams.studentName"
          placeholder="请输入学生姓名"
          clearable
        />
      </el-form-item>
      <el-form-item label="获奖等级">
        <el-select v-model="queryParams.award" placeholder="请选择" clearable>
          <el-option
            v-for="item in awardOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作栏 -->
    <el-row style="margin-bottom: 16px;">
      <el-button type="warning" :icon="TrophyBase" @click="handlePublishAwards">发布获奖名单</el-button>
    </el-row>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="competitionTitle" label="竞赛名称" min-width="150" show-overflow-tooltip />
      <el-table-column prop="realName" label="学生姓名" width="100" />
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="dept" label="院系" width="120" show-overflow-tooltip />
      <el-table-column prop="scoreValue" label="成绩" width="100" />
      <el-table-column prop="ranking" label="排名" width="80" />
      <el-table-column prop="award" label="获奖等级" width="120">
        <template #default="{ row }">
          <el-tag type="success">{{ row.award }}</el-tag>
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

- [ ] **Step 2: Commit**

```bash
git add frontend/src/views/manager/AwardList.vue
git commit -m "feat(manager): add award management list page"
```

---

### Task 4: 前端 — 路由 & 侧边栏集成（获奖管理）

**Files:**
- Modify: `frontend/src/router/index.js`
- Modify: `frontend/src/layouts/MainLayout.vue`

**Interfaces:**
- Route: `/manager/awards` → `AwardList.vue`

- [ ] **Step 1: 在 router/index.js 添加获奖管理路由**

在 `children` 数组中，成绩管理路由后面添加：

```javascript
// 获奖管理路由
{ path: 'manager/awards', component: () => import('@/views/manager/AwardList.vue') },
```

- [ ] **Step 2: 在 MainLayout.vue 侧边栏添加获奖管理菜单项**

在 `</el-sub-menu>` 之前，成绩管理菜单项后面添加：

```html
<el-menu-item index="/manager/awards">
  <el-icon><TrophyBase /></el-icon>
  <span>获奖管理</span>
</el-menu-item>
```

同时在 import 中添加图标：
```javascript
import { Trophy, List, Bell, Medal, TrophyBase, DataLine } from '@element-plus/icons-vue'
```

- [ ] **Step 3: 验证前端编译**

Run: `cd frontend && npm run build`
Expected: Build successful

- [ ] **Step 4: Commit**

```bash
git add frontend/src/router/index.js frontend/src/layouts/MainLayout.vue
git commit -m "feat(manager): add award management route and menu"
```

---

## Part 2: 数据统计

### Task 5: 后端 — 数据统计模块 Entity & Mapper

**Files:**
- Create: `backend/src/main/java/com/competition/module/statistics/entity/Statistics.java` (不需要，统计数据是聚合结果，不对应表)
- Create: `backend/src/main/java/com/competition/module/statistics/dto/CompetitionStatsVO.java`
- Create: `backend/src/main/java/com/competition/module/statistics/dto/AwardStatsVO.java`
- Create: `backend/src/main/java/com/competition/module/statistics/dto/PopularCompetitionVO.java`

**Interfaces:**
- Produces: 3 个 VO 类，用于统计数据响应

- [ ] **Step 1: 创建 CompetitionStatsVO.java**

```java
package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 竞赛统计数据 VO
 */
@Data
public class CompetitionStatsVO {

    /** 竞赛总数 */
    private Long competitionCount;

    /** 报名总人数 */
    private Long registrationCount;

    /** 审核通过人数 */
    private Long approvedCount;

    /** 审核通过率(百分比) */
    private Double approvalRate;

    /** 获奖总人数 */
    private Long awardCount;

    /** 获奖率(百分比) */
    private Double awardRate;
}
```

- [ ] **Step 2: 创建 AwardStatsVO.java**

```java
package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 获奖统计 VO（按奖项分组）
 */
@Data
public class AwardStatsVO {

    /** 获奖等级 */
    private String award;

    /** 获奖人数 */
    private Long count;
}
```

- [ ] **Step 3: 创建 PopularCompetitionVO.java**

```java
package com.competition.module.statistics.dto;

import lombok.Data;

/**
 * 热门竞赛排行 VO
 */
@Data
public class PopularCompetitionVO {

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称 */
    private String title;

    /** 竞赛类别 */
    private String category;

    /** 竞赛级别 */
    private String level;

    /** 报名人数 */
    private Long registrationCount;

    /** 获奖人数 */
    private Long awardCount;
}
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/java/com/competition/module/statistics/dto/
git commit -m "feat(statistics): add statistics DTO classes"
```

---

### Task 6: 后端 — 数据统计 Service & Controller

**Files:**
- Create: `backend/src/main/java/com/competition/module/statistics/service/StatisticsService.java`
- Create: `backend/src/main/java/com/competition/module/statistics/service/impl/StatisticsServiceImpl.java`
- Create: `backend/src/main/java/com/competition/module/statistics/controller/StatisticsController.java`

**Interfaces:**
- Consumes: `CompetitionMapper`, `RegistrationMapper`, `ScoreMapper` (复用已有 Mapper)
- Produces: `StatisticsService.getOverview(managerId)`, `getAwardStats(managerId)`, `getPopularCompetitions(managerId, limit)`

- [ ] **Step 1: 创建 StatisticsService 接口**

```java
package com.competition.module.statistics.service;

import com.competition.module.statistics.dto.AwardStatsVO;
import com.competition.module.statistics.dto.CompetitionStatsVO;
import com.competition.module.statistics.dto.PopularCompetitionVO;

import java.util.List;

/**
 * 数据统计 Service 接口
 */
public interface StatisticsService {

    /**
     * 获取竞赛概览统计（负责人维度）
     * @param managerId 负责人ID
     * @return 统计概览
     */
    CompetitionStatsVO getOverview(Long managerId);

    /**
     * 获取获奖统计（按奖项分组）
     * @param managerId 负责人ID
     * @return 获奖统计列表
     */
    List<AwardStatsVO> getAwardStats(Long managerId);

    /**
     * 获取热门竞赛排行（按报名人数排序）
     * @param managerId 负责人ID
     * @param limit 返回条数
     * @return 热门竞赛列表
     */
    List<PopularCompetitionVO> getPopularCompetitions(Long managerId, Integer limit);
}
```

- [ ] **Step 2: 创建 StatisticsServiceImpl 实现**

```java
package com.competition.module.statistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
import com.competition.module.registration.entity.Registration;
import com.competition.module.registration.mapper.RegistrationMapper;
import com.competition.module.score.entity.Score;
import com.competition.module.score.mapper.ScoreMapper;
import com.competition.module.statistics.dto.AwardStatsVO;
import com.competition.module.statistics.dto.CompetitionStatsVO;
import com.competition.module.statistics.dto.PopularCompetitionVO;
import com.competition.module.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据统计 Service 实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final CompetitionMapper competitionMapper;
    private final RegistrationMapper registrationMapper;
    private final ScoreMapper scoreMapper;

    @Override
    public CompetitionStatsVO getOverview(Long managerId) {
        CompetitionStatsVO vo = new CompetitionStatsVO();

        // 查询负责人管理的竞赛ID列表
        List<Long> competitionIds = getCompetitionIds(managerId);

        // 竞赛总数
        vo.setCompetitionCount((long) competitionIds.size());

        if (competitionIds.isEmpty()) {
            vo.setRegistrationCount(0L);
            vo.setApprovedCount(0L);
            vo.setApprovalRate(0.0);
            vo.setAwardCount(0L);
            vo.setAwardRate(0.0);
            return vo;
        }

        // 报名总人数
        Long registrationCount = registrationMapper.selectCount(
                new LambdaQueryWrapper<Registration>()
                        .in(Registration::getCompetitionId, competitionIds)
        );
        vo.setRegistrationCount(registrationCount);

        // 审核通过人数
        Long approvedCount = registrationMapper.selectCount(
                new LambdaQueryWrapper<Registration>()
                        .in(Registration::getCompetitionId, competitionIds)
                        .eq(Registration::getStatus, 1)
        );
        vo.setApprovedCount(approvedCount);

        // 审核通过率
        vo.setApprovalRate(registrationCount > 0
                ? Math.round(approvedCount * 1000.0 / registrationCount) / 10.0
                : 0.0);

        // 获奖总人数（有 award 字段且非空的记录）
        Long awardCount = scoreMapper.selectCount(
                new LambdaQueryWrapper<Score>()
                        .in(Score::getCompetitionId, competitionIds)
                        .isNotNull(Score::getAward)
                        .ne(Score::getAward, "")
        );
        vo.setAwardCount(awardCount);

        // 获奖率（获奖人数 / 审核通过人数）
        vo.setAwardRate(approvedCount > 0
                ? Math.round(awardCount * 1000.0 / approvedCount) / 10.0
                : 0.0);

        return vo;
    }

    @Override
    public List<AwardStatsVO> getAwardStats(Long managerId) {
        List<Long> competitionIds = getCompetitionIds(managerId);
        if (competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询有获奖的成绩记录，按 award 分组统计
        List<Score> scores = scoreMapper.selectList(
                new LambdaQueryWrapper<Score>()
                        .in(Score::getCompetitionId, competitionIds)
                        .isNotNull(Score::getAward)
                        .ne(Score::getAward, "")
        );

        // 按 award 分组计数
        return scores.stream()
                .collect(java.util.stream.Collectors.groupingBy(Score::getAward, java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    AwardStatsVO vo = new AwardStatsVO();
                    vo.setAward(entry.getKey());
                    vo.setCount(entry.getValue());
                    return vo;
                })
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .toList();
    }

    @Override
    public List<PopularCompetitionVO> getPopularCompetitions(Long managerId, Integer limit) {
        List<Long> competitionIds = getCompetitionIds(managerId);
        if (competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询负责人管理的竞赛
        List<Competition> competitions = competitionMapper.selectBatchIds(competitionIds);

        // 构建热门竞赛列表
        List<PopularCompetitionVO> result = new ArrayList<>();
        for (Competition comp : competitions) {
            PopularCompetitionVO vo = new PopularCompetitionVO();
            vo.setCompetitionId(comp.getId());
            vo.setTitle(comp.getTitle());
            vo.setCategory(comp.getCategory());
            vo.setLevel(comp.getLevel());

            // 报名人数
            Long regCount = registrationMapper.selectCount(
                    new LambdaQueryWrapper<Registration>()
                            .eq(Registration::getCompetitionId, comp.getId())
            );
            vo.setRegistrationCount(regCount);

            // 获奖人数
            Long awardCount = scoreMapper.selectCount(
                    new LambdaQueryWrapper<Score>()
                            .eq(Score::getCompetitionId, comp.getId())
                            .isNotNull(Score::getAward)
                            .ne(Score::getAward, "")
            );
            vo.setAwardCount(awardCount);

            result.add(vo);
        }

        // 按报名人数降序排序
        result.sort((a, b) -> Long.compare(b.getRegistrationCount(), a.getRegistrationCount()));

        // 限制返回条数
        if (limit != null && limit > 0 && result.size() > limit) {
            return result.subList(0, limit);
        }
        return result;
    }

    /**
     * 查询负责人管理的竞赛ID列表
     */
    private List<Long> getCompetitionIds(Long managerId) {
        return competitionMapper.selectList(
                new LambdaQueryWrapper<Competition>().eq(Competition::getManagerId, managerId)
        ).stream().map(Competition::getId).toList();
    }
}
```

- [ ] **Step 3: 创建 StatisticsController**

```java
package com.competition.module.statistics.controller;

import com.competition.common.annotation.RequireLogin;
import com.competition.common.result.R;
import com.competition.module.statistics.dto.AwardStatsVO;
import com.competition.module.statistics.dto.CompetitionStatsVO;
import com.competition.module.statistics.dto.PopularCompetitionVO;
import com.competition.module.statistics.service.StatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据统计 Controller
 */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取竞赛概览统计
     */
    @GetMapping("/overview")
    @RequireLogin
    public R<CompetitionStatsVO> getOverview(HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getOverview(managerId));
    }

    /**
     * 获取获奖统计
     */
    @GetMapping("/awards")
    @RequireLogin
    public R<List<AwardStatsVO>> getAwardStats(HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getAwardStats(managerId));
    }

    /**
     * 获取热门竞赛排行
     */
    @GetMapping("/popular")
    @RequireLogin
    public R<List<PopularCompetitionVO>> getPopularCompetitions(
            @RequestParam(defaultValue = "10") Integer limit,
            HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(statisticsService.getPopularCompetitions(managerId, limit));
    }
}
```

- [ ] **Step 4: 编译验证**

Run: `cd backend && mvn compile`
Expected: BUILD SUCCESS

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/competition/module/statistics/
git commit -m "feat(statistics): add statistics service and controller"
```

---

### Task 7: 前端 — 数据统计 API 接口

**Files:**
- Create: `frontend/src/api/statistics.js`

**Interfaces:**
- Produces: `getStatisticsOverview()`, `getAwardStatistics()`, `getPopularCompetitions(limit)`

- [ ] **Step 1: 创建 statistics.js API 文件**

```javascript
import request from './request'

// 获取竞赛概览统计
export function getStatisticsOverview() {
  return request({ url: '/statistics/overview', method: 'get' })
}

// 获取获奖统计
export function getAwardStatistics() {
  return request({ url: '/statistics/awards', method: 'get' })
}

// 获取热门竞赛排行
export function getPopularCompetitions(params) {
  return request({ url: '/statistics/popular', method: 'get', params })
}
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/api/statistics.js
git commit -m "feat(statistics): add statistics API calls"
```

---

### Task 8: 前端 — 数据统计页面

**Files:**
- Create: `frontend/src/views/manager/Statistics.vue`

**Interfaces:**
- Consumes: `getStatisticsOverview()`, `getAwardStatistics()`, `getPopularCompetitions(limit)` from `@/api/statistics`

- [ ] **Step 1: 创建 Statistics.vue 页面**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { getStatisticsOverview, getAwardStatistics, getPopularCompetitions } from '@/api/statistics'
import { DataLine, Trophy, User, TrendCharts } from '@element-plus/icons-vue'

// 概览数据
const overview = ref({
  competitionCount: 0,
  registrationCount: 0,
  approvedCount: 0,
  approvalRate: 0,
  awardCount: 0,
  awardRate: 0
})

// 获奖统计
const awardStats = ref([])

// 热门竞赛排行
const popularCompetitions = ref([])

const loading = ref(false)

// 加载概览数据
const fetchOverview = async () => {
  try {
    const res = await getStatisticsOverview()
    overview.value = res
  } catch (error) {
    console.error('获取概览数据失败', error)
  }
}

// 加载获奖统计
const fetchAwardStats = async () => {
  try {
    const res = await getAwardStatistics()
    awardStats.value = res || []
  } catch (error) {
    console.error('获取获奖统计失败', error)
  }
}

// 加载热门竞赛排行
const fetchPopularCompetitions = async () => {
  try {
    const res = await getPopularCompetitions({ limit: 10 })
    popularCompetitions.value = res || []
  } catch (error) {
    console.error('获取热门竞赛排行失败', error)
  }
}

// 加载所有数据
const fetchAll = async () => {
  loading.value = true
  try {
    await Promise.all([
      fetchOverview(),
      fetchAwardStats(),
      fetchPopularCompetitions()
    ])
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAll()
})
</script>

<template>
  <div class="page-container" v-loading="loading">
    <!-- 概览卡片 -->
    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon :size="28"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.competitionCount }}</div>
              <div class="stat-label">竞赛总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.registrationCount }}</div>
              <div class="stat-label">报名总人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.approvalRate }}%</div>
              <div class="stat-label">审核通过率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon :size="28"><Trophy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.awardCount }}</div>
              <div class="stat-label">获奖总人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 获奖统计 -->
      <el-col :span="10">
        <el-card>
          <template #header>
            <span>获奖情况统计</span>
          </template>
          <div v-if="awardStats.length === 0" style="text-align: center; color: #999; padding: 40px 0;">
            暂无获奖数据
          </div>
          <div v-else>
            <div
              v-for="item in awardStats"
              :key="item.award"
              class="award-item"
            >
              <div class="award-label">{{ item.award }}</div>
              <el-progress
                :percentage="overview.awardCount > 0 ? Math.round(item.count * 100 / overview.awardCount) : 0"
                :stroke-width="20"
                :text-inside="true"
                style="flex: 1; margin: 0 16px;"
              />
              <div class="award-count">{{ item.count }} 人</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 热门竞赛排行 -->
      <el-col :span="14">
        <el-card>
          <template #header>
            <span>热门竞赛排行（按报名人数）</span>
          </template>
          <el-table :data="popularCompetitions" border stripe>
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="title" label="竞赛名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="category" label="类别" width="100" />
            <el-table-column prop="level" label="级别" width="80" />
            <el-table-column prop="registrationCount" label="报名人数" width="100" sortable />
            <el-table-column prop="awardCount" label="获奖人数" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.award-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.award-item:last-child {
  border-bottom: none;
}

.award-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.award-count {
  width: 60px;
  text-align: right;
  font-size: 14px;
  color: #409eff;
  font-weight: bold;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/views/manager/Statistics.vue
git commit -m "feat(manager): add statistics dashboard page"
```

---

### Task 9: 前端 — 路由 & 侧边栏集成（数据统计）

**Files:**
- Modify: `frontend/src/router/index.js`
- Modify: `frontend/src/layouts/MainLayout.vue`

**Interfaces:**
- Route: `/manager/statistics` → `Statistics.vue`

- [ ] **Step 1: 在 router/index.js 添加数据统计路由**

在 `children` 数组中，获奖管理路由后面添加：

```javascript
// 数据统计路由
{ path: 'manager/statistics', component: () => import('@/views/manager/Statistics.vue') },
```

- [ ] **Step 2: 在 MainLayout.vue 侧边栏添加数据统计菜单项**

在 `</el-sub-menu>` 之前，获奖管理菜单项后面添加：

```html
<el-menu-item index="/manager/statistics">
  <el-icon><DataLine /></el-icon>
  <span>数据统计</span>
</el-menu-item>
```

- [ ] **Step 3: 验证前端编译**

Run: `cd frontend && npm run build`
Expected: Build successful

- [ ] **Step 4: Commit**

```bash
git add frontend/src/router/index.js frontend/src/layouts/MainLayout.vue
git commit -m "feat(manager): add statistics route and menu"
```

---

### Task 10: 全量验证 & 最终提交

**Files:**
- All modified/created files

- [ ] **Step 1: 后端全量编译**

Run: `cd backend && mvn clean compile`
Expected: BUILD SUCCESS

- [ ] **Step 2: 前端全量构建**

Run: `cd frontend && npm run build`
Expected: Build successful, no errors

- [ ] **Step 3: 检查所有新增文件**

Run: `git status`
Expected: 确认以下文件已创建/修改：
- `backend/src/main/java/com/competition/module/statistics/` (新增目录)
- `backend/src/main/java/com/competition/module/score/service/ScoreService.java` (修改)
- `backend/src/main/java/com/competition/module/score/service/impl/ScoreServiceImpl.java` (修改)
- `backend/src/main/java/com/competition/module/score/controller/ScoreController.java` (修改)
- `frontend/src/api/score.js` (修改)
- `frontend/src/api/statistics.js` (新增)
- `frontend/src/views/manager/AwardList.vue` (新增)
- `frontend/src/views/manager/Statistics.vue` (新增)
- `frontend/src/router/index.js` (修改)
- `frontend/src/layouts/MainLayout.vue` (修改)

- [ ] **Step 4: 最终提交**

```bash
git add -A
git commit -m "feat: complete award management and statistics features"
```
