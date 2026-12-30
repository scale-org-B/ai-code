<template>
  <div id="generationTaskHistoryPage">
    <section class="history-hero">
      <div>
        <div class="eyebrow">Command history</div>
        <h1>生成任务历史</h1>
        <p>按应用、用户、任务类型和状态追踪 AI 生成链路，快速定位失败、取消和长耗时任务。</p>
      </div>
      <a-space>
        <RouterLink to="/admin/opsDashboard">
          <a-button class="ghost-button">返回驾驶舱</a-button>
        </RouterLink>
        <a-button class="primary-button" :loading="loading" @click="fetchData">刷新</a-button>
      </a-space>
    </section>

    <section class="filter-panel">
      <a-form layout="inline" :model="searchParams" @finish="doSearch">
        <a-form-item label="应用 ID">
          <a-input v-model:value="searchParams.appId" allow-clear placeholder="输入 appId" />
        </a-form-item>
        <a-form-item label="用户 ID">
          <a-input v-model:value="searchParams.userId" allow-clear placeholder="输入 userId" />
        </a-form-item>
        <a-form-item label="任务类型">
          <a-select
            v-model:value="searchParams.taskType"
            allow-clear
            placeholder="全部类型"
            style="width: 150px"
          >
            <a-select-option value="html">html</a-select-option>
            <a-select-option value="multi_file">multi_file</a-select-option>
            <a-select-option value="vue_project">vue_project</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态">
          <a-select
            v-model:value="searchParams.status"
            allow-clear
            placeholder="全部状态"
            style="width: 140px"
          >
            <a-select-option value="running">运行中</a-select-option>
            <a-select-option value="success">成功</a-select-option>
            <a-select-option value="failed">失败</a-select-option>
            <a-select-option value="canceled">已取消</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button class="primary-button" html-type="submit">搜索</a-button>
            <a-button class="ghost-button" @click="resetSearch">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </section>

    <section class="history-table-card">
      <div class="table-title-row">
        <div>
          <div class="eyebrow">History table</div>
          <h2>任务记录</h2>
        </div>
        <a-tag color="default">{{ total }} 条记录</a-tag>
      </div>
      <a-table
        :columns="columns"
        :data-source="data"
        :loading="loading"
        :pagination="pagination"
        :row-key="getRowKey"
        :custom-row="getCustomRow"
        :scroll="{ x: 1120 }"
        size="middle"
        @change="doTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'taskType'">
            <span class="code-pill">{{ record.taskType || 'unknown' }}</span>
          </template>
          <template v-else-if="column.dataIndex === 'status'">
            <span class="status-pill" :class="`status-${record.status || 'unknown'}`">
              {{ formatHistoryStatus(record.status) }}
            </span>
          </template>
          <template v-else-if="column.dataIndex === 'durationSeconds'">
            {{ formatDuration(record.durationSeconds) }}
          </template>
          <template v-else-if="column.dataIndex === 'startTime'">
            {{ formatTime(record.startTime) || '-' }}
          </template>
          <template v-else-if="column.dataIndex === 'finishTime'">
            {{ formatTime(record.finishTime) || '-' }}
          </template>
          <template v-else-if="column.dataIndex === 'errorMessage'">
            <a-tooltip v-if="record.errorMessage" :title="record.errorMessage">
              <span class="error-text">{{ record.errorMessage }}</span>
            </a-tooltip>
            <span v-else class="muted-text">-</span>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-button class="ghost-button small-button" @click="openDetail(record)">详情</a-button>
          </template>
        </template>
      </a-table>
    </section>

    <a-drawer
      v-model:open="detailOpen"
      title="生成任务详情"
      placement="right"
      width="520"
      class="history-detail-drawer"
    >
      <div v-if="selectedRecord" class="detail-content">
        <div class="detail-status-row">
          <span class="status-pill" :class="`status-${selectedRecord.status || 'unknown'}`">
            {{ formatHistoryStatus(selectedRecord.status) }}
          </span>
          <span class="severity-pill" :class="`severity-${getErrorSeverity(selectedRecord).level}`">
            {{ getErrorSeverity(selectedRecord).text }}
          </span>
        </div>

        <div class="detail-grid">
          <div class="detail-item">
            <span>任务 ID</span>
            <strong>{{ selectedRecord.id || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>应用 ID</span>
            <strong>{{ selectedRecord.appId || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>用户 ID</span>
            <strong>{{ selectedRecord.userId || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>任务类型</span>
            <strong>{{ selectedRecord.taskType || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>开始时间</span>
            <strong>{{ formatTime(selectedRecord.startTime) || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>结束时间</span>
            <strong>{{ formatTime(selectedRecord.finishTime) || '-' }}</strong>
          </div>
          <div class="detail-item">
            <span>耗时</span>
            <strong>{{ formatDuration(selectedRecord.durationSeconds) }}</strong>
          </div>
          <div class="detail-item">
            <span>内容长度</span>
            <strong>{{ selectedRecord.partialContentLength ?? 0 }}</strong>
          </div>
        </div>

        <div class="error-panel">
          <div class="error-panel-title">错误详情</div>
          <pre v-if="selectedRecord.errorMessage">{{ selectedRecord.errorMessage }}</pre>
          <p v-else>当前任务没有错误信息。</p>
        </div>
      </div>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { listGenerationTaskHistoryByPage } from '@/api/opsDashboardController'
import { formatTime } from '@/utils/time'

const loading = ref(false)
const data = ref<API.GenerationTaskHistoryVO[]>([])
const total = ref(0)
const detailOpen = ref(false)
const selectedRecord = ref<API.GenerationTaskHistoryVO>()

const searchParams = reactive<API.GenerationTaskHistoryQueryRequest>({
  pageNum: 1,
  pageSize: 10,
  sortField: 'startTime',
  sortOrder: 'descend',
})

const columns = [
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
    width: 110,
  },
  {
    title: '开始时间',
    dataIndex: 'startTime',
    width: 180,
  },
  {
    title: '结束时间',
    dataIndex: 'finishTime',
    width: 180,
  },
  {
    title: '错误信息',
    dataIndex: 'errorMessage',
    width: 260,
  },
  {
    title: '操作',
    key: 'action',
    width: 100,
    fixed: 'right',
  },
]

const pagination = computed(() => ({
  current: searchParams.pageNum ?? 1,
  pageSize: searchParams.pageSize ?? 10,
  total: total.value,
  showSizeChanger: true,
  showTotal: (total: number) => `共 ${total} 条`,
}))

const getRowKey = (record: API.GenerationTaskHistoryVO) => {
  return record.id || `${record.appId || 'history'}-${record.startTime || ''}`
}

const getCustomRow = (record: API.GenerationTaskHistoryVO) => {
  return {
    onClick: () => openDetail(record),
  }
}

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

const formatHistoryStatus = (status?: string) => {
  const textMap: Record<string, string> = {
    running: '运行中',
    success: '成功',
    failed: '失败',
    canceled: '已取消',
  }
  return textMap[status || ''] || '未知'
}

const getErrorSeverity = (record?: API.GenerationTaskHistoryVO) => {
  if (!record) {
    return { level: 'none', text: '无异常' }
  }
  const errorMessage = record.errorMessage || ''
  if (record.status === 'failed') {
    if (/timeout|timed out|504|超时/i.test(errorMessage)) {
      return { level: 'high', text: '高风险：超时' }
    }
    if (/unauthorized|forbidden|401|403|权限|认证/i.test(errorMessage)) {
      return { level: 'high', text: '高风险：权限' }
    }
    return { level: 'medium', text: '中风险：生成失败' }
  }
  if (record.status === 'canceled') {
    return { level: 'low', text: '低风险：已取消' }
  }
  if (record.status === 'running') {
    return { level: 'info', text: '观察中' }
  }
  return { level: 'none', text: '无异常' }
}

const openDetail = (record: API.GenerationTaskHistoryVO) => {
  selectedRecord.value = record
  detailOpen.value = true
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await listGenerationTaskHistoryByPage({ ...searchParams })
    if (res.data.code === 0 && res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error(res.data.message || '获取任务历史失败')
    }
  } catch (error) {
    console.error('获取任务历史失败:', error)
    message.error('获取任务历史失败')
  } finally {
    loading.value = false
  }
}

const doTableChange = (page: { current?: number; pageSize?: number }) => {
  searchParams.pageNum = page.current ?? 1
  searchParams.pageSize = page.pageSize ?? 10
  fetchData()
}

const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

const resetSearch = () => {
  searchParams.appId = undefined
  searchParams.userId = undefined
  searchParams.taskType = undefined
  searchParams.status = undefined
  searchParams.pageNum = 1
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#generationTaskHistoryPage {
  min-height: calc(100vh - 64px);
  padding: 28px;
  color: #f4f4f6;
  background:
    radial-gradient(circle at 18% 0%, rgba(255, 97, 97, 0.22), transparent 28%),
    radial-gradient(circle at 92% 12%, rgba(87, 193, 255, 0.16), transparent 32%),
    #07080a;
  font-feature-settings: "calt", "kern", "liga", "ss03";
}

.history-hero,
.filter-panel,
.history-table-card {
  max-width: 1240px;
  margin: 0 auto;
}

.history-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;
  padding: 34px 0 28px;
}

.history-hero h1,
.table-title-row h2 {
  margin: 8px 0;
  color: #ffffff;
  font-weight: 600;
}

.history-hero h1 {
  font-size: 42px;
  line-height: 1.12;
}

.history-hero p {
  max-width: 680px;
  margin: 0;
  color: rgba(255, 255, 255, 0.68);
  font-size: 16px;
  line-height: 1.7;
}

.eyebrow {
  color: #ff6161;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.filter-panel,
.history-table-card {
  border: 1px solid #242728;
  border-radius: 14px;
  background: rgba(13, 13, 13, 0.92);
}

.filter-panel {
  padding: 18px;
}

.history-table-card {
  margin-top: 18px;
  padding: 20px;
}

.table-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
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
  height: 28px;
  padding: 0 10px;
  font-size: 12px;
}

.code-pill,
.status-pill {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 2px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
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

.severity-pill {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 2px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.severity-high {
  color: #ff6161;
  background: rgba(255, 97, 97, 0.16);
}

.severity-medium {
  color: #ffc533;
  background: rgba(255, 197, 51, 0.16);
}

.severity-low,
.severity-info,
.severity-none {
  color: #57c1ff;
  background: rgba(87, 193, 255, 0.14);
}

.detail-content {
  color: #f4f4f6;
}

.detail-status-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 18px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.detail-item,
.error-panel {
  border: 1px solid #242728;
  border-radius: 10px;
  background: #101111;
}

.detail-item {
  min-width: 0;
  padding: 12px;
}

.detail-item span {
  display: block;
  color: #9c9c9d;
  font-size: 12px;
}

.detail-item strong {
  display: block;
  margin-top: 6px;
  overflow: hidden;
  color: #ffffff;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.error-panel {
  margin-top: 14px;
  padding: 14px;
}

.error-panel-title {
  margin-bottom: 10px;
  color: #ffffff;
  font-weight: 700;
}

.error-panel pre,
.error-panel p {
  margin: 0;
  color: #cdcdcd;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.error-text {
  display: inline-block;
  max-width: 220px;
  overflow: hidden;
  color: #ff6161;
  text-overflow: ellipsis;
  white-space: nowrap;
  vertical-align: bottom;
}

.muted-text {
  color: #6a6b6c;
}

:deep(.ant-form-item-label > label),
:deep(.ant-table),
:deep(.ant-table-cell),
:deep(.ant-pagination-total-text) {
  color: rgba(255, 255, 255, 0.72);
}

:deep(.ant-input),
:deep(.ant-select-selector) {
  border-color: #242728 !important;
  background: #101111 !important;
  color: #ffffff !important;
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

:deep(.ant-table-tbody > tr) {
  cursor: pointer;
}

:deep(.ant-empty-description) {
  color: #9c9c9d;
}

:deep(.history-detail-drawer .ant-drawer-content),
:deep(.ant-drawer-content) {
  background: #0d0d0d;
}

:deep(.history-detail-drawer .ant-drawer-header),
:deep(.ant-drawer-header) {
  border-bottom: 1px solid #242728;
  background: #101111;
}

:deep(.history-detail-drawer .ant-drawer-title),
:deep(.ant-drawer-title) {
  color: #ffffff;
}

:deep(.ant-drawer-close) {
  color: #9c9c9d;
}

@media (max-width: 820px) {
  #generationTaskHistoryPage {
    padding: 18px;
  }

  .history-hero {
    flex-direction: column;
  }

  .history-hero h1 {
    font-size: 32px;
  }
}
</style>
