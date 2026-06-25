<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { pageCompetition, deleteCompetition, publishCompetition, unpublishCompetition, openRegistrationCompetition, startCompetition, endCompetition } from '@/api/competition'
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

// 开放报名
const handleOpenRegistration = async (row) => {
  await ElMessageBox.confirm('确定要开放该竞赛的报名吗？', '提示', { type: 'info' })
  await openRegistrationCompetition(row.id)
  ElMessage.success('已开放报名')
  fetchData()
}

// 开始竞赛
const handleStart = async (row) => {
  await ElMessageBox.confirm('确定要开始该竞赛吗？', '提示', { type: 'info' })
  await startCompetition(row.id)
  ElMessage.success('竞赛已开始')
  fetchData()
}

// 结束竞赛
const handleEnd = async (row) => {
  await ElMessageBox.confirm('确定要结束该竞赛吗？结束后将无法更改。', '提示', { type: 'warning' })
  await endCompetition(row.id)
  ElMessage.success('竞赛已结束')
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
  <div class="page-container fade-in">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header-info">
        <h1 class="page-title">竞赛列表</h1>
        <p class="page-desc">管理所有竞赛的创建、发布与状态</p>
      </div>
      <el-button type="primary" size="large" class="create-btn" @click="handleCreate">
        + 新增竞赛
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="filter-bar">
      <el-form :inline="true" class="filter-form">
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
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="ID" width="60">
          <template #default="{ $index }">
            {{ (queryParams.page - 1) * queryParams.size + $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="竞赛名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="category" label="类别" width="100" />
        <el-table-column prop="level" label="级别" width="80" />
        <el-table-column prop="location" label="地点" width="120" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="160">
          <template #default="{ row }">
            <span class="date-text">{{ row.regStartTime?.substring(0, 10) }} ~ {{ row.regEndTime?.substring(0, 10) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="竞赛时间" width="160">
          <template #default="{ row }">
            <span class="date-text">{{ row.startTime?.substring(0, 10) }} ~ {{ row.endTime?.substring(0, 10) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              type="success" link @click="handlePublish(row)">发布</el-button>
            <el-button
              v-if="row.status === 1"
              type="warning" link @click="handleUnpublish(row)">下架</el-button>
            <el-button
              v-if="row.status === 1"
              type="success" link @click="handleOpenRegistration(row)">开放报名</el-button>
            <el-button
              v-if="row.status === 2"
              type="primary" link @click="handleStart(row)">开始竞赛</el-button>
            <el-button
              v-if="row.status === 3"
              type="danger" link @click="handleEnd(row)">结束竞赛</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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
  margin: 0 0 6px 0;
  letter-spacing: -0.02em;
}

.page-desc {
  font-size: 15px;
  color: #64748b;
  margin: 0;
}

.create-btn {
  height: 44px;
  padding: 0 28px;
  font-weight: 600;
  border-radius: 10px !important;
  background: linear-gradient(135deg, #6366f1, #8b5cf6) !important;
  border: none !important;
}

.create-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.35);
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
