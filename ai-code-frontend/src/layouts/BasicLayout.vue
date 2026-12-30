<template>
  <a-layout class="basic-layout" :class="{ 'admin-layout': isAdminRoute }">
    <!-- 顶部导航栏 -->
    <GlobalHeader />
    <!-- 主要内容区域 -->
    <a-layout-content class="main-content">
      <router-view />
    </a-layout-content>
    <!-- 底部版权信息 -->
    <GlobalFooter />
  </a-layout>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalFooter from '@/components/GlobalFooter.vue'

const route = useRoute()
const isAdminRoute = computed(() => route.path.startsWith('/admin'))
</script>

<style scoped>
.basic-layout {
  background: #07080a;
  min-height: 100vh;
}

.admin-layout {
  background: #07080a;
}

.main-content {
  width: 100%;
  padding: 0;
  background: transparent;
  margin: 0;
  position: relative;
}

/* 添加背景装饰 */
.main-content::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 16% 18%, rgba(255, 97, 97, 0.12) 0%, transparent 32%),
    radial-gradient(circle at 82% 12%, rgba(87, 193, 255, 0.12) 0%, transparent 30%),
    radial-gradient(circle at 50% 86%, rgba(89, 212, 153, 0.08) 0%, transparent 34%);
  pointer-events: none;
  z-index: -1;
}
</style>
