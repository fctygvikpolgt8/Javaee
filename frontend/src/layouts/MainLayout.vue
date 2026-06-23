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
</script>

<template>
  <el-container style="height: 100vh">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" style="background-color: #304156">
      <div style="height: 60px; display: flex; align-items: center; justify-content: center; color: #fff; font-size: 18px; font-weight: bold;">
        <span v-if="!isCollapse">竞赛管理系统</span>
        <span v-else>竞赛</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <!-- 学生菜单 - 组员A添加 -->
        <!--
        <el-menu-item index="/student/home">
          <el-icon><HomeFilled /></el-icon>
          <span>学生首页</span>
        </el-menu-item>
        -->

        <!-- 教师菜单 - 组员B添加 -->

        <!-- 管理员菜单 - 组员C添加 -->

        <!-- 竞赛负责人菜单 -->
        <el-sub-menu index="/manager">
          <template #title>
            <el-icon><Trophy /></el-icon>
            <span>竞赛管理</span>
          </template>
          <el-menu-item index="/manager/competitions">竞赛列表</el-menu-item>
          <el-menu-item index="/manager/registrations">
            <el-icon><List /></el-icon>
            <span>报名查看</span>
          </el-menu-item>
          <el-menu-item index="/manager/notifications">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
          <el-menu-item index="/manager/scores">
            <el-icon><Medal /></el-icon>
            <span>成绩管理</span>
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
    <el-container>
      <!-- 顶部栏 -->
      <el-header style="display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee; background: #fff;">
        <el-button :icon="isCollapse ? 'Expand' : 'Fold'" @click="isCollapse = !isCollapse" link />
        <div style="display: flex; align-items: center; gap: 16px;">
          <span>{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
          <el-button type="danger" link @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <!-- 页面内容 -->
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
