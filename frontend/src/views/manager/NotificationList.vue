<script setup>
import { ref, onMounted } from 'vue'
import { pageNotification } from '@/api/notification'
import { typeOptions, roleOptions } from '@/constants/notification'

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
  <div class="page-container fade-in">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header-info">
        <h1 class="page-title">公告查看</h1>
        <p class="page-desc">查看系统公告与竞赛通知</p>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="filter-bar">
      <el-form :inline="true" class="filter-form">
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
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="ID" width="60">
          <template #default="{ $index }">
            {{ (queryParams.page - 1) * queryParams.size + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeType(row.type)" size="small">{{ getTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="目标角色" width="100">
          <template #default="{ row }">
            <span class="role-text">{{ getRoleLabel(row.targetRole) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="{ row }">
            <span class="date-text">{{ row.createTime }}</span>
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

.role-text {
  font-size: 14px;
  color: #475569;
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
