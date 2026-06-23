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
