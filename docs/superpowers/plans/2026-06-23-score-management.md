# 成绩管理 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为竞赛负责人模块实现完整的成绩管理功能，包括成绩录入、修改、查看、发布和批量导入。

**Architecture:** 后端遵循现有5层架构（Controller → Service → ServiceImpl → Mapper → Entity/DTO），前端遵循现有模式（API层 + Vue组件 + 常量文件）。成绩表 `score` 已在数据库中定义，直接使用现有字段。

**Tech Stack:** Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.5, Vue 3.5, Element Plus 2.14, Axios

## Global Constraints

- 继承 `BaseEntity`，使用 `@Data` + `@EqualsAndHashCode(callSuper = true)` + `@TableName`
- DTO 命名：请求 `ScoreReq.java`，响应 `ScoreVO.java`，查询 `ScoreQueryReq.java`
- Controller 使用 `@RequireRole("COMPETITION_MANAGER")` 保护写操作，`@RequireLogin` 保护读操作
- 获取当前用户：`request.getAttribute("userId")`
- Service 类级别 `@Transactional(readOnly = true)`，写方法加 `@Transactional(rollbackFor = Exception.class)`
- 前端使用 `<script setup>` 语法，Element Plus 组件
- API 函数放在 `src/api/score.js`，使用 `request.js` 中的 axios 实例
- 路由使用懒加载：`() => import('@/views/xxx/XxxView.vue')`

---

## Task 1: 后端 - Score Entity

**Files:**
- Create: `backend/src/main/java/com/competition/module/score/entity/Score.java`

**Interfaces:**
- Produces: `Score` entity class used by Service, Mapper, and DTOs

- [ ] **Step 1: 创建 Score 实体类**

```java
package com.competition.module.score.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.competition.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 成绩实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("score")
public class Score extends BaseEntity {

    /** 竞赛ID */
    private Long competitionId;

    /** 参赛用户ID */
    private Long userId;

    /** 成绩分数 */
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;
}
```

- [ ] **Step 2: 验证编译通过**

Run: `cd backend && mvn compile -pl . -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/entity/Score.java
git commit -m "feat(score): add Score entity class"
```

---

## Task 2: 后端 - Score Mapper

**Files:**
- Create: `backend/src/main/java/com/competition/module/score/mapper/ScoreMapper.java`

**Interfaces:**
- Produces: `ScoreMapper` interface used by ServiceImpl

- [ ] **Step 1: 创建 ScoreMapper 接口**

```java
package com.competition.module.score.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.module.score.entity.Score;
import org.apache.ibatis.annotations.Mapper;

/**
 * 成绩 Mapper
 */
@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
}
```

- [ ] **Step 2: 验证编译通过**

Run: `cd backend && mvn compile -pl . -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/mapper/ScoreMapper.java
git commit -m "feat(score): add Score mapper"
```

---

## Task 3: 后端 - Score DTOs

**Files:**
- Create: `backend/src/main/java/com/competition/module/score/dto/ScoreCreateReq.java`
- Create: `backend/src/main/java/com/competition/module/score/dto/ScoreUpdateReq.java`
- Create: `backend/src/main/java/com/competition/module/score/dto/ScoreVO.java`
- Create: `backend/src/main/java/com/competition/module/score/dto/ScoreQueryReq.java`
- Create: `backend/src/main/java/com/competition/module/score/dto/ScoreImportReq.java`

**Interfaces:**
- Produces: DTO classes used by Controller and Service

- [ ] **Step 1: 创建 ScoreCreateReq**

```java
package com.competition.module.score.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 录入成绩请求
 */
@Data
public class ScoreCreateReq {

    /** 竞赛ID */
    @NotNull(message = "竞赛ID不能为空")
    private Long competitionId;

    /** 参赛用户ID */
    @NotNull(message = "参赛用户ID不能为空")
    private Long userId;

    /** 成绩分数 */
    @NotNull(message = "成绩分数不能为空")
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;
}
```

- [ ] **Step 2: 创建 ScoreUpdateReq**

```java
package com.competition.module.score.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 修改成绩请求
 */
@Data
public class ScoreUpdateReq {

    /** 成绩分数 */
    @NotNull(message = "成绩分数不能为空")
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;
}
```

- [ ] **Step 3: 创建 ScoreVO**

```java
package com.competition.module.score.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩响应 VO
 */
@Data
public class ScoreVO {

    private Long id;

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称 */
    private String competitionTitle;

    /** 参赛用户ID */
    private Long userId;

    /** 学生姓名 */
    private String realName;

    /** 学号 */
    private String studentNo;

    /** 院系 */
    private String dept;

    /** 成绩分数 */
    private BigDecimal scoreValue;

    /** 排名 */
    private Integer ranking;

    /** 获奖等级 */
    private String award;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
```

- [ ] **Step 4: 创建 ScoreQueryReq**

```java
package com.competition.module.score.dto;

import lombok.Data;

/**
 * 成绩查询请求
 */
@Data
public class ScoreQueryReq {

    /** 竞赛ID */
    private Long competitionId;

    /** 学生姓名（模糊查询） */
    private String studentName;

    /** 获奖等级 */
    private String award;

    /** 页码 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;
}
```

- [ ] **Step 5: 创建 ScoreImportReq**

```java
package com.competition.module.score.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 批量导入成绩请求
 */
@Data
public class ScoreImportReq {

    /** 竞赛ID */
    private Long competitionId;

    /** 成绩列表 */
    private List<ScoreImportItem> scores;

    /**
     * 导入成绩单项
     */
    @Data
    public static class ScoreImportItem {

        /** 用户ID */
        private Long userId;

        /** 成绩分数 */
        private BigDecimal scoreValue;

        /** 排名 */
        private Integer ranking;

        /** 获奖等级 */
        private String award;

        /** 备注 */
        private String remark;
    }
}
```

- [ ] **Step 6: 验证编译通过**

Run: `cd backend && mvn compile -pl . -q`
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/dto/
git commit -m "feat(score): add score DTOs (create, update, query, VO, import)"
```

---

## Task 4: 后端 - Score Service 接口

**Files:**
- Create: `backend/src/main/java/com/competition/module/score/service/ScoreService.java`

**Interfaces:**
- Consumes: `Score` entity, all DTOs from Task 3
- Produces: `ScoreService` interface used by Controller and ServiceImpl

- [ ] **Step 1: 创建 ScoreService 接口**

```java
package com.competition.module.score.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.module.score.dto.*;
import com.competition.module.score.entity.Score;

import java.util.List;

/**
 * 成绩 Service 接口
 */
public interface ScoreService extends IService<Score> {

    /**
     * 录入成绩
     * @param req 录入请求
     * @return 成绩ID
     */
    Long create(ScoreCreateReq req);

    /**
     * 修改成绩
     */
    void update(Long id, ScoreUpdateReq req);

    /**
     * 删除成绩(逻辑删除)
     */
    void delete(Long id);

    /**
     * 查看成绩详情
     */
    ScoreVO getVOById(Long id);

    /**
     * 分页查询成绩列表(负责人查看自己管理的竞赛成绩)
     */
    IPage<ScoreVO> page(ScoreQueryReq req, Long managerId);

    /**
     * 批量导入成绩
     */
    void batchImport(ScoreImportReq req);

    /**
     * 发布成绩(设置排名和奖项后标记为已发布)
     */
    void publish(Long competitionId);
}
```

- [ ] **Step 2: 验证编译通过**

Run: `cd backend && mvn compile -pl . -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/service/ScoreService.java
git commit -m "feat(score): add Score service interface"
```

---

## Task 5: 后端 - Score ServiceImpl

**Files:**
- Create: `backend/src/main/java/com/competition/module/score/service/impl/ScoreServiceImpl.java`

**Interfaces:**
- Consumes: `ScoreService`, `ScoreMapper`, `Score` entity, all DTOs, `Competition` entity (for manager validation)
- Produces: Implementation of all Service methods

- [ ] **Step 1: 创建 ScoreServiceImpl**

```java
package com.competition.module.score.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.common.exception.BusinessException;
import com.competition.module.competition.entity.Competition;
import com.competition.module.competition.mapper.CompetitionMapper;
import com.competition.module.score.dto.*;
import com.competition.module.score.entity.Score;
import com.competition.module.score.mapper.ScoreMapper;
import com.competition.module.score.service.ScoreService;
import com.competition.module.user.entity.SysUser;
import com.competition.module.user.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 成绩 Service 实现
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score>
        implements ScoreService {

    private final CompetitionMapper competitionMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ScoreCreateReq req) {
        // 验证竞赛存在且属于当前负责人
        Competition competition = competitionMapper.selectById(req.getCompetitionId());
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 检查是否已存在该用户的成绩
        Long count = lambdaQuery()
                .eq(Score::getCompetitionId, req.getCompetitionId())
                .eq(Score::getUserId, req.getUserId())
                .count();
        if (count > 0) {
            throw new BusinessException("该学生在此竞赛中已有成绩，请使用修改功能");
        }

        Score score = new Score();
        BeanUtils.copyProperties(req, score);
        save(score);
        return score.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ScoreUpdateReq req) {
        Score score = getByIdOrThrow(id);
        BeanUtils.copyProperties(req, score);
        updateById(score);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getByIdOrThrow(id);
        removeById(id);
    }

    @Override
    public ScoreVO getVOById(Long id) {
        Score score = getByIdOrThrow(id);
        return toVO(score);
    }

    @Override
    public IPage<ScoreVO> page(ScoreQueryReq req, Long managerId) {
        Page<Score> page = new Page<>(req.getPage(), req.getSize());

        // 先查出负责人管理的竞赛ID列表
        List<Long> competitionIds = competitionMapper.selectList(
                new LambdaQueryWrapper<Competition>().eq(Competition::getManagerId, managerId)
        ).stream().map(Competition::getId).toList();

        if (competitionIds.isEmpty()) {
            Page<ScoreVO> emptyPage = new Page<>(req.getPage(), req.getSize(), 0);
            return emptyPage;
        }

        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Score::getCompetitionId, competitionIds)
                .eq(req.getCompetitionId() != null, Score::getCompetitionId, req.getCompetitionId())
                .eq(StringUtils.hasText(req.getAward()), Score::getAward, req.getAward())
                .orderByAsc(Score::getRanking)
                .orderByDesc(Score::getCreateTime);

        IPage<Score> pageResult = page(page, wrapper);

        // 转换为 VO 分页
        Page<ScoreVO> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchImport(ScoreImportReq req) {
        if (req.getScores() == null || req.getScores().isEmpty()) {
            throw new BusinessException("导入数据不能为空");
        }

        Competition competition = competitionMapper.selectById(req.getCompetitionId());
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        for (ScoreImportReq.ScoreImportItem item : req.getScores()) {
            // 检查是否已存在
            Long count = lambdaQuery()
                    .eq(Score::getCompetitionId, req.getCompetitionId())
                    .eq(Score::getUserId, item.getUserId())
                    .count();

            if (count > 0) {
                // 更新已有成绩
                Score existing = lambdaQuery()
                        .eq(Score::getCompetitionId, req.getCompetitionId())
                        .eq(Score::getUserId, item.getUserId())
                        .one();
                existing.setScoreValue(item.getScoreValue());
                existing.setRanking(item.getRanking());
                existing.setAward(item.getAward());
                existing.setRemark(item.getRemark());
                updateById(existing);
            } else {
                // 新增成绩
                Score score = new Score();
                score.setCompetitionId(req.getCompetitionId());
                score.setUserId(item.getUserId());
                score.setScoreValue(item.getScoreValue());
                score.setRanking(item.getRanking());
                score.setAward(item.getAward());
                score.setRemark(item.getRemark());
                save(score);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long competitionId) {
        // 验证竞赛存在
        Competition competition = competitionMapper.selectById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 检查是否有成绩数据
        Long count = lambdaQuery().eq(Score::getCompetitionId, competitionId).count();
        if (count == 0) {
            throw new BusinessException("该竞赛暂无成绩数据，无法发布");
        }

        // 更新竞赛状态为已结束（如果还未结束）
        if (competition.getStatus() < 4) {
            competition.setStatus(4);
            competitionMapper.updateById(competition);
        }
    }

    /**
     * 根据ID获取成绩，不存在则抛出异常
     */
    private Score getByIdOrThrow(Long id) {
        Score score = getById(id);
        if (score == null) {
            throw new BusinessException("成绩记录不存在");
        }
        return score;
    }

    /**
     * Entity 转 VO（包含用户和竞赛信息）
     */
    private ScoreVO toVO(Score score) {
        ScoreVO vo = new ScoreVO();
        BeanUtils.copyProperties(score, vo);

        // 查询竞赛信息
        Competition competition = competitionMapper.selectById(score.getCompetitionId());
        if (competition != null) {
            vo.setCompetitionTitle(competition.getTitle());
        }

        // 查询用户信息
        SysUser user = sysUserMapper.selectById(score.getUserId());
        if (user != null) {
            vo.setRealName(user.getRealName());
            vo.setStudentNo(user.getStudentNo());
            vo.setDept(user.getDept());
        }

        return vo;
    }
}
```

- [ ] **Step 2: 验证编译通过**

Run: `cd backend && mvn compile -pl . -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/service/impl/ScoreServiceImpl.java
git commit -m "feat(score): add Score service implementation"
```

---

## Task 6: 后端 - Score Controller

**Files:**
- Create: `backend/src/main/java/com/competition/module/score/controller/ScoreController.java`

**Interfaces:**
- Consumes: `ScoreService` from Task 4, all DTOs from Task 3
- Produces: REST API endpoints under `/api/score`

- [ ] **Step 1: 创建 ScoreController**

```java
package com.competition.module.score.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.result.R;
import com.competition.module.score.dto.*;
import com.competition.module.score.service.ScoreService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 成绩 Controller
 */
@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    /**
     * 录入成绩
     */
    @PostMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<Long> create(@RequestBody @Valid ScoreCreateReq req) {
        return R.ok(scoreService.create(req));
    }

    /**
     * 修改成绩
     */
    @PutMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> update(@PathVariable Long id, @RequestBody @Valid ScoreUpdateReq req) {
        scoreService.update(id, req);
        return R.ok();
    }

    /**
     * 删除成绩
     */
    @DeleteMapping("/{id}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> delete(@PathVariable Long id) {
        scoreService.delete(id);
        return R.ok();
    }

    /**
     * 获取成绩详情
     */
    @GetMapping("/{id}")
    @RequireLogin
    public R<ScoreVO> getById(@PathVariable Long id) {
        return R.ok(scoreService.getVOById(id));
    }

    /**
     * 分页查询成绩列表
     */
    @GetMapping
    @RequireRole("COMPETITION_MANAGER")
    public R<IPage<ScoreVO>> page(ScoreQueryReq req, HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        return R.ok(scoreService.page(req, managerId));
    }

    /**
     * 批量导入成绩
     */
    @PostMapping("/import")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> batchImport(@RequestBody @Valid ScoreImportReq req) {
        scoreService.batchImport(req);
        return R.ok();
    }

    /**
     * 发布成绩
     */
    @PutMapping("/publish/{competitionId}")
    @RequireRole("COMPETITION_MANAGER")
    public R<Void> publish(@PathVariable Long competitionId,
                           HttpServletRequest request) {
        Long managerId = (Long) request.getAttribute("userId");
        scoreService.publish(competitionId);
        return R.ok();
    }
}
```

- [ ] **Step 2: 验证编译通过**

Run: `cd backend && mvn compile -pl . -q`
Expected: BUILD SUCCESS

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/competition/module/score/controller/ScoreController.java
git commit -m "feat(score): add Score controller with REST API"
```

---

## Task 7: 前端 - Score API

**Files:**
- Create: `frontend/src/api/score.js`

**Interfaces:**
- Consumes: axios instance from `request.js`
- Produces: API functions used by Vue components

- [ ] **Step 1: 创建 score.js API 文件**

```javascript
import request from './request'

// 录入成绩
export function createScore(data) {
  return request({ url: '/score', method: 'post', data })
}

// 修改成绩
export function updateScore(id, data) {
  return request({ url: `/score/${id}`, method: 'put', data })
}

// 删除成绩
export function deleteScore(id) {
  return request({ url: `/score/${id}`, method: 'delete' })
}

// 查询成绩详情
export function getScore(id) {
  return request({ url: `/score/${id}`, method: 'get' })
}

// 成绩分页列表
export function pageScore(params) {
  return request({ url: '/score', method: 'get', params })
}

// 批量导入成绩
export function importScore(data) {
  return request({ url: '/score/import', method: 'post', data })
}

// 发布成绩
export function publishScore(competitionId) {
  return request({ url: `/score/publish/${competitionId}`, method: 'put' })
}
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/api/score.js
git commit -m "feat(score): add score API functions"
```

---

## Task 8: 前端 - Score 常量

**Files:**
- Create: `frontend/src/constants/score.js`

**Interfaces:**
- Produces: Constants used by ScoreList and ScoreForm components

- [ ] **Step 1: 创建 score.js 常量文件**

```javascript
// 获奖等级选项
export const awardOptions = [
  { label: '特等奖', value: '特等奖' },
  { label: '一等奖', value: '一等奖' },
  { label: '二等奖', value: '二等奖' },
  { label: '三等奖', value: '三等奖' },
  { label: '优秀奖', value: '优秀奖' }
]
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/constants/score.js
git commit -m "feat(score): add score constants"
```

---

## Task 9: 前端 - ScoreList 页面

**Files:**
- Create: `frontend/src/views/manager/ScoreList.vue`

**Interfaces:**
- Consumes: `pageScore`, `deleteScore`, `publishScore` from `api/score.js`; `pageCompetition` from `api/competition.js`; `awardOptions` from `constants/score.js`
- Produces: Score list page with search, table, pagination, delete, publish

- [ ] **Step 1: 创建 ScoreList.vue**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { pageScore, deleteScore, publishScore } from '@/api/score'
import { pageCompetition } from '@/api/competition'
import { awardOptions } from '@/constants/score'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Upload } from '@element-plus/icons-vue'

const router = useRouter()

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

// 获取成绩列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await pageScore(queryParams.value)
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

// 录入成绩
const handleCreate = () => {
  router.push('/manager/score/create')
}

// 编辑成绩
const handleEdit = (row) => {
  router.push(`/manager/score/edit/${row.id}`)
}

// 导入成绩
const handleImport = () => {
  router.push('/manager/score/import')
}

// 删除成绩
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该成绩记录吗？', '提示', { type: 'warning' })
    await deleteScore(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // user cancelled or API error
  }
}

// 发布成绩
const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布该竞赛的成绩吗？发布后将通知所有参赛学生。', '提示', { type: 'warning' })
    await publishScore(row.competitionId)
    ElMessage.success('发布成功')
    fetchData()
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
      <el-button type="primary" @click="handleCreate">录入成绩</el-button>
      <el-button type="success" :icon="Upload" @click="handleImport">批量导入</el-button>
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
      <el-table-column prop="award" label="获奖等级" width="100" />
      <el-table-column label="操作" width="200" fixed="right">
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

- [ ] **Step 2: Commit**

```bash
git add frontend/src/views/manager/ScoreList.vue
git commit -m "feat(score): add score list page"
```

---

## Task 10: 前端 - ScoreForm 页面

**Files:**
- Create: `frontend/src/views/manager/ScoreForm.vue`

**Interfaces:**
- Consumes: `createScore`, `updateScore`, `getScore` from `api/score.js`; `pageCompetition` from `api/competition.js`; `awardOptions` from `constants/score.js`
- Produces: Score create/edit form page

- [ ] **Step 1: 创建 ScoreForm.vue**

```vue
<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createScore, updateScore, getScore } from '@/api/score'
import { pageCompetition } from '@/api/competition'
import { awardOptions } from '@/constants/score'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 判断是否为编辑模式
const isEdit = computed(() => !!route.params.id)

// 竞赛列表
const competitionList = ref([])

// 表单数据
const form = ref({
  competitionId: null,
  userId: null,
  scoreValue: null,
  ranking: null,
  award: '',
  remark: ''
})

// 表单规则
const rules = {
  competitionId: [
    { required: true, message: '请选择竞赛', trigger: 'change' }
  ],
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  scoreValue: [
    { required: true, message: '请输入成绩分数', trigger: 'blur' }
  ]
}

// 获取竞赛列表
const fetchCompetitions = async () => {
  try {
    const res = await pageCompetition({ page: 1, size: 100 })
    competitionList.value = res.records || []
  } catch (error) {
    console.error('获取竞赛列表失败', error)
  }
}

// 加载数据（编辑模式）
const loadData = async () => {
  if (isEdit.value) {
    const data = await getScore(route.params.id)
    form.value = {
      competitionId: data.competitionId,
      userId: data.userId,
      scoreValue: data.scoreValue,
      ranking: data.ranking,
      award: data.award || '',
      remark: data.remark || ''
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
      await updateScore(route.params.id, {
        scoreValue: form.value.scoreValue,
        ranking: form.value.ranking,
        award: form.value.award,
        remark: form.value.remark
      })
      ElMessage.success('更新成功')
    } else {
      await createScore(form.value)
      ElMessage.success('录入成功')
    }
    router.push('/manager/scores')
  } finally {
    submitting.value = false
  }
}

// 返回列表
const handleBack = () => {
  router.push('/manager/scores')
}

onMounted(() => {
  fetchCompetitions()
  loadData()
})
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑成绩' : '录入成绩' }}</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px;"
      >
        <el-form-item label="选择竞赛" prop="competitionId">
          <el-select
            v-model="form.competitionId"
            placeholder="请选择竞赛"
            filterable
            :disabled="isEdit"
            style="width: 100%;"
          >
            <el-option
              v-for="item in competitionList"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="用户ID" prop="userId">
          <el-input-number
            v-model="form.userId"
            :min="1"
            placeholder="请输入用户ID"
            :disabled="isEdit"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="成绩分数" prop="scoreValue">
          <el-input-number
            v-model="form.scoreValue"
            :precision="2"
            :min="0"
            :max="100"
            placeholder="请输入成绩分数"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="排名" prop="ranking">
          <el-input-number
            v-model="form.ranking"
            :min="1"
            placeholder="请输入排名"
            style="width: 100%;"
          />
        </el-form-item>

        <el-form-item label="获奖等级" prop="award">
          <el-select v-model="form.award" placeholder="请选择获奖等级" clearable style="width: 100%;">
            <el-option
              v-for="item in awardOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '更新' : '录入' }}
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

- [ ] **Step 2: Commit**

```bash
git add frontend/src/views/manager/ScoreForm.vue
git commit -m "feat(score): add score form page (create/edit)"
```

---

## Task 11: 前端 - ScoreImport 页面

**Files:**
- Create: `frontend/src/views/manager/ScoreImport.vue`

**Interfaces:**
- Consumes: `importScore` from `api/score.js`; `pageCompetition` from `api/competition.js`
- Produces: Score import page with competition selector and textarea for JSON data

- [ ] **Step 1: 创建 ScoreImport.vue**

```vue
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { importScore } from '@/api/score'
import { pageCompetition } from '@/api/competition'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 竞赛列表
const competitionList = ref([])

// 表单数据
const form = ref({
  competitionId: null,
  scoresText: ''
})

// 表单规则
const rules = {
  competitionId: [
    { required: true, message: '请选择竞赛', trigger: 'change' }
  ],
  scoresText: [
    { required: true, message: '请输入成绩数据', trigger: 'blur' }
  ]
}

// 获取竞赛列表
const fetchCompetitions = async () => {
  try {
    const res = await pageCompetition({ page: 1, size: 100 })
    competitionList.value = res.records || []
  } catch (error) {
    console.error('获取竞赛列表失败', error)
  }
}

// 提交表单
const formRef = ref(null)
const submitting = ref(false)

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    // 解析JSON数据
    let scores
    try {
      scores = JSON.parse(form.value.scoresText)
    } catch (e) {
      ElMessage.error('成绩数据格式错误，请输入有效的JSON格式')
      return
    }

    if (!Array.isArray(scores) || scores.length === 0) {
      ElMessage.error('成绩数据不能为空，请输入数组格式')
      return
    }

    await importScore({
      competitionId: form.value.competitionId,
      scores: scores
    })
    ElMessage.success(`成功导入 ${scores.length} 条成绩记录`)
    router.push('/manager/scores')
  } finally {
    submitting.value = false
  }
}

// 返回列表
const handleBack = () => {
  router.push('/manager/scores')
}

// 示例数据
const exampleData = `[
  {
    "userId": 3,
    "scoreValue": 95.5,
    "ranking": 1,
    "award": "一等奖",
    "remark": "表现优秀"
  },
  {
    "userId": 4,
    "scoreValue": 88.0,
    "ranking": 2,
    "award": "二等奖",
    "remark": ""
  }
]`

const fillExample = () => {
  form.value.scoresText = exampleData
}

onMounted(() => fetchCompetitions())
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>批量导入成绩</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 800px;"
      >
        <el-form-item label="选择竞赛" prop="competitionId">
          <el-select
            v-model="form.competitionId"
            placeholder="请选择竞赛"
            filterable
            style="width: 100%;"
          >
            <el-option
              v-for="item in competitionList"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="成绩数据" prop="scoresText">
          <div style="width: 100%;">
            <div style="margin-bottom: 8px;">
              <el-button type="primary" link @click="fillExample">填充示例数据</el-button>
              <span style="margin-left: 16px; color: #909399; font-size: 12px;">
                请按照JSON数组格式输入，每项包含 userId, scoreValue, ranking, award, remark 字段
              </span>
            </div>
            <el-input
              v-model="form.scoresText"
              type="textarea"
              :rows="12"
              placeholder='请输入JSON格式的成绩数据，例如：
[
  {
    "userId": 3,
    "scoreValue": 95.5,
    "ranking": 1,
    "award": "一等奖",
    "remark": "表现优秀"
  }
]'
            />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            导入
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

- [ ] **Step 2: Commit**

```bash
git add frontend/src/views/manager/ScoreImport.vue
git commit -m "feat(score): add score import page"
```

---

## Task 12: 前端 - 更新路由配置

**Files:**
- Modify: `frontend/src/router/index.js`

**Interfaces:**
- Consumes: ScoreList, ScoreForm, ScoreImport components from Tasks 9-11
- Produces: Routes under `/manager/scores`, `/manager/score/create`, `/manager/score/edit/:id`, `/manager/score/import`

- [ ] **Step 1: 添加成绩管理路由**

在 `frontend/src/router/index.js` 的 `children` 数组中，在 `manager/notifications` 路由之后添加：

```javascript
// 成绩管理路由
{ path: 'manager/scores', component: () => import('@/views/manager/ScoreList.vue') },
{ path: 'manager/score/create', component: () => import('@/views/manager/ScoreForm.vue') },
{ path: 'manager/score/edit/:id', component: () => import('@/views/manager/ScoreForm.vue') },
{ path: 'manager/score/import', component: () => import('@/views/manager/ScoreImport.vue') },
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/router/index.js
git commit -m "feat(score): add score management routes"
```

---

## Task 13: 前端 - 更新侧边栏菜单

**Files:**
- Modify: `frontend/src/layouts/MainLayout.vue`

**Interfaces:**
- Consumes: Element Plus icon `Medal` (or `Document`)
- Produces: New menu item for "成绩管理" in the sidebar

- [ ] **Step 1: 添加成绩管理菜单项**

在 `frontend/src/layouts/MainLayout.vue` 的 `<script setup>` 中导入图标：

```javascript
import { Trophy, List, Bell, Medal } from '@element-plus/icons-vue'
```

在 `<el-menu>` 中，`公告管理` 菜单项之后添加：

```vue
<el-menu-item index="/manager/scores">
  <el-icon><Medal /></el-icon>
  <span>成绩管理</span>
</el-menu-item>
```

- [ ] **Step 2: Commit**

```bash
git add frontend/src/layouts/MainLayout.vue
git commit -m "feat(score): add score management menu to sidebar"
```

---

## Task 14: 验证和最终提交

**Files:**
- All files from previous tasks

- [ ] **Step 1: 验证后端编译**

Run: `cd backend && mvn clean compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 2: 验证前端构建**

Run: `cd frontend && npm run build`
Expected: Build successful with no errors

- [ ] **Step 3: 最终提交**

```bash
git add .
git commit -m "feat(score): complete score management module

- Backend: Score entity, mapper, service, controller
- Frontend: ScoreList, ScoreForm, ScoreImport pages
- API: score.js with CRUD and import functions
- Constants: award options
- Routes and sidebar menu updated"
```
