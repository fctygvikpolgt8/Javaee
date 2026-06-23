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
