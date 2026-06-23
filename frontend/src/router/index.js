import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue')
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/login',
    children: [
      // 学生路由 - 组员A在此添加
      // { path: 'student/...', component: () => import('@/views/student/...') },

      // 教师路由 - 组员B在此添加
      // { path: 'teacher/...', component: () => import('@/views/teacher/...') },

      // 管理员路由 - 组员C在此添加
      // { path: 'admin/...', component: () => import('@/views/admin/...') },

      // 竞赛负责人路由
      { path: 'manager', redirect: '/manager/competitions' },
      { path: 'manager/competitions', component: () => import('@/views/manager/CompetitionList.vue') },
      { path: 'manager/competition/create', component: () => import('@/views/manager/CompetitionForm.vue') },
      { path: 'manager/competition/edit/:id', component: () => import('@/views/manager/CompetitionForm.vue') },
      { path: 'manager/registrations', component: () => import('@/views/manager/RegistrationList.vue') },
      { path: 'manager/notifications', component: () => import('@/views/manager/NotificationList.vue') },
      { path: 'manager/notification/create', component: () => import('@/views/manager/NotificationForm.vue') },
      { path: 'manager/notification/edit/:id', component: () => import('@/views/manager/NotificationForm.vue') },

      // 成绩管理路由
      { path: 'manager/scores', component: () => import('@/views/manager/ScoreList.vue') },
      { path: 'manager/score/create', component: () => import('@/views/manager/ScoreForm.vue') },
      { path: 'manager/score/edit/:id', component: () => import('@/views/manager/ScoreForm.vue') },
      { path: 'manager/score/import', component: () => import('@/views/manager/ScoreImport.vue') },

      // 获奖管理路由
      { path: 'manager/awards', component: () => import('@/views/manager/AwardList.vue') },

      // 数据统计路由
      { path: 'manager/statistics', component: () => import('@/views/manager/Statistics.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 未登录跳转登录页
router.beforeEach((to, from, next) => {
  if (to.path !== '/login' && !getToken()) {
    next('/login')
  } else {
    next()
  }
})

export default router
