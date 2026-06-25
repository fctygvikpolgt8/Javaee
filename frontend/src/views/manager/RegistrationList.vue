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
    ElMessage.warning('请先选择竞赛再导出')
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
  fetchData()
})
</script>

<template>
  <div class="page-container fade-in">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header-info">
        <h1 class="page-title">报名查看</h1>
        <p class="page-desc">查看和管理各竞赛的报名情况</p>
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
    </div>

    <!-- 统计信息 -->
    <div class="stats-row">
      <div class="stat-chip">
        <span class="stat-chip-label">总报名数</span>
        <span class="stat-chip-value">{{ total }}</span>
      </div>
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
        <el-table-column prop="dept" label="院系" width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="180">
          <template #default="{ row }">
            <span class="date-text">{{ row.createTime?.replace('T', ' ').substring(0, 19) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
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

.stats-row {
  margin-bottom: 16px;
}

.stat-chip {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  background: #fff;
  border: 1px solid #f1f5f9;
  border-radius: 10px;
  padding: 14px 24px;
}

.stat-chip-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.stat-chip-value {
  font-size: 22px;
  font-weight: 700;
  color: #6366f1;
}

.table-card {
  background: #fff;
  border-radius: 12px;
  padding: 4px;
  border: 1px solid #f1f5f9;
  overflow: hidden;
}

.date-text {
  font-size: 14px;
  color: #64748b;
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
