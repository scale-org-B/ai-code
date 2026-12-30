<template>
  <div id="opsDashboardPage">
    <section class="ops-hero">
      <div class="hero-copy">
        <div class="eyebrow">AI Code Operations</div>
        <h1>生成运营驾驶舱</h1>
        <p>用命令中心的方式观察应用规模、部署转化、公开内容和 AI 生成任务健康状态。</p>
      </div>
      <div class="hero-actions">
        <RouterLink to="/admin/taskHistory">
          <a-button class="ghost-button">查看任务历史</a-button>
        </RouterLink>
        <a-button class="primary-button" :loading="loading" @click="fetchSummary">刷新数据</a-button>
      </div>
    </section>

    <a-alert
      v-if="loadError"
      :message="loadError"
      type="error"
      show-icon
      class="status-alert"
    />

    <a-spin :spinning="loading">
      <section class="metric-board">
        <article class="metric-card stripe-red">
          <div class="metric-topline">
            <span>应用总数</span>
            <small>Scale</small>
          </div>
          <strong>{{ summary?.totalAppCount ?? 0 }}</strong>
          <p>平台累计创建应用</p>
        </article>
        <article class="metric-card stripe-green">
          <div class="metric-topline">
            <span>已部署应用</span>
            <small>{{ formatPercent(summary?.deployedRate) }}</small>
          </div>
          <strong>{{ summary?.deployedAppCount ?? 0 }}</strong>
          <p>存在部署标识的应用</p>
        </article>
        <article class="metric-card stripe-yellow">
          <div class="metric-topline">
            <span>公开应用</span>
            <small>{{ formatPercent(summary?.publicRate) }}</small>
          </div>
          <strong>{{ summary?.publicAppCount ?? 0 }}</strong>
          <p>可被推荐或公开展示</p>
        </article>
        <article class="metric-card stripe-blue">
          <div class="metric-topline">
            <span>活跃任务</span>
            <small>{{ (summary?.activeGenerationTaskCount ?? 0) > 0 ? 'Running' : 'Idle' }}</small>
          </div>
          <strong>{{ summary?.activeGenerationTaskCount ?? 0 }}</strong>
          <p>当前内存中的生成任务</p>
        </article>
      </section>

      <section class="insight-grid">
        <article class="command-card">
          <div class="panel-title">
            <div>
              <div class="eyebrow">Signals</div>
              <h2>运营健康提示</h2>
            </div>
          </div>
          <div v-if="summary?.healthSignals?.length" class="signal-list">
            <div
              v-for="item in summary.healthSignals"
              :key="`${item.level}-${item.title}`"
              class="signal-item"
              :class="getSignalClass(item.level)"
            >
              <div class="signal-marker" />
              <div class="signal-main">
                <div class="signal-title-row">
                  <span>{{ item.title }}</span>
                  <em>{{ item.valueText }}</em>
                </div>
                <p>{{ item.description }}</p>
              </div>
            </div>
          </div>
          <a-empty v-else description="暂无健康提示" />
        </article>

        <article class="command-card">
          <div class="panel-title">
            <div>
              <div class="eyebrow">Code gen</div>
              <h2>代码生成类型分布</h2>
            </div>
          </div>
          <div v-if="summary?.codeGenTypeStats?.length" class="type-list">
            <div
              v-for="item in summary.codeGenTypeStats"
              :key="item.code"
              class="type-item"
            >
              <div class="type-main">
                <span>{{ item.name || item.code }}</span>
                <em>{{ item.count ?? 0 }} 个应用</em>
              </div>
              <div class="type-bar">
                <div class="type-bar-inner" :style="{ width: `${getTypePercent(item.count)}%` }" />
              </div>
            </div>
          </div>
          <a-empty v-else description="暂无类型数据" />
        </article>
      </section>

      <section class="task-grid">
        <article class="command-card full-card">
          <div class="panel-title">
            <div>
              <div class="eyebrow">Runtime</div>
              <h2>活跃生成任务</h2>
            </div>
            <span class="count-pill">{{ summary?.activeGenerationTasks?.length ?? 0 }} 个任务</span>
          </div>
          <a-table
            :columns="taskColumns"
            :data-source="summary?.activeGenerationTasks ?? []"
            :pagination="false"
            :row-key="getTaskRowKey"
            size="small"
            :scroll="{ x: 980 }"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.dataIndex === 'taskType'">
                <span class="code-pill">{{ record.taskType || 'unknown' }}</span>
              </template>
              <template v-else-if="column.dataIndex === 'runningSeconds'">
                {{ formatDuration(record.runningSeconds) }}
              </template>
              <template v-else-if="column.dataIndex === 'startTimeMillis'">
                {{ formatTimestamp(record.startTimeMillis) }}
              </template>
              <template v-else-if="column.dataIndex === 'attentionRequired'">
                <span class="status-pill" :class="record.attentionRequired ? 'status-canceled' : 'status-success'">
                  {{ record.attentionRequired ? '需关注' : '正常' }}
                </span>
              </template>
            </template>
          </a-table>
        </article>

        <article class="command-card full-card">
          <div class="panel-title">
            <div>
              <div class="eyebrow">Recent</div>
              <h2>最近生成历史</h2>
            </div>
            <RouterLink to="/admin/taskHistory">
              <a-button class="ghost-button small-button">打开历史中心</a-button>
            </RouterLink>
          </div>
          <a-table
            :columns="historyColumns"
            :data-source="summary?.recentGenerationTaskHistories ?? []"
            :pagination="false"
            :row-key="getHistoryRowKey"
            size="small"
            :scroll="{ x: 1040 }"
          >
            <template #bodyCell="{ column, record }">
              <template v-if="column.dataIndex === 'status'">
                <span class="status-pill" :class="`status-${record.status || 'unknown'}`">
                  {{ formatHistoryStatus(record.status) }}
                </span>
              </template>
              <template v-else-if="column.dataIndex === 'taskType'">
                <span class="code-pill">{{ record.taskType || 'unknown' }}</span>
              </template>
              <template v-else-if="column.dataIndex === 'durationSeconds'">
                {{ formatDuration(record.durationSeconds) }}
              </template>
              <template v-else-if="column.dataIndex === 'startTime'">
                {{ formatTime(record.startTime) || '-' }}
              </template>
              <template v-else-if="column.dataIndex === 'errorMessage'">
                <a-tooltip v-if="record.errorMessage" :title="record.errorMessage">
                  <span class="error-text">{{ record.errorMessage }}</span>
                </a-tooltip>
                <span v-else class="muted-text">-</span>
              </template>
            </template>
          </a-table>
        </article>
      </section>

      <section class="runtime-strip">
        <div class="runtime-item">
          <span>团队应用</span>
          <strong>{{ summary?.teamAppCount ?? 0 }}</strong>
          <small>{{ formatPercent(summary?.teamRate) }}</small>
        </div>
        <div class="runtime-item">
          <span>Java 版本</span>
          <strong>{{ summary?.javaVersion || '-' }}</strong>
          <small>Runtime</small>
        </div>
        <div class="runtime-item">
          <span>操作系统</span>
          <strong>{{ summary?.osName || '-' }}</strong>
          <small>Host</small>
        </div>
        <div class="runtime-item">
          <span>服务端时间</span>
          <strong>{{ formatTime(summary?.serverTime) }}</strong>
          <small>Last sync</small>
        </div>
      </section>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { message } from 'ant-design-vue'
import { getOpsDashboardSummary } from '@/api/opsDashboardController'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const loadError = ref('')
const summary = ref<API.OpsDashboardVO>()

const maxTypeCount = computed(() => {
  const countList = summary.value?.codeGenTypeStats?.map((item) => item.count ?? 0) ?? []
  return Math.max(...countList, 1)
})

const taskColumns = [
  {
    title: '应用 ID',
    dataIndex: 'appId',
    width: 130,
  },
  {
    title: '任务类型',
    dataIndex: 'taskType',
    width: 150,
  },
  {
    title: '用户 ID',
    dataIndex: 'userId',
    width: 170,
  },
  {
    title: '运行时长',
    dataIndex: 'runningSeconds',
    width: 120,
  },
  {
    title: '内容长度',
    dataIndex: 'partialContentLength',
    width: 120,
  },
  {
    title: '开始时间',
    dataIndex: 'startTimeMillis',
    width: 180,
  },
  {
    title: '状态',
    dataIndex: 'attentionRequired',
    width: 100,
  },
]

const historyColumns = [
  {
    title: '应用 ID',
    dataIndex: 'appId',
    width: 130,
  },
  {
    title: '任务类型',
    dataIndex: 'taskType',
    width: 150,
  },
  {
    title: '用户 ID',
    dataIndex: 'userId',
    width: 170,
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 110,
  },
  {
    title: '耗时',
    dataIndex: 'durationSeconds',
    width: 110,
  },
  {
    title: '内容长度',
    dataIndex: 'partialContentLength',
    width: 120,
  },
  {
    title: '开始时间',
    dataIndex: 'startTime',
    width: 180,
  },
  {
    title: '错误信息',
    dataIndex: 'errorMessage',
  },
]

const getTypePercent = (count?: number) => {
  return Math.max(((count ?? 0) / maxTypeCount.value) * 100, 4)
}

const formatPercent = (rate?: number) => `${rate ?? 0}%`

const formatDuration = (seconds?: number) => {
  const totalSeconds = Math.max(seconds ?? 0, 0)
  const hours = Math.floor(totalSeconds / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const restSeconds = totalSeconds % 60
  if (hours > 0) {
    return `${hours}h ${minutes}m`
  }
  if (minutes > 0) {
    return `${minutes}m ${restSeconds}s`
  }
  return `${restSeconds}s`
}

const formatTimestamp = (timeMillis?: number) => {
  if (!timeMillis) {
    return '-'
  }
  return formatTime(new Date(timeMillis).toISOString())
}

const getTaskRowKey = (record: API.ActiveGenerationTask) => {
  return `${record.appId || 'task'}-${record.startTimeMillis || 0}`
}

const getHistoryRowKey = (record: API.GenerationTaskHistoryVO) => {
  return record.id || `${record.appId || 'history'}-${record.startTime || ''}`
}

const formatHistoryStatus = (status?: string) => {
  const textMap: Record<string, string> = {
    running: '运行中',
    success: '成功',
    failed: '失败',
    canceled: '已取消',
  }
  return textMap[status || ''] || '未知'
}

const getSignalClass = (level?: string) => {
  return `signal-${level || 'info'}`
}

const fetchSummary = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const res = await getOpsDashboardSummary()
    if (res.data.code === 0 && res.data.data) {
      summary.value = res.data.data
    } else {
      loadError.value = res.data.message || '获取运营概览失败'
      message.error(loadError.value)
    }
  } catch (error) {
    console.error('获取运营概览失败:', error)
    loadError.value = '获取运营概览失败，请稍后重试'
    message.error(loadError.value)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchSummary()
})
</script>

<style scoped>
#opsDashboardPage {
  min-height: calc(100vh - 64px);
  padding: 28px;
  color: #f4f4f6;
  background:
    linear-gradient(135deg, rgba(255, 87, 87, 0.18), transparent 28%),
    radial-gradient(circle at 85% 8%, rgba(87, 193, 255, 0.14), transparent 30%),
    #07080a;
  font-feature-settings: "calt", "kern", "liga", "ss03";
}

.ops-hero,
.metric-board,
.insight-grid,
.task-grid,
.runtime-strip {
  max-width: 1240px;
  margin-right: auto;
  margin-left: auto;
}

.ops-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;
  padding: 34px 0 26px;
}

.hero-copy h1 {
  margin: 8px 0;
  color: #ffffff;
  font-size: 48px;
  font-weight: 600;
  line-height: 1.08;
}

.hero-copy p {
  max-width: 680px;
  margin: 0;
  color: rgba(255, 255, 255, 0.68);
  font-size: 16px;
  line-height: 1.7;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.eyebrow {
  color: #ff6161;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.primary-button {
  border: 0;
  border-radius: 8px;
  background: #ffffff;
  color: #000000;
  font-weight: 600;
}

.ghost-button {
  border-color: rgba(255, 255, 255, 0.16);
  border-radius: 8px;
  background: #101111;
  color: #ffffff;
}

.small-button {
  height: 30px;
  padding: 0 12px;
  font-size: 12px;
}

.status-alert {
  max-width: 1240px;
  margin: 0 auto 18px;
}

.metric-board {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.metric-card,
.command-card,
.runtime-item {
  border: 1px solid #242728;
  background: rgba(13, 13, 13, 0.92);
}

.metric-card {
  position: relative;
  min-height: 156px;
  overflow: hidden;
  padding: 18px;
  border-radius: 14px;
}

.metric-card::before {
  position: absolute;
  top: 0;
  right: 0;
  left: 0;
  height: 3px;
  content: "";
}

.stripe-red::before {
  background: linear-gradient(90deg, #ff6161, #a1131a);
}

.stripe-green::before {
  background: #59d499;
}

.stripe-yellow::before {
  background: #ffc533;
}

.stripe-blue::before {
  background: #57c1ff;
}

.metric-topline {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #9c9c9d;
  font-size: 13px;
}

.metric-topline small {
  color: rgba(255, 255, 255, 0.68);
}

.metric-card strong {
  display: block;
  margin: 20px 0 10px;
  color: #ffffff;
  font-size: 40px;
  line-height: 1;
}

.metric-card p {
  margin: 0;
  color: #9c9c9d;
  font-size: 13px;
}

.insight-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr);
  gap: 16px;
}

.task-grid {
  display: grid;
  gap: 16px;
  margin-top: 16px;
}

.command-card {
  padding: 20px;
  border-radius: 14px;
}

.panel-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.panel-title h2 {
  margin: 6px 0 0;
  color: #ffffff;
  font-size: 20px;
  font-weight: 600;
}

.count-pill,
.code-pill,
.status-pill {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.count-pill {
  min-height: 26px;
  padding: 3px 10px;
  color: #cdcdcd;
  background: #101111;
}

.signal-list,
.type-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.signal-item {
  display: grid;
  grid-template-columns: 8px minmax(0, 1fr);
  gap: 12px;
  padding: 13px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  background: #101111;
}

.signal-marker {
  width: 8px;
  min-height: 100%;
  border-radius: 999px;
  background: #57c1ff;
}

.signal-success .signal-marker {
  background: #59d499;
}

.signal-warning .signal-marker {
  background: #ffc533;
}

.signal-processing .signal-marker {
  background: #57c1ff;
}

.signal-title-row,
.type-main {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #ffffff;
  font-weight: 600;
}

.signal-title-row em,
.type-main em {
  color: #9c9c9d;
  font-style: normal;
  font-weight: 500;
}

.signal-main p {
  margin: 7px 0 0;
  color: #9c9c9d;
  line-height: 1.6;
}

.type-item {
  padding: 13px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  background: #101111;
}

.type-bar {
  height: 9px;
  margin-top: 12px;
  overflow: hidden;
  border-radius: 999px;
  background: #18191a;
}

.type-bar-inner {
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #ff6161, #57c1ff);
  transition: width 0.3s ease;
}

.code-pill,
.status-pill {
  min-height: 24px;
  padding: 2px 9px;
}

.code-pill {
  border: 1px solid rgba(87, 193, 255, 0.28);
  color: #57c1ff;
  background: rgba(87, 193, 255, 0.13);
}

.status-running {
  color: #57c1ff;
  background: rgba(87, 193, 255, 0.14);
}

.status-success {
  color: #59d499;
  background: rgba(89, 212, 153, 0.14);
}

.status-failed {
  color: #ff6161;
  background: rgba(255, 97, 97, 0.14);
}

.status-canceled {
  color: #ffc533;
  background: rgba(255, 197, 51, 0.14);
}

.runtime-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 1px;
  margin-top: 16px;
  overflow: hidden;
  border: 1px solid #242728;
  border-radius: 14px;
  background: #242728;
}

.runtime-item {
  min-width: 0;
  padding: 16px;
}

.runtime-item span,
.runtime-item small {
  display: block;
  color: #9c9c9d;
  font-size: 12px;
}

.runtime-item strong {
  display: block;
  margin: 7px 0;
  overflow: hidden;
  color: #ffffff;
  font-size: 15px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.error-text {
  display: inline-block;
  max-width: 260px;
  overflow: hidden;
  color: #ff6161;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
}

.muted-text {
  color: #6a6b6c;
}

:deep(.ant-table),
:deep(.ant-table-cell),
:deep(.ant-pagination-total-text) {
  color: rgba(255, 255, 255, 0.72);
}

:deep(.ant-table-wrapper .ant-table) {
  background: transparent;
}

:deep(.ant-table-thead > tr > th) {
  border-bottom: 1px solid #242728;
  background: #101111 !important;
  color: #9c9c9d !important;
}

:deep(.ant-table-tbody > tr > td) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  background: #0d0d0d;
}

:deep(.ant-table-tbody > tr:hover > td) {
  background: #121212 !important;
}

:deep(.ant-empty-description) {
  color: #9c9c9d;
}

@media (max-width: 1100px) {
  .metric-board,
  .runtime-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .insight-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  #opsDashboardPage {
    padding: 18px;
  }

  .ops-hero {
    flex-direction: column;
  }

  .hero-copy h1 {
    font-size: 34px;
  }

  .metric-board,
  .runtime-strip {
    grid-template-columns: 1fr;
  }
}
</style>
