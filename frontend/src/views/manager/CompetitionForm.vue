<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createCompetition, updateCompetition, getCompetition } from '@/api/competition'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)

const form = ref({
  title: '',
  description: '',
  category: '',
  level: '',
  location: '',
  maxParticipants: null,
  regStartTime: '',
  regEndTime: '',
  startTime: '',
  endTime: ''
})

const rules = {
  title: [{ required: true, message: '请输入竞赛名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择竞赛类别', trigger: 'change' }],
  level: [{ required: true, message: '请选择竞赛级别', trigger: 'change' }]
}

const categoryOptions = ['学科竞赛', '科创竞赛', '文体竞赛']
const levelOptions = ['校级', '省级', '国家级']

const formRef = ref(null)

// 如果是编辑模式，加载数据
const loadDetail = async () => {
  if (!route.params.id) return
  loading.value = true
  try {
    const data = await getCompetition(route.params.id)
    Object.keys(form.value).forEach(key => {
      if (data[key] !== undefined && data[key] !== null) {
        form.value[key] = data[key]
      }
    })
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isEdit.value) {
      await updateCompetition(route.params.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createCompetition(form.value)
      ElMessage.success('创建成功')
    }
    router.push('/manager/competitions')
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  router.push('/manager/competitions')
}

onMounted(() => loadDetail())
</script>

<template>
  <div class="page-container" v-loading="loading">
    <el-card>
      <template #header>
        <span>{{ isEdit ? '编辑竞赛' : '新增竞赛' }}</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 700px;"
      >
        <el-form-item label="竞赛名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入竞赛名称" />
        </el-form-item>

        <el-form-item label="竞赛类别" prop="category">
          <el-select v-model="form.category" placeholder="请选择类别" style="width: 100%;">
            <el-option v-for="item in categoryOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>

        <el-form-item label="竞赛级别" prop="level">
          <el-select v-model="form.level" placeholder="请选择级别" style="width: 100%;">
            <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>

        <el-form-item label="竞赛地点">
          <el-input v-model="form.location" placeholder="请输入竞赛地点" />
        </el-form-item>

        <el-form-item label="最大参赛人数">
          <el-input-number v-model="form.maxParticipants" :min="1" :max="99999" style="width: 100%;" />
        </el-form-item>

        <el-form-item label="报名时间">
          <el-date-picker
            v-model="form.regStartTime"
            type="datetime"
            placeholder="报名开始时间"
            style="width: 48%;"
          />
          <span style="margin: 0 4px;">~</span>
          <el-date-picker
            v-model="form.regEndTime"
            type="datetime"
            placeholder="报名结束时间"
            style="width: 48%;"
          />
        </el-form-item>

        <el-form-item label="竞赛时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="竞赛开始时间"
            style="width: 48%;"
          />
          <span style="margin: 0 4px;">~</span>
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="竞赛结束时间"
            style="width: 48%;"
          />
        </el-form-item>

        <el-form-item label="竞赛描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入竞赛描述" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}
</style>
