<template>
  <a-layout-header class="header">
    <RouterLink to="/" class="brand">
      <span class="brand-mark">A</span>
      <span class="brand-text">AI Code</span>
    </RouterLink>

    <a-menu
      v-model:selectedKeys="selectedKeys"
      mode="horizontal"
      :items="menuItems"
      class="nav-menu"
      @click="handleMenuClick"
    />

    <div class="user-area">
      <a-dropdown v-if="loginUserStore.loginUser.id">
        <a-space class="user-info">
          <a-avatar :src="loginUserStore.loginUser.userAvatar" class="user-avatar" />
          <span class="username">{{ loginUserStore.loginUser.userName ?? '用户' }}</span>
        </a-space>
        <template #overlay>
          <a-menu class="user-dropdown">
            <a-menu-item @click="goToProfile">
              <UserOutlined />
              个人信息
            </a-menu-item>
            <a-menu-item @click="doLogout">
              <LogoutOutlined />
              退出登录
            </a-menu-item>
          </a-menu>
        </template>
      </a-dropdown>
      <RouterLink v-else to="/user/login" class="login-link">登录</RouterLink>
    </div>
  </a-layout-header>
</template>

<script setup lang="ts">
import { computed, h, ref, watch } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { type MenuProps, message } from 'ant-design-vue'
import {
  DashboardOutlined,
  HistoryOutlined,
  HomeOutlined,
  LogoutOutlined,
  StarOutlined,
  TeamOutlined,
  UserOutlined,
} from '@ant-design/icons-vue'
import { useLoginUserStore } from '@/stores/loginUser'
import { userLogout } from '@/api/userController'

const loginUserStore = useLoginUserStore()
const router = useRouter()
const route = useRoute()
const selectedKeys = ref<string[]>([route.path])

watch(
  () => route.path,
  (path) => {
    selectedKeys.value = [path]
  },
  { immediate: true }
)

const originItems: MenuProps['items'] = [
  {
    key: '/',
    icon: () => h(HomeOutlined),
    label: '首页',
    title: '首页',
  },
  {
    key: '/recommend',
    icon: () => h(StarOutlined),
    label: '推荐',
    title: '推荐',
  },
  {
    key: '/app/team',
    icon: () => h(TeamOutlined),
    label: '团队',
    title: '团队',
  },
  {
    key: '/admin/opsDashboard',
    icon: () => h(DashboardOutlined),
    label: '驾驶舱',
    title: '驾驶舱',
  },
  {
    key: '/admin/taskHistory',
    icon: () => h(HistoryOutlined),
    label: '任务',
    title: '任务',
  },
  {
    key: '/admin/userManage',
    label: '用户',
    title: '用户',
  },
  {
    key: '/admin/appManage',
    label: '应用',
    title: '应用',
  },
]

const menuItems = computed<MenuProps['items']>(() =>
  originItems?.filter((menu) => {
    const menuKey = menu?.key as string
    if (menuKey?.startsWith('/admin')) {
      return loginUserStore.loginUser.userRole === 'admin'
    }
    return true
  })
)

const handleMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  if (key.startsWith('/')) {
    router.push(key)
  }
}

const goToProfile = () => {
  router.push('/user/profile')
}

const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error(`退出登录失败：${res.data.message}`)
  }
}
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 1000;
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr) 220px;
  gap: 16px;
  align-items: center;
  height: 64px;
  padding: 0 clamp(16px, 4vw, 42px);
  border-bottom: 1px solid var(--app-border);
  background: rgba(5, 6, 9, 0.78);
  backdrop-filter: blur(22px);
}

.brand {
  display: inline-flex;
  gap: 10px;
  align-items: center;
  width: max-content;
  color: var(--app-text);
  text-decoration: none;
}

.brand-mark {
  display: inline-grid;
  width: 32px;
  height: 32px;
  place-items: center;
  color: #050609;
  font-weight: 800;
  border-radius: 11px;
  background: linear-gradient(135deg, #ffffff, #a8c7ff);
}

.brand-text {
  font-weight: 700;
  letter-spacing: -0.02em;
}

.nav-menu {
  justify-content: center;
  min-width: 0;
  border: 0;
  background: transparent;
}

.nav-menu :deep(.ant-menu-item) {
  height: 36px;
  padding-inline: 14px;
  margin-inline: 2px;
  color: var(--app-muted);
  line-height: 36px;
  border-radius: 999px;
}

.nav-menu :deep(.ant-menu-item::after) {
  display: none;
}

.nav-menu :deep(.ant-menu-item:hover) {
  color: var(--app-text);
  background: var(--app-surface-soft);
}

.nav-menu :deep(.ant-menu-item-selected) {
  color: #050609;
  background: var(--app-accent-strong);
}

.user-area {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.login-link,
.user-info {
  display: inline-flex;
  align-items: center;
  min-height: 36px;
  padding: 0 14px;
  color: var(--app-text);
  text-decoration: none;
  border: 1px solid var(--app-border);
  border-radius: 999px;
  background: var(--app-surface-soft);
  cursor: pointer;
}

.login-link:hover,
.user-info:hover {
  border-color: var(--app-border-strong);
  background: rgba(255, 255, 255, 0.09);
}

.user-avatar {
  border: 1px solid var(--app-border-strong);
}

.username {
  max-width: 120px;
  overflow: hidden;
  color: var(--app-text);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-dropdown {
  border-radius: 14px;
}

@media (max-width: 840px) {
  .header {
    grid-template-columns: 1fr auto;
  }

  .nav-menu {
    display: none;
  }
}
</style>
