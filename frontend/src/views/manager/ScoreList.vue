<script setup>
import { ref, onMounted } from 'vue'
import { pageScore, publishScore } from '@/api/score'
import { pageCompetition } from '@/api/competition'
import { awardOptions } from '@/constants/score'
import { ElMessage, ElMessageBox } from 'element-plus'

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
  <div class="page-container fade-in">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header-info">
        <h1 class="page-title">成绩查看</h1>
        <p class="page-desc">查看竞赛成绩并发布成绩通知</p>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="filter-bar">
      <el-form :inline="true" class="filter-form">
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
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="ID" width="60">
          <template #default="{ $index }">
            {{ (queryParams.page - 1) * queryParams.size + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="competitionTitle" label="竞赛名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="realName" label="学生姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="dept" label="院系" width="120" show-overflow-tooltip />
        <el-table-column prop="scoreValue" label="成绩" width="100">
          <template #default="{ row }">
            <span class="score-value">{{ row.scoreValue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ranking" label="排名" width="80">
          <template #default="{ row }">
            <span class="ranking-value">{{ row.ranking }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="award" label="获奖等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.award" type="warning" size="small">{{ row.award }}</el-tag>
            <span v-else class="no-award">—</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link @click="handlePublish(row)">发布</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          :current-page="queryParams.page"
          :page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          :pager-count="7"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px 0;
  letter-spacing: -0.02em;
}

.page-desc {
  font-size: 15px;
  color: #64748b;
  margin: 0;
}

.filter-bar {
  background: #fff;
  border-radius: 12px;
  padding: 24px 28px 8px;
  margin-bottom: 20px;
  border: 1px solid #f1f5f9;
}

.table-card {
  background: #fff;
  border-radius: 12px;
  padding: 4px;
  border: 1px solid #f1f5f9;
  overflow: hidden;
}

.score-value {
  font-weight: 600;
  color: #1e293b;
  font-variant-numeric: tabular-nums;
}

.ranking-value {
  font-weight: 600;
  color: #6366f1;
  font-variant-numeric: tabular-nums;
}

.no-award {
  color: #cbd5e1;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 24px 28px;
}

.pagination-wrap :deep(.el-pagination) {
  font-size: 15px;
}

.pagination-wrap :deep(.el-pagination .el-pager li) {
  min-width: 36px;
  height: 36px;
  line-height: 36px;
  border-radius: 8px;
  margin: 0 3px;
  font-size: 15px;
}

.pagination-wrap :deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
}

.pagination-wrap :deep(.el-pagination button) {
  min-width: 36px;
  height: 36px;
  border-radius: 8px;
}

.pagination-wrap :deep(.el-pagination .el-select .el-input) {
  width: 110px;
}

.pagination-wrap :deep(.el-pagination .el-select .el-input .el-input__inner) {
  font-size: 14px;
}

.pagination-wrap :deep(.el-pagination .el-pagination__jump) {
  font-size: 14px;
  margin-left: 16px;
}

.pagination-wrap :deep(.el-pagination .el-pagination__jump .el-input) {
  width: 60px;
}

.pagination-wrap :deep(.el-pagination .el-pagination__total) {
  font-size: 14px;
  margin-right: 16px;
}

.pagination-wrap :deep(.el-pagination .el-pagination__sizes) {
  margin-right: 16px;
}
</style>
