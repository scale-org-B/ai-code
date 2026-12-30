import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: '首页',
      component: () => import('@/pages/HomePage.vue'),
    },
    {
      path: '/recommend',
      name: '推荐',
      component: () => import('@/pages/RecommendPage.vue'),
    },
    {
      path: '/user/login',
      name: '用户登录',
      component: () => import('@/pages/user/UserLoginPage.vue'),
    },
    {
      path: '/user/profile',
      name: '个人信息',
      component: () => import('@/pages/user/UserProfilePage.vue'),
    },
    {
      path: '/admin/userManage',
      name: '用户管理',
      component: () => import('@/pages/admin/UserManagePage.vue'),
    },
    {
      path: '/admin/appManage',
      name: '应用管理',
      component: () => import('@/pages/admin/AppManagePage.vue'),
    },
    {
      path: '/admin/opsDashboard',
      name: '运营驾驶舱',
      component: () => import('@/pages/admin/OpsDashboardPage.vue'),
    },
    {
      path: '/admin/taskHistory',
      name: '生成任务历史',
      component: () => import('@/pages/admin/GenerationTaskHistoryPage.vue'),
    },
    {
      path: '/app/chat/:id',
      name: '应用对话',
      component: () => import('@/pages/app/AppChatPage.vue'),
    },
    {
      path: '/app/edit/:id',
      name: '编辑应用',
      component: () => import('@/pages/app/AppEditPage.vue'),
    },
    {
      path: '/app/detail/:id',
      name: '应用详情',
      component: () => import('@/pages/app/AppDetailPage.vue'),
    },
    {
      path: '/app/team',
      name: '我的团队',
      component: () => import('@/pages/app/MyTeamPage.vue'),
    },
  ],
})

export default router
