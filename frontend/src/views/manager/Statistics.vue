<script setup>
import { ref, onMounted } from 'vue'
import { getStatisticsOverview, getAwardStatistics, getPopularCompetitions } from '@/api/statistics'
import { DataLine, Trophy, User, TrendCharts } from '@element-plus/icons-vue'

// 概览数据
const overview = ref({
  competitionCount: 0,
  registrationCount: 0,
  approvedCount: 0,
  approvalRate: 0,
  awardCount: 0,
  awardRate: 0
})

// 获奖统计
const awardStats = ref([])

// 热门竞赛排行
const popularCompetitions = ref([])

const loading = ref(false)

// 加载概览数据
const fetchOverview = async () => {
  try {
    const res = await getStatisticsOverview()
    overview.value = res
  } catch (error) {
    console.error('获取概览数据失败', error)
  }
}

// 加载获奖统计
const fetchAwardStats = async () => {
  try {
    const res = await getAwardStatistics()
    awardStats.value = res || []
  } catch (error) {
    console.error('获取获奖统计失败', error)
  }
}

// 加载热门竞赛排行
const fetchPopularCompetitions = async () => {
  try {
    const res = await getPopularCompetitions({ limit: 10 })
    popularCompetitions.value = res || []
  } catch (error) {
    console.error('获取热门竞赛排行失败', error)
  }
}

// 加载所有数据
const fetchAll = async () => {
  loading.value = true
  try {
    await Promise.all([
      fetchOverview(),
      fetchAwardStats(),
      fetchPopularCompetitions()
    ])
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAll()
})
</script>

<template>
  <div class="page-container" v-loading="loading">
    <!-- 概览卡片 -->
    <el-row :gutter="16" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon :size="28"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.competitionCount }}</div>
              <div class="stat-label">竞赛总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.registrationCount }}</div>
              <div class="stat-label">报名总人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.approvalRate }}%</div>
              <div class="stat-label">审核通过率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon :size="28"><Trophy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.awardCount }}</div>
              <div class="stat-label">获奖总人数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 获奖统计 -->
      <el-col :span="10">
        <el-card>
          <template #header>
            <span>获奖情况统计</span>
          </template>
          <div v-if="awardStats.length === 0" style="text-align: center; color: #999; padding: 40px 0;">
            暂无获奖数据
          </div>
          <div v-else>
            <div
              v-for="item in awardStats"
              :key="item.award"
              class="award-item"
            >
              <div class="award-label">{{ item.award }}</div>
              <el-progress
                :percentage="overview.awardCount > 0 ? Math.round(item.count * 100 / overview.awardCount) : 0"
                :stroke-width="20"
                :text-inside="true"
                style="flex: 1; margin: 0 16px;"
              />
              <div class="award-count">{{ item.count }} 人</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 热门竞赛排行 -->
      <el-col :span="14">
        <el-card>
          <template #header>
            <span>热门竞赛排行（按报名人数）</span>
          </template>
          <el-table :data="popularCompetitions" border stripe>
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="title" label="竞赛名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="category" label="类别" width="100" />
            <el-table-column prop="level" label="级别" width="80" />
            <el-table-column prop="registrationCount" label="报名人数" width="100" sortable />
            <el-table-column prop="awardCount" label="获奖人数" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.page-container {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.award-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.award-item:last-child {
  border-bottom: none;
}

.award-label {
  width: 80px;
  font-size: 14px;
  color: #606266;
}

.award-count {
  width: 60px;
  text-align: right;
  font-size: 14px;
  color: #409eff;
  font-weight: bold;
}
</style>
