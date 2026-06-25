<script setup>
import { ref, onMounted, computed } from 'vue'
import {
  getStatisticsOverview,
  getAwardStatistics,
  getPopularCompetitions,
  getCategoryDistribution,
  getLevelDistribution
} from '@/api/statistics'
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

// 类别分布
const categoryDistribution = ref([])

// 级别分布
const levelDistribution = ref([])

const loading = ref(false)

// 获奖等级颜色映射
const awardColors = {
  '特等奖': { bg: 'linear-gradient(135deg, #f43f5e, #fb7185)', text: '#fff' },
  '最佳辩手': { bg: 'linear-gradient(135deg, #f59e0b, #fbbf24)', text: '#fff' },
  '一等奖': { bg: 'linear-gradient(135deg, #6366f1, #818cf8)', text: '#fff' },
  '省级一等奖': { bg: 'linear-gradient(135deg, #8b5cf6, #a78bfa)', text: '#fff' },
  '二等奖': { bg: 'linear-gradient(135deg, #3b82f6, #60a5fa)', text: '#fff' },
  '省级二等奖': { bg: 'linear-gradient(135deg, #6366f1, #818cf8)', text: '#fff' },
  '三等奖': { bg: 'linear-gradient(135deg, #10b981, #34d399)', text: '#fff' },
  '省级三等奖': { bg: 'linear-gradient(135deg, #14b8a6, #2dd4bf)', text: '#fff' }
}

// 类别分布颜色
const categoryColors = ['#6366f1', '#f43f5e', '#10b981', '#f59e0b', '#3b82f6', '#8b5cf6']

// 级别分布颜色
const levelColors = {
  '国家级': '#f43f5e',
  '省级': '#f59e0b',
  '校级': '#6366f1'
}

// 获奖统计最大值（用于进度条）
const maxAwardCount = computed(() => {
  return Math.max(...awardStats.value.map(item => item.count), 1)
})

// 热门竞赛最大报名数
const maxRegCount = computed(() => {
  return Math.max(...popularCompetitions.value.map(item => item.registrationCount), 1)
})

// 类别分布总数
const categoryTotal = computed(() => {
  return categoryDistribution.value.reduce((sum, item) => sum + item.count, 0)
})

// 级别分布总数
const levelTotal = computed(() => {
  return levelDistribution.value.reduce((sum, item) => sum + item.count, 0)
})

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

// 加载类别分布
const fetchCategoryDistribution = async () => {
  try {
    const res = await getCategoryDistribution()
    categoryDistribution.value = res || []
  } catch (error) {
    console.error('获取类别分布失败', error)
  }
}

// 加载级别分布
const fetchLevelDistribution = async () => {
  try {
    const res = await getLevelDistribution()
    levelDistribution.value = res || []
  } catch (error) {
    console.error('获取级别分布失败', error)
  }
}

// 获取获奖颜色
const getAwardColor = (award) => {
  return awardColors[award] || { bg: 'linear-gradient(135deg, #94a3b8, #cbd5e1)', text: '#fff' }
}

// 加载所有数据
const fetchAll = async () => {
  loading.value = true
  try {
    await Promise.all([
      fetchOverview(),
      fetchAwardStats(),
      fetchPopularCompetitions(),
      fetchCategoryDistribution(),
      fetchLevelDistribution()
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
  <div class="page-container fade-in" v-loading="loading">
    <!-- Page Header -->
    <div class="page-header">
      <div class="page-header-info">
        <h1 class="page-title">数据统计</h1>
        <p class="page-desc">竞赛运营数据概览与分析</p>
      </div>
    </div>

    <!-- 概览卡片 -->
    <div class="stats-grid">
      <div class="stat-card stat-card--indigo">
        <div class="stat-card-icon">
          <el-icon :size="24"><DataLine /></el-icon>
        </div>
        <div class="stat-card-body">
          <div class="stat-card-value">{{ overview.competitionCount }}</div>
          <div class="stat-card-label">竞赛总数</div>
        </div>
      </div>

      <div class="stat-card stat-card--emerald">
        <div class="stat-card-icon">
          <el-icon :size="24"><User /></el-icon>
        </div>
        <div class="stat-card-body">
          <div class="stat-card-value">{{ overview.registrationCount }}</div>
          <div class="stat-card-label">报名总人数</div>
        </div>
      </div>

      <div class="stat-card stat-card--amber">
        <div class="stat-card-icon">
          <el-icon :size="24"><TrendCharts /></el-icon>
        </div>
        <div class="stat-card-body">
          <div class="stat-card-value">{{ overview.approvalRate }}<span class="stat-card-unit">%</span></div>
          <div class="stat-card-label">审核通过率</div>
        </div>
      </div>

      <div class="stat-card stat-card--rose">
        <div class="stat-card-icon">
          <el-icon :size="24"><Trophy /></el-icon>
        </div>
        <div class="stat-card-body">
          <div class="stat-card-value">{{ overview.awardCount }}</div>
          <div class="stat-card-label">获奖总人数</div>
        </div>
      </div>
    </div>

    <!-- 中间行：获奖统计 + 级别分布 -->
    <div class="content-grid content-grid--two">
      <!-- 获奖统计 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3 class="content-card-title">获奖情况统计</h3>
          <span class="content-card-badge">共 {{ overview.awardCount }} 人获奖</span>
        </div>
        <div class="content-card-body">
          <div v-if="awardStats.length === 0" class="empty-state">
            <div class="empty-icon">📊</div>
            <p>暂无获奖数据</p>
          </div>
          <div v-else class="award-list">
            <div
              v-for="item in awardStats"
              :key="item.award"
              class="award-row"
            >
              <div class="award-row-tag" :style="{ background: getAwardColor(item.award).bg }">
                {{ item.award }}
              </div>
              <div class="award-row-bar">
                <div
                  class="award-row-fill"
                  :style="{
                    width: Math.round(item.count * 100 / maxAwardCount) + '%',
                    background: getAwardColor(item.award).bg
                  }"
                ></div>
              </div>
              <div class="award-row-count">{{ item.count }} 人</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 级别分布 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3 class="content-card-title">竞赛级别分布</h3>
        </div>
        <div class="content-card-body">
          <div v-if="levelDistribution.length === 0" class="empty-state">
            <div class="empty-icon">📈</div>
            <p>暂无数据</p>
          </div>
          <div v-else class="distribution-chart">
            <div class="pie-chart-wrapper">
              <div class="pie-chart">
                <div
                  v-for="(item, index) in levelDistribution"
                  :key="item.name"
                  class="pie-segment"
                  :style="{
                    background: levelColors[item.name] || '#94a3b8',
                    clipPath: `polygon(50% 50%, 50% 0%, ${50 + 50 * Math.cos((index * 360 / levelTotal - 90) * Math.PI / 180)}% ${50 + 50 * Math.sin((index * 360 / levelTotal - 90) * Math.PI / 180)}%, 50% 50%)`
                  }"
                ></div>
              </div>
              <div class="pie-center">
                <span class="pie-center-value">{{ levelTotal }}</span>
                <span class="pie-center-label">竞赛</span>
              </div>
            </div>
            <div class="distribution-legend">
              <div
                v-for="item in levelDistribution"
                :key="item.name"
                class="legend-item"
              >
                <div class="legend-dot" :style="{ background: levelColors[item.name] || '#94a3b8' }"></div>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-count">{{ item.count }} 个</span>
                <span class="legend-percent">{{ Math.round(item.count * 100 / levelTotal) }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部行：类别分布 + 热门竞赛 -->
    <div class="content-grid content-grid--two">
      <!-- 类别分布 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3 class="content-card-title">竞赛类别分布</h3>
        </div>
        <div class="content-card-body">
          <div v-if="categoryDistribution.length === 0" class="empty-state">
            <div class="empty-icon">📁</div>
            <p>暂无数据</p>
          </div>
          <div v-else class="category-list">
            <div
              v-for="(item, index) in categoryDistribution"
              :key="item.name"
              class="category-row"
            >
              <div class="category-row-info">
                <div class="category-dot" :style="{ background: categoryColors[index % categoryColors.length] }"></div>
                <span class="category-name">{{ item.name }}</span>
              </div>
              <div class="category-row-bar">
                <div
                  class="category-row-fill"
                  :style="{
                    width: Math.round(item.count * 100 / categoryTotal) + '%',
                    background: categoryColors[index % categoryColors.length]
                  }"
                ></div>
              </div>
              <div class="category-row-stats">
                <span class="category-count">{{ item.count }} 个</span>
                <span class="category-percent">{{ Math.round(item.count * 100 / categoryTotal) }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 热门竞赛排行 -->
      <div class="content-card">
        <div class="content-card-header">
          <h3 class="content-card-title">热门竞赛排行</h3>
          <span class="content-card-subtitle">按报名人数</span>
        </div>
        <div class="content-card-body">
          <el-table :data="popularCompetitions" stripe class="ranking-table">
            <el-table-column type="index" label="#" width="50">
              <template #default="{ $index }">
                <span class="rank-num" :class="{ 'rank-top': $index < 3 }">{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="竞赛名称" min-width="160" show-overflow-tooltip />
            <el-table-column label="报名人数" min-width="160">
              <template #default="{ row }">
                <div class="reg-bar-cell">
                  <div class="reg-bar">
                    <div
                      class="reg-bar-fill"
                      :style="{ width: Math.round(row.registrationCount * 100 / maxRegCount) + '%' }"
                    ></div>
                  </div>
                  <span class="reg-count">{{ row.registrationCount }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="awardCount" label="获奖" width="70">
              <template #default="{ row }">
                <span class="award-count-value">{{ row.awardCount }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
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

/* ── Stats Grid ── */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 14px;
  padding: 28px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid #f1f5f9;
  transition: all 200ms ease;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
}

.stat-card--indigo::before { background: linear-gradient(90deg, #6366f1, #818cf8); }
.stat-card--emerald::before { background: linear-gradient(90deg, #10b981, #34d399); }
.stat-card--amber::before { background: linear-gradient(90deg, #f59e0b, #fbbf24); }
.stat-card--rose::before { background: linear-gradient(90deg, #f43f5e, #fb7185); }

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
}

.stat-card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-card--indigo .stat-card-icon { background: linear-gradient(135deg, #6366f1, #818cf8); }
.stat-card--emerald .stat-card-icon { background: linear-gradient(135deg, #10b981, #34d399); }
.stat-card--amber .stat-card-icon { background: linear-gradient(135deg, #f59e0b, #fbbf24); }
.stat-card--rose .stat-card-icon { background: linear-gradient(135deg, #f43f5e, #fb7185); }

.stat-card-body {
  flex: 1;
}

.stat-card-value {
  font-size: 32px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.2;
  letter-spacing: -0.02em;
  font-variant-numeric: tabular-nums;
}

.stat-card-unit {
  font-size: 20px;
  font-weight: 600;
  color: #64748b;
}

.stat-card-label {
  font-size: 14px;
  color: #94a3b8;
  margin-top: 4px;
  font-weight: 500;
}

/* ── Content Grid ── */
.content-grid {
  display: grid;
  gap: 16px;
  margin-bottom: 16px;
}

.content-grid--two {
  grid-template-columns: 1fr 1fr;
}

.content-card {
  background: #fff;
  border-radius: 14px;
  border: 1px solid #f1f5f9;
  overflow: hidden;
}

.content-card-header {
  padding: 24px 28px 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.content-card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.content-card-subtitle {
  font-size: 13px;
  color: #94a3b8;
}

.content-card-badge {
  font-size: 13px;
  color: #6366f1;
  background: rgba(99, 102, 241, 0.1);
  padding: 4px 12px;
  border-radius: 20px;
  font-weight: 500;
}

.content-card-body {
  padding: 24px 28px 28px;
}

/* ── Empty State ── */
.empty-state {
  text-align: center;
  padding: 48px 0;
  color: #94a3b8;
}

.empty-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 14px;
  margin: 0;
}

/* ── Award Stats ── */
.award-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.award-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.award-row-tag {
  width: 90px;
  text-align: center;
  padding: 6px 10px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

.award-row-bar {
  flex: 1;
  height: 28px;
  background: #f1f5f9;
  border-radius: 8px;
  overflow: hidden;
}

.award-row-fill {
  height: 100%;
  border-radius: 8px;
  transition: width 600ms cubic-bezier(0.4, 0, 0.2, 1);
  min-width: 4px;
}

.award-row-count {
  width: 55px;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  font-variant-numeric: tabular-nums;
}

/* ── Level Distribution ── */
.distribution-chart {
  display: flex;
  align-items: center;
  gap: 32px;
}

.pie-chart-wrapper {
  position: relative;
  width: 160px;
  height: 160px;
  flex-shrink: 0;
}

.pie-chart {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  position: relative;
  overflow: hidden;
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: #fff;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.pie-center-value {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.2;
}

.pie-center-label {
  font-size: 12px;
  color: #94a3b8;
}

.distribution-legend {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 4px;
  flex-shrink: 0;
}

.legend-name {
  font-size: 14px;
  color: #475569;
  flex: 1;
}

.legend-count {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  width: 50px;
  text-align: right;
}

.legend-percent {
  font-size: 13px;
  color: #94a3b8;
  width: 45px;
  text-align: right;
}

/* ── Category Distribution ── */
.category-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.category-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-row-info {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100px;
  flex-shrink: 0;
}

.category-dot {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  flex-shrink: 0;
}

.category-name {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.category-row-bar {
  flex: 1;
  height: 24px;
  background: #f1f5f9;
  border-radius: 6px;
  overflow: hidden;
}

.category-row-fill {
  height: 100%;
  border-radius: 6px;
  transition: width 600ms cubic-bezier(0.4, 0, 0.2, 1);
  min-width: 4px;
  opacity: 0.85;
}

.category-row-stats {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100px;
  flex-shrink: 0;
}

.category-count {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  width: 45px;
  text-align: right;
}

.category-percent {
  font-size: 13px;
  color: #94a3b8;
  width: 45px;
  text-align: right;
}

/* ── Ranking Table ── */
.ranking-table {
  border-radius: 8px;
  overflow: hidden;
}

.rank-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  color: #94a3b8;
  background: #f1f5f9;
}

.rank-top {
  background: linear-gradient(135deg, #6366f1, #a855f7);
  color: #fff;
}

.reg-bar-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.reg-bar {
  flex: 1;
  height: 20px;
  background: #f1f5f9;
  border-radius: 6px;
  overflow: hidden;
}

.reg-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #6366f1, #818cf8);
  border-radius: 6px;
  transition: width 600ms cubic-bezier(0.4, 0, 0.2, 1);
  min-width: 4px;
}

.reg-count {
  font-size: 14px;
  font-weight: 600;
  color: #6366f1;
  width: 35px;
  text-align: right;
  font-variant-numeric: tabular-nums;
}

.award-count-value {
  font-weight: 600;
  color: #f59e0b;
  font-variant-numeric: tabular-nums;
}

/* ── Responsive ── */
@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-grid--two {
    grid-template-columns: 1fr;
  }

  .distribution-chart {
    flex-direction: column;
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
