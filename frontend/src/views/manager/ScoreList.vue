<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { pageScore, deleteScore, publishScore } from '@/api/score'
import { pageCompetition } from '@/api/competition'
import { awardOptions } from '@/constants/score'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'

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
          <el-button type="success" link @click="handlePublish(row)">发布</el-button>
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
