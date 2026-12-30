<template>
  <div id="userManagePage">
    <section class="admin-hero">
      <div>
        <div class="eyebrow">Identity console</div>
        <h1>用户管理</h1>
        <p>管理用户账号、角色与基础资料，保障后台运营权限边界清晰。</p>
      </div>
    </section>

    <!-- 搜索表单 -->
    <a-form class="admin-filter-panel" layout="inline" :model="searchParams" @finish="doSearch">
      <a-form-item label="账号">
        <a-input v-model:value="searchParams.userAccount" placeholder="输入账号" />
      </a-form-item>
      <a-form-item label="用户名">
        <a-input v-model:value="searchParams.userName" placeholder="输入用户名" />
      </a-form-item>
      <a-form-item>
        <a-button type="primary" html-type="submit">搜索</a-button>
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
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'userAvatar'">
          <a-image :src="record.userAvatar" :width="120" />
        </template>
        <template v-else-if="column.dataIndex === 'userRole'">
          <div v-if="record.userRole === 'admin'">
            <a-tag color="green">管理员</a-tag>
          </div>
          <div v-else-if="record.userRole === 'member'">
            <a-tag color="orange">会员</a-tag>
          </div>
          <div v-else>
            <a-tag color="blue">普通用户</a-tag>
          </div>
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" @click="doEdit(record)">编辑</a-button>
            <a-button danger @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 编辑用户模态框 -->
    <a-modal
      v-model:open="editModalVisible"
      title="编辑用户信息"
      @ok="handleEditOk"
      @cancel="handleEditCancel"
      :confirmLoading="editLoading"
    >
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="用户ID">
          <a-input v-model:value="editForm.id" disabled />
        </a-form-item>
        <a-form-item label="账号">
          <a-input :value="currentUserAccount" disabled />
        </a-form-item>
        <a-form-item label="用户名">
          <a-input v-model:value="editForm.userName" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="用户角色">
          <a-select v-model:value="editForm.userRole" placeholder="请选择用户角色">
            <a-select-option value="user">普通用户</a-select-option>
            <a-select-option value="member">会员</a-select-option>
            <a-select-option value="admin">管理员</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="用户简介">
          <a-textarea v-model:value="editForm.userProfile" placeholder="请输入用户简介" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>
<script lang="ts" setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { deleteUser, listUserVoByPage, updateUserAdmin } from '../../api/userController'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'

const columns = [
  {
    title: 'id',
    dataIndex: 'id',
  },
  {
    title: '账号',
    dataIndex: 'userAccount',
  },
  {
    title: '用户名',
    dataIndex: 'userName',
  },
  {
    title: '头像',
    dataIndex: 'userAvatar',
  },
  {
    title: '简介',
    dataIndex: 'userProfile',
  },
  {
    title: '用户角色',
    dataIndex: 'userRole',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
  },
  {
    title: '操作',
    key: 'action',
  },
]

// 展示的数据
const data = ref<API.UserVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.UserQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 编辑相关状态
const editModalVisible = ref(false)
const editLoading = ref(false)
const currentUserAccount = ref('')
const editForm = reactive<API.UserUpdateRequest>({
  id: undefined,
  userName: '',
  userProfile: '',
  userRole: '',
})

// 获取数据
const fetchData = async () => {
  const res = await listUserVoByPage({
    ...searchParams,
  })
  if (res.data.data) {
    data.value = res.data.data.records ?? []
    total.value = res.data.data.totalRow ?? 0
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
}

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

// 表格分页变化时的操作
const doTableChange = (page: { current: number; pageSize: number }) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索数据
const doSearch = () => {
  // 重置页码
  searchParams.pageNum = 1
  fetchData()
}

// 编辑用户
const doEdit = (record: API.UserVO) => {
  editForm.id = record.id
  editForm.userName = record.userName || ''
  editForm.userProfile = record.userProfile || ''
  editForm.userRole = record.userRole || ''
  currentUserAccount.value = record.userAccount || ''
  editModalVisible.value = true
}

// 处理编辑确认
const handleEditOk = async () => {
  if (!editForm.id) {
    message.error('用户ID不能为空')
    return
  }
  
  editLoading.value = true
  try {
    const res = await updateUserAdmin(editForm)
    if (res.data.code === 0) {
      message.success('更新成功')
      editModalVisible.value = false
      // 刷新数据
      fetchData()
    } else {
      message.error('更新失败：' + res.data.message)
    }
  } catch (error) {
    message.error('更新失败')
  } finally {
    editLoading.value = false
  }
}

// 处理编辑取消
const handleEditCancel = () => {
  editModalVisible.value = false
  // 重置表单
  editForm.id = undefined
  editForm.userName = ''
  editForm.userProfile = ''
  editForm.userRole = ''
  currentUserAccount.value = ''
}

// 删除数据
const doDelete = async (id: string | number) => {
  if (!id) {
    return
  }
  const res = await deleteUser({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#userManagePage {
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

:deep(.ant-form-item-label > label),
:deep(.ant-table),
:deep(.ant-table-cell),
:deep(.ant-pagination-total-text) {
  color: rgba(255, 255, 255, 0.72);
}

:deep(.ant-input),
:deep(.ant-select-selector),
:deep(.ant-input-disabled) {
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
  vertical-align: middle;
}

:deep(.ant-table-tbody > tr:hover > td) {
  background: #121212 !important;
}

:deep(.ant-empty-description) {
  color: #9c9c9d;
}

:deep(.ant-modal-content),
:deep(.ant-modal-header) {
  border-color: #242728;
  background: #0d0d0d;
}

:deep(.ant-modal-title),
:deep(.ant-form-item-label > label) {
  color: #ffffff;
}

@media (max-width: 820px) {
  #userManagePage {
    padding: 18px;
  }

  .admin-hero h1 {
    font-size: 32px;
  }
}
</style>
