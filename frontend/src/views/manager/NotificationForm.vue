<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { createNotification, updateNotification, getNotification } from '@/api/notification'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

// 判断是否为编辑模式
const isEdit = computed(() => !!route.params.id)

// 表单数据
const form = ref({
  title: '',
  content: '',
  type: 'COMPETITION',
  targetRole: 'ALL'
})

// 表单规则
const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 200, message: '公告标题不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择公告类型', trigger: 'change' }
  ]
}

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

// 加载数据（编辑模式）
const loadData = async () => {
  if (isEdit.value) {
    const data = await getNotification(route.params.id)
    form.value = {
      title: data.title,
      content: data.content,
      type: data.type,
      targetRole: data.targetRole || 'ALL'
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
      await updateNotification(route.params.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createNotification(form.value)
      ElMessage.success('创建成功')
    }
    router.push('/manager/notifications')
  } finally {
    submitting.value = false
  }
}

// 返回列表
const handleBack = () => {
  router.push('/manager/notifications')
}

onMounted(() => loadData())
</script>

<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑公告' : '发布公告' }}</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 600px;"
      >
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>

        <el-form-item label="公告类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择公告类型">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="目标角色" prop="targetRole">
          <el-select v-model="form.targetRole" placeholder="请选择目标角色">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '更新' : '发布' }}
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
