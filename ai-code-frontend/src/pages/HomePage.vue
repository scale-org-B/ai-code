<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { addApp, listMyAppByPage } from '@/api/appController'
import { listMyTeamAppByPage } from '@/api/appUserController'
import { likeApp, unlikeApp } from '@/api/thumbController'
import { getDeployUrl } from '@/config/env'
import { useLoginUserStore } from '@/stores/loginUser'
import AppCard from '@/components/AppCard.vue'
import { getAppIdForApi } from '@/utils/appIdUtils'

const router = useRouter()
const loginUserStore = useLoginUserStore()

const userPrompt = ref('')
const creating = ref(false)
const myApps = ref<API.AppVO[]>([])
const teamApps = ref<API.AppVO[]>([])

const myAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

const teamAppsPage = reactive({
  current: 1,
  pageSize: 6,
  total: 0,
})

const promptTemplates = [
  {
    title: '个人作品集',
    prompt: '创建一个暗色高级感个人作品集网站，包含项目展示、技能介绍、联系入口和响应式布局。',
  },
  {
    title: '企业官网',
    prompt: '设计一个专业的企业官网，包含公司介绍、产品服务、团队介绍、客户案例和联系表单。',
  },
  {
    title: '活动报名页',
    prompt: '生成一个活动报名落地页，包含活动亮点、议程、讲师介绍、报名表单和移动端适配。',
  },
]

const setPrompt = (prompt: string) => {
  userPrompt.value = prompt
}

const createApp = async () => {
  if (!userPrompt.value.trim()) {
    message.warning('请输入应用描述')
    return
  }

  if (!loginUserStore.loginUser.id) {
    message.warning('请先登录')
    await router.push('/user/login')
    return
  }

  creating.value = true
  try {
    const res = await addApp({
      initPrompt: userPrompt.value,
    })

    if (res.data.code === 0 && res.data.data) {
      message.success('应用创建成功')
      await router.push(`/app/chat/${String(res.data.data)}`)
    } else {
      message.error(res.data.message ? `创建失败：${res.data.message}` : '创建失败，请检查 AI 配置')
    }
  } catch (error) {
    const errorMessage = error instanceof Error ? error.message : ''
    message.error(errorMessage || '创建失败，请稍后重试')
  } finally {
    creating.value = false
  }
}

const loadMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
    return
  }

  const res = await listMyAppByPage({
    pageNum: myAppsPage.current,
    pageSize: myAppsPage.pageSize,
    sortField: 'createTime',
    sortOrder: 'desc',
  })

  if (res.data.code === 0 && res.data.data) {
    myApps.value = res.data.data.records || []
    myAppsPage.total = res.data.data.totalRow || 0
  }
}

const loadTeamApps = async () => {
  if (!loginUserStore.loginUser.id) {
    return
  }

  const res = await listMyTeamAppByPage({
    pageNum: teamAppsPage.current,
    pageSize: teamAppsPage.pageSize,
    sortField: 'createTime',
    sortOrder: 'desc',
  })

  if (res.data.code === 0 && res.data.data) {
    teamApps.value = res.data.data.records || []
    teamAppsPage.total = res.data.data.totalRow || 0
  }
}

const viewChat = (appId: string | number | undefined) => {
  if (appId) {
    router.push(`/app/chat/${appId}?view=1`)
  }
}

const viewWork = (app: API.AppVO) => {
  if (app.deployKey) {
    window.open(getDeployUrl(app.deployKey), '_blank')
  }
}

const viewTeamManagement = (appId: string | number | undefined) => {
  if (appId) {
    router.push(`/app/detail/${appId}`)
  }
}

const handleLike = async (appId: string | number | undefined, liked: boolean) => {
  if (!appId) {
    message.error('应用 ID 无效')
    return
  }

  const safeAppId = getAppIdForApi(appId)
  if (!safeAppId) {
    message.error('应用 ID 无效')
    return
  }

  const res = liked
    ? await likeApp({ appId: safeAppId })
    : await unlikeApp({ appId: safeAppId })

  if (res.data.code === 0 && res.data.data === true) {
    message.success(liked ? '点赞成功' : '取消点赞成功')
    await Promise.all([loadMyApps(), loadTeamApps()])
  } else {
    message.error('操作失败，请稍后重试')
  }
}

onMounted(() => {
  loadMyApps()
  loadTeamApps()
})
</script>

<template>
  <main id="homePage">
    <section class="hero-section">
      <div class="hero-content">
        <p class="eyebrow">Built for makers</p>
        <h1>语言模型与你一起，把需求变成应用。</h1>
        <p class="hero-subtitle">
          用一句话描述产品想法，AI Code 会帮你进入对话式生成流程，持续补全页面、接口和部署产物。
        </p>
      </div>
      <div class="hero-orbit" aria-hidden="true">
        <span>AI</span>
      </div>
    </section>

    <section class="composer-card">
      <a-textarea
        v-model:value="userPrompt"
        placeholder="例如：帮我生成一个带登录、数据看板和权限管理的后台系统..."
        :rows="4"
        :maxlength="1000"
        class="prompt-input"
      />
      <div class="input-actions">
        <div class="template-list">
          <button
            v-for="item in promptTemplates"
            :key="item.title"
            type="button"
            class="template-btn"
            @click="setPrompt(item.prompt)"
          >
            {{ item.title }}
          </button>
        </div>
        <button type="button" class="submit-btn" :disabled="creating" @click="createApp">
          {{ creating ? '创建中...' : '开始生成' }}
        </button>
      </div>
    </section>

    <section v-if="loginUserStore.loginUser.id" class="work-section">
      <div class="section-header">
        <div>
          <p class="section-kicker">Workspace</p>
          <h2>我的作品</h2>
        </div>
      </div>
      <div class="app-grid">
        <AppCard
          v-for="app in myApps"
          :key="app.id"
          :app="app"
          @view-chat="viewChat"
          @view-work="viewWork"
          @team-management="viewTeamManagement"
          @like="handleLike"
        />
        <div v-if="myApps.length === 0" class="empty-state">
          <strong>还没有应用</strong>
          <span>输入一个想法，让第一个项目从这里开始。</span>
        </div>
      </div>
      <a-pagination
        v-if="myAppsPage.total > 0"
        v-model:current="myAppsPage.current"
        v-model:page-size="myAppsPage.pageSize"
        :total="myAppsPage.total"
        :show-size-changer="false"
        class="pagination-wrapper"
        @change="loadMyApps"
      />
    </section>

    <section v-if="loginUserStore.loginUser.id && teamApps.length > 0" class="work-section">
      <div class="section-header">
        <div>
          <p class="section-kicker">Collaboration</p>
          <h2>我的团队</h2>
        </div>
      </div>
      <div class="app-grid">
        <AppCard
          v-for="app in teamApps"
          :key="app.id"
          :app="app"
          @view-chat="viewChat"
          @view-work="viewWork"
          @team-management="viewTeamManagement"
          @like="handleLike"
        />
      </div>
    </section>
  </main>
</template>

<style scoped>
#homePage {
  position: relative;
  min-height: calc(100vh - 64px);
  padding: 48px clamp(20px, 5vw, 72px) 80px;
  color: var(--app-text);
  background:
    radial-gradient(circle at 12% 12%, rgba(86, 119, 255, 0.2), transparent 30%),
    radial-gradient(circle at 82% 16%, rgba(102, 225, 255, 0.14), transparent 26%),
    linear-gradient(180deg, #050609, #080a10 54%, #050609);
  overflow: hidden;
}

#homePage::before {
  position: fixed;
  inset: 0;
  pointer-events: none;
  content: "";
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.032) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.032) 1px, transparent 1px);
  background-size: 76px 76px;
  mask-image: linear-gradient(180deg, black, transparent 78%);
}

.hero-section,
.composer-card,
.work-section {
  position: relative;
  z-index: 1;
  max-width: 1180px;
  margin: 0 auto;
}

.hero-section {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  gap: 52px;
  align-items: center;
  padding: 62px 0 44px;
}

.eyebrow,
.section-kicker {
  margin: 0 0 14px;
  color: var(--app-accent);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.hero-content h1 {
  max-width: 820px;
  margin: 0;
  font-size: clamp(48px, 7vw, 92px);
  font-weight: 760;
  line-height: 0.98;
  letter-spacing: -0.065em;
}

.hero-subtitle {
  max-width: 640px;
  margin: 28px 0 0;
  color: var(--app-muted);
  font-size: 18px;
  line-height: 1.8;
}

.hero-orbit {
  display: grid;
  width: 300px;
  height: 300px;
  place-items: center;
  justify-self: end;
  border: 1px solid var(--app-border);
  border-radius: 50%;
  background:
    radial-gradient(circle, rgba(255, 255, 255, 0.16), transparent 58%),
    rgba(255, 255, 255, 0.04);
  box-shadow: inset 0 0 80px rgba(159, 196, 255, 0.1);
}

.hero-orbit span {
  display: grid;
  width: 128px;
  height: 128px;
  place-items: center;
  color: #050609;
  font-size: 44px;
  font-weight: 800;
  border-radius: 36px;
  background: linear-gradient(135deg, #ffffff, #9fc4ff);
}

.composer-card,
.work-section {
  border: 1px solid var(--app-border);
  border-radius: 28px;
  background: rgba(14, 17, 24, 0.76);
  box-shadow: 0 30px 120px rgba(0, 0, 0, 0.34);
  backdrop-filter: blur(20px);
}

.composer-card {
  padding: 22px;
}

.prompt-input {
  color: var(--app-text);
  border: 0;
  background: transparent;
  box-shadow: none;
  resize: none;
  font-size: 16px;
  line-height: 1.7;
}

.prompt-input:focus {
  box-shadow: none;
}

.prompt-input::placeholder {
  color: var(--app-subtle);
}

.input-actions {
  display: flex;
  gap: 16px;
  align-items: center;
  justify-content: space-between;
  padding-top: 18px;
  border-top: 1px solid var(--app-border);
}

.template-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.template-btn {
  height: 36px;
  padding: 0 14px;
  color: var(--app-muted);
  border: 1px solid var(--app-border);
  border-radius: 999px;
  background: var(--app-surface-soft);
  cursor: pointer;
}

.template-btn:hover {
  color: var(--app-text);
  border-color: var(--app-border-strong);
}

.submit-btn {
  min-width: 126px;
  height: 44px;
  padding: 0 24px;
  color: #050609;
  border: 0;
  border-radius: 999px;
  background: #ffffff;
  cursor: pointer;
  font-weight: 700;
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.submit-btn:not(:disabled):hover {
  transform: translateY(-1px);
}

.submit-btn:disabled {
  cursor: not-allowed;
  opacity: 0.62;
}

.work-section {
  padding: 28px;
  margin-top: 28px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24px;
}

.section-header h2 {
  margin: 0;
  font-size: 28px;
  letter-spacing: -0.03em;
}

.app-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.empty-state {
  display: grid;
  gap: 8px;
  min-height: 180px;
  place-items: center;
  padding: 34px;
  color: var(--app-muted);
  text-align: center;
  border: 1px dashed var(--app-border-strong);
  border-radius: 22px;
  background: var(--app-surface-soft);
}

.empty-state strong {
  color: var(--app-text);
  font-size: 18px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 920px) {
  .hero-section {
    grid-template-columns: 1fr;
  }

  .hero-orbit {
    display: none;
  }
}

@media (max-width: 640px) {
  #homePage {
    padding: 32px 16px 56px;
  }

  .input-actions {
    align-items: stretch;
    flex-direction: column;
  }

  .submit-btn {
    width: 100%;
  }
}
</style>
