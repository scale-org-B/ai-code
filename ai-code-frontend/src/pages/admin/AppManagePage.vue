<template>
  <div id="appManagePage">
    <section class="admin-hero">
      <div>
        <div class="eyebrow">Application registry</div>
        <h1>应用管理</h1>
        <p>集中查看应用、部署状态、生成类型和精选配置，保持运营内容可控。</p>
      </div>
    </section>

    <!-- 搜索表单 -->
    <a-form class="admin-filter-panel" layout="inline" :model="searchParams" @finish="doSearch">
      <a-form-item label="应用名称">
        <a-input v-model:value="searchParams.appName" placeholder="输入应用名称" />
      </a-form-item>
      <a-form-item label="创建者">
        <a-input v-model:value="searchParams.userId" placeholder="输入用户ID" />
      </a-form-item>
      <a-form-item label="应用属性">
        <a-select
          v-model:value="searchParams.isTeam"
          placeholder="选择应用属性"
          style="width: 150px"
          allow-clear
        >
          <a-select-option value="0">个人应用</a-select-option>
          <a-select-option value="1">团队应用</a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item label="生成类型">
        <a-select
          v-model:value="searchParams.codeGenType"
          placeholder="选择生成类型"
          style="width: 150px"
        >
          <a-select-option value="">全部</a-select-option>
          <a-select-option
            v-for="option in CODE_GEN_TYPE_OPTIONS"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
        <a-button style="margin-left: 8px" @click="resetSearch">重置</a-button>
      </a-form-item>
    </a-form>
    <a-divider class="admin-divider" />

    <!-- 表格 -->
    <a-table
      class="admin-table"
      :columns="columns"
      :data-source="data"
      :pagination="pagination"
      @change="doTableChange"
      :scroll="{ x: 1200 }"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'cover'">
          <a-image v-if="record.cover" :src="record.cover" :width="80" :height="60" />
          <div v-else class="no-cover">无封面</div>
        </template>
        <template v-else-if="column.dataIndex === 'initPrompt'">
          <a-tooltip :title="record.initPrompt">
            <div class="prompt-text">{{ record.initPrompt }}</div>
          </a-tooltip>
        </template>
        <template v-else-if="column.dataIndex === 'codeGenType'">
          {{ formatCodeGenType(record.codeGenType) }}
        </template>
        <template v-else-if="column.dataIndex === 'priority'">
          <a-tag v-if="record.priority === 99" color="gold">精选</a-tag>
          <span v-else>{{ record.priority || 0 }}</span>
        </template>
        <template v-else-if="column.dataIndex === 'isTeam'">
          <a-tag v-if="record.isTeam === 1" color="blue">团队应用</a-tag>
          <a-tag v-else color="green">个人应用</a-tag>
        </template>
        <template v-else-if="column.dataIndex === 'deployedTime'">
          <span v-if="record.deployedTime">
            {{ formatTime(record.deployedTime) }}
          </span>
          <span v-else class="text-gray">未部署</span>
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ formatTime(record.createTime) }}
        </template>
        <template v-else-if="column.dataIndex === 'user'">
          <UserInfo :user="record.user" size="small" />
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" size="small" @click="editApp(record)"> 编辑 </a-button>
            <a-button
              type="default"
              size="small"
              @click="toggleFeatured(record)"
              :class="{ 'featured-btn': record.priority === 99 }"
            >
              {{ record.priority === 99 ? '取消精选' : '精选' }}
            </a-button>
            <a-popconfirm title="确定要删除这个应用吗？" @confirm="deleteApp(record.id)">
              <a-button danger size="small">删除</a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listAppByPage, deleteApp as deleteAppApi, updateApp } from '@/api/appController'
import { CODE_GEN_TYPE_OPTIONS, formatCodeGenType } from '@/utils/codeGenTypes'
import { formatTime } from '@/utils/time'
import UserInfo from '@/components/UserInfo.vue'

const router = useRouter()

const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 80,
    fixed: 'left',
  },
  {
    title: '应用名称',
    dataIndex: 'appName',
    width: 150,
  },
  {
    title: '封面',
    dataIndex: 'cover',
    width: 100,
  },
  {
    title: '初始提示词',
    dataIndex: 'initPrompt',
    width: 200,
  },
  {
    title: '生成类型',
    dataIndex: 'codeGenType',
    width: 100,
  },
  {
    title: '优先级',
    dataIndex: 'priority',
    width: 80,
  },
  {
    title: '应用属性',
    dataIndex: 'isTeam',
    width: 100,
  },
  {
    title: '部署时间',
    dataIndex: 'deployedTime',
    width: 160,
  },
  {
    title: '创建者',
    dataIndex: 'user',
    width: 120,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 160,
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
    fixed: 'right',
  },
]

// 数据
const data = ref<API.AppVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  try {
    const res = await listAppByPage({
      ...searchParams,
    })
    if (res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败，' + res.data.message)
    }
  } catch (error) {
    console.error('获取数据失败：', error)
    message.error('获取数据失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    showTotal: (total: number) => `共 ${total} 条`,
  }
})

// 表格变化处理
const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索
const doSearch = () => {
  // 重置页码
  searchParams.pageNum = 1
  fetchData()
}

// 重置搜索
const resetSearch = () => {
  searchParams.appName = undefined
  searchParams.userId = undefined
  searchParams.isTeam = undefined
  searchParams.codeGenType = undefined
  searchParams.pageNum = 1
  fetchData()
}

// 编辑应用
const editApp = (app: API.AppVO) => {
  router.push(`/app/edit/${app.id}`)
}

// 切换精选状态
const toggleFeatured = async (app: API.AppVO) => {
  if (!app.id) return

  const newPriority = app.priority === 99 ? 0 : 99

  try {
    const res = await updateApp({
      id: app.id,
      priority: newPriority,
    })

    if (res.data.code === 0) {
      message.success(newPriority === 99 ? '已设为精选' : '已取消精选')
      // 刷新数据
      fetchData()
    } else {
      message.error('操作失败：' + res.data.message)
    }
  } catch (error) {
    console.error('操作失败：', error)
    message.error('操作失败')
  }
}

// 删除应用
const deleteApp = async (id: string | undefined) => {
  if (!id) return

  try {
    const res = await deleteAppApi({ id })
    if (res.data.code === 0) {
      message.success('删除成功')
      // 刷新数据
      fetchData()
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch (error) {
    console.error('删除失败：', error)
    message.error('删除失败')
  }
}
</script>

<style scoped>
#appManagePage {
  min-height: calc(100vh - 64px);
  padding: 28px;
  color: #f4f4f6;
  background:
    radial-gradient(circle at 16% 0%, rgba(255, 97, 97, 0.16), transparent 28%),
    radial-gradient(circle at 88% 10%, rgba(87, 193, 255, 0.12), transparent 32%),
    #07080a;
  font-feature-settings: "calt", "kern", "liga", "ss03";
}

.admin-hero,
.admin-filter-panel,
.admin-table {
  max-width: 1240px;
  margin-right: auto;
  margin-left: auto;
}

.admin-hero {
  padding: 34px 0 24px;
}

.admin-hero h1 {
  margin: 8px 0;
  color: #ffffff;
  font-size: 42px;
  font-weight: 600;
  line-height: 1.12;
}

.admin-hero p {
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

.admin-filter-panel {
  padding: 18px;
  border: 1px solid #242728;
  border-radius: 14px;
  background: rgba(13, 13, 13, 0.92);
}

.admin-divider {
  max-width: 1240px;
  min-width: 0;
  margin: 18px auto;
  border-color: #242728;
}

.no-cover {
  width: 80px;
  height: 60px;
  background: #101111;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9c9c9d;
  font-size: 12px;
  border: 1px solid #242728;
  border-radius: 8px;
}

.prompt-text {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.text-gray {
  color: #9c9c9d;
}

.featured-btn {
  background: #faad14;
  border-color: #faad14;
  color: white;
}

.featured-btn:hover {
  background: #d48806;
  border-color: #d48806;
}

:deep(.ant-table-tbody > tr > td) {
  vertical-align: middle;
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

:deep(.ant-btn-primary) {
  border: 0;
  background: #ffffff;
  color: #000000;
  box-shadow: none;
}

:deep(.ant-btn:not(.ant-btn-primary)) {
  border-color: rgba(255, 255, 255, 0.16);
  background: #101111;
  color: #ffffff;
}

:deep(.ant-table-wrapper .ant-table) {
  border: 1px solid #242728;
  border-radius: 14px;
  background: rgba(13, 13, 13, 0.92);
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

@media (max-width: 820px) {
  #appManagePage {
    padding: 18px;
  }

  .admin-hero h1 {
    font-size: 32px;
  }
}
</style>
