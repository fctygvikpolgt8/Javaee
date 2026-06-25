<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Trophy, List, Bell, Medal, TrophyBase, DataLine } from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const isCollapse = ref(false)

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const userInitial = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || '?'
  return name.charAt(0).toUpperCase()
})
</script>

<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '72px' : '240px'" class="layout-sidebar">
      <!-- Logo / Brand -->
      <div class="sidebar-header">
        <div class="brand-mark">
          <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
            <rect width="28" height="28" rx="8" fill="url(#logo-grad)" />
            <path d="M8 14l4 4 8-8" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" />
            <defs>
              <linearGradient id="logo-grad" x1="0" y1="0" x2="28" y2="28">
                <stop stop-color="#6366f1" />
                <stop offset="1" stop-color="#a855f7" />
              </linearGradient>
            </defs>
          </svg>
        </div>
        <transition name="fade-text">
          <span v-if="!isCollapse" class="brand-text">竞赛管理系统</span>
        </transition>
      </div>

      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        background-color="transparent"
        text-color="#94a3b8"
        active-text-color="#ffffff"
        :collapse-transition="false"
        router
        class="sidebar-menu"
      >
        <!-- 竞赛负责人菜单 -->
        <el-sub-menu index="/manager">
          <template #title>
            <el-icon><Trophy /></el-icon>
            <span>竞赛负责人</span>
          </template>
          <el-menu-item index="/manager/competitions">
            <el-icon><List /></el-icon>
            <span>竞赛管理</span>
          </el-menu-item>
          <el-menu-item index="/manager/registrations">
            <el-icon><List /></el-icon>
            <span>报名查看</span>
          </el-menu-item>
          <el-menu-item index="/manager/notifications">
            <el-icon><Bell /></el-icon>
            <span>公告查看</span>
          </el-menu-item>
          <el-menu-item index="/manager/scores">
            <el-icon><Medal /></el-icon>
            <span>成绩查看</span>
          </el-menu-item>
          <el-menu-item index="/manager/awards">
            <el-icon><TrophyBase /></el-icon>
            <span>获奖管理</span>
          </el-menu-item>
          <el-menu-item index="/manager/statistics">
            <el-icon><DataLine /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <!-- 右侧内容区 -->
    <el-container class="main-wrapper">
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-button
            class="collapse-btn"
            :icon="isCollapse ? 'Expand' : 'Fold'"
            @click="isCollapse = !isCollapse"
            link
          />
        </div>
        <div class="header-right">
          <div class="user-avatar">{{ userInitial }}</div>
          <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
          <el-button type="danger" link class="logout-btn" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <!-- 页面内容 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

/* ── Sidebar ── */
.layout-sidebar {
  background: #1e293b;
  display: flex;
  flex-direction: column;
  transition: width var(--transition-base) ease;
  overflow: hidden;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.sidebar-header {
  height: 72px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px;
  background: rgba(0, 0, 0, 0.15);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  flex-shrink: 0;
}

.brand-mark {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-text {
  font-size: 17px;
  font-weight: 700;
  color: #f1f5f9;
  white-space: nowrap;
  letter-spacing: -0.01em;
}

.sidebar-menu {
  flex: 1;
  border-right: none !important;
  padding: 12px 8px;
}

/* Override Element Plus submenu and menu items */
.sidebar-menu :deep(.el-sub-menu__title) {
  border-radius: 8px;
  margin-bottom: 4px;
  height: 48px;
  line-height: 48px;
  font-weight: 500;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
}

.sidebar-menu :deep(.el-menu-item) {
  border-radius: 8px;
  margin-bottom: 2px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: rgba(99, 102, 241, 0.2) !important;
  color: #fff !important;
  font-weight: 600;
  position: relative;
}

.sidebar-menu :deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  bottom: 8px;
  width: 3px;
  background: linear-gradient(180deg, #6366f1, #a855f7);
  border-radius: 0 2px 2px 0;
}

/* ── Header ── */
.layout-header {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #fff;
  border-bottom: 1px solid #f1f5f9;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.03);
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 22px;
  color: #64748b;
  transition: color var(--transition-fast);
}

.collapse-btn:hover {
  color: #1e293b;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  flex-shrink: 0;
}

.user-name {
  font-size: 15px;
  font-weight: 500;
  color: #1e293b;
}

.logout-btn {
  font-size: 14px;
  margin-left: 4px;
}

/* ── Main Content ── */
.main-wrapper {
  background: var(--page-bg, #f8fafc);
  overflow: hidden;
}

.layout-main {
  padding: 0;
  overflow-y: auto;
  background: var(--page-bg, #f8fafc);
}

/* ── Transitions ── */
.fade-text-enter-active {
  transition: opacity 200ms ease 100ms;
}
.fade-text-leave-active {
  transition: opacity 100ms ease;
}
.fade-text-enter-from,
.fade-text-leave-to {
  opacity: 0;
}
</style>
