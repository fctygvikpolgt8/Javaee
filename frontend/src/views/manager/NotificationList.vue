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
