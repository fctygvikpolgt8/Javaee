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

// 时间校验：结束时间必须晚于开始时间
const validateRegEnd = (rule, value, callback) => {
  if (value && form.value.regStartTime && new Date(value).getTime() <= new Date(form.value.regStartTime).getTime()) {
    callback(new Error('报名结束时间必须晚于报名开始时间'))
  } else {
    callback()
  }
}

const validateCompStart = (rule, value, callback) => {
  if (value && form.value.regEndTime && new Date(value).getTime() < new Date(form.value.regEndTime).getTime()) {
    callback(new Error('竞赛开始时间不能早于报名结束时间'))
  } else {
    callback()
  }
}

const validateCompEnd = (rule, value, callback) => {
  if (value && form.value.startTime && new Date(value).getTime() <= new Date(form.value.startTime).getTime()) {
    callback(new Error('竞赛结束时间必须晚于竞赛开始时间'))
  } else {
    callback()
  }
}

const rules = {
  title: [{ required: true, message: '请输入竞赛名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择竞赛类别', trigger: 'change' }],
  level: [{ required: true, message: '请选择竞赛级别', trigger: 'change' }],
  regEndTime: [{ validator: validateRegEnd, trigger: 'change' }],
  startTime: [{ validator: validateCompStart, trigger: 'change' }],
  endTime: [{ validator: validateCompEnd, trigger: 'change' }]
}

const categoryOptions = ['学科竞赛', '科创竞赛', '文体竞赛']
const levelOptions = ['校级', '省级', '国家级']

// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 // 允许今天，禁用昨天及之前
}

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
  <div class="page-container fade-in" v-loading="loading">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header-info">
        <h1 class="page-title">{{ isEdit ? '编辑竞赛' : '新增竞赛' }}</h1>
        <p class="page-desc">{{ isEdit ? '修改竞赛的基本信息' : '创建一个新的竞赛项目' }}</p>
      </div>
    </div>

    <div class="form-card">
      <div class="form-card-accent"></div>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        class="page-form"
      >
        <div class="form-section">
          <h3 class="form-section-title">基本信息</h3>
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
        </div>

        <div class="form-section">
          <h3 class="form-section-title">时间安排</h3>
          <el-form-item label="报名时间">
            <el-date-picker
              v-model="form.regStartTime"
              type="datetime"
              placeholder="报名开始时间"
              style="width: 48%;"
              :disabled-date="disabledDate"
            />
            <span style="margin: 0 4px; color: #94a3b8;">~</span>
            <el-date-picker
              v-model="form.regEndTime"
              type="datetime"
              placeholder="报名结束时间"
              style="width: 48%;"
              prop="regEndTime"
              :disabled-date="disabledDate"
            />
          </el-form-item>

          <el-form-item label="竞赛时间">
            <el-date-picker
              v-model="form.startTime"
              type="datetime"
              placeholder="竞赛开始时间"
              style="width: 48%;"
              prop="startTime"
              :disabled-date="disabledDate"
            />
            <span style="margin: 0 4px; color: #94a3b8;">~</span>
            <el-date-picker
              v-model="form.endTime"
              type="datetime"
              placeholder="竞赛结束时间"
              style="width: 48%;"
              prop="endTime"
              :disabled-date="disabledDate"
            />
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="form-section-title">竞赛描述</h3>
          <el-form-item label="竞赛描述">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入竞赛描述" />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button type="primary" size="large" class="submit-btn" @click="handleSubmit" :loading="loading">
            {{ isEdit ? '更新竞赛' : '创建竞赛' }}
          </el-button>
          <el-button size="large" @click="handleCancel">取消</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.page-header {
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

.form-card {
  background: #fff;
  border-radius: 16px;
  border: 1px solid #f1f5f9;
  overflow: hidden;
  position: relative;
}

.form-card-accent {
  height: 3px;
  background: linear-gradient(90deg, #6366f1, #a855f7);
}

.page-form {
  padding: 36px 44px;
  max-width: 780px;
}

.form-section {
  margin-bottom: 36px;
}

.form-section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 20px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.form-actions {
  display: flex;
  gap: 12px;
  padding-top: 28px;
  border-top: 1px solid #f1f5f9;
}

.submit-btn {
  height: 44px;
  padding: 0 32px;
  font-weight: 600;
  border-radius: 10px !important;
  background: linear-gradient(135deg, #6366f1, #8b5cf6) !important;
  border: none !important;
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.35);
}
</style>
