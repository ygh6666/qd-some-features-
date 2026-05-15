<template>
  <div class="dashboard-notice">
    <el-card class="header-card" shadow="never">
      <div class="header-content">
        <div>
          <h2 class="page-title">通知中心</h2>
          <p class="page-desc">按当前角色展示待处理流程和预警提醒</p>
          <p class="sync-time" v-if="noticeStore.canPublishNotice">发布范围：{{ noticeStore.publishScopeLabel }}</p>
          <p class="sync-time">最近刷新：{{ noticeStore.lastSyncAt || '-' }}</p>
        </div>
        <div class="header-actions">
          <el-tag type="danger" size="large">未读 {{ noticeStore.unreadCount }}</el-tag>
          <el-tag type="info" size="large">总数 {{ noticeStore.totalCount }}</el-tag>
          <el-button v-if="noticeStore.canPublishNotice" type="success" :icon="Plus" @click="openPublishDialog">
            发布通知
          </el-button>
          <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
          <el-button type="primary" :icon="Check" :disabled="noticeStore.unreadCount === 0" @click="handleMarkAllRead">
            全部已读
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="模块">
          <el-select v-model="filters.module" placeholder="全部模块" clearable style="width: 140px">
            <el-option label="项目" value="project" />
            <el-option label="经费" value="fund" />
            <el-option label="成果" value="achievement" />
            <el-option label="伦理" value="ethics" />
            <el-option label="公告" value="notice" />
          </el-select>
        </el-form-item>
        <el-form-item label="级别">
          <el-select v-model="filters.level" placeholder="全部级别" clearable style="width: 130px">
            <el-option label="紧急" value="danger" />
            <el-option label="提醒" value="warning" />
            <el-option label="信息" value="info" />
            <el-option label="完成" value="success" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.readStatus" placeholder="全部状态" clearable style="width: 130px">
            <el-option label="未读" value="unread" />
            <el-option label="已读" value="read" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="filters.keyword"
            clearable
            placeholder="标题/内容/事件"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button @click="handleResetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="list-card" shadow="never">
      <el-empty v-if="filteredNotices.length === 0 && !noticeStore.loading" description="暂无通知" />
      <el-table
        v-else
        v-loading="noticeStore.loading"
        :data="pagedNotices"
        stripe
        @row-click="handleRowClick"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column label="级别" width="90">
          <template #default="{ row }">
            <el-tag :type="row.level" size="small">{{ getLevelText(row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="模块" width="90">
          <template #default="{ row }">
            <el-tag :type="getModuleTagType(row.module)" size="small">{{ row.moduleLabel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="eventLabel" label="事件" width="150" show-overflow-tooltip />
        <el-table-column label="通知内容" min-width="420">
          <template #default="{ row }">
            <div class="notice-content">
              <div class="notice-title">{{ row.title }}</div>
              <div class="notice-text">{{ row.content }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间" width="170" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.read ? 'info' : 'danger'" size="small">{{ row.read ? '已读' : '未读' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!row.read"
              type="info"
              link
              size="small"
              @click.stop="handleMarkRead(row)"
            >
              标记已读
            </el-button>
            <el-button type="primary" link size="small" @click.stop="handleGoProcess(row)">
              去处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" v-if="filteredNotices.length > 0">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="filteredNotices.length"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <el-dialog v-model="publishDialogVisible" title="发布通知" width="620px">
      <el-alert
        :title="publishScopeHint"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />
      <el-form :model="publishForm" label-width="90px">
        <el-form-item label="通知标题">
          <el-input v-model="publishForm.title" maxlength="80" show-word-limit placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知级别">
          <el-select v-model="publishForm.level" style="width: 180px">
            <el-option label="信息" value="info" />
            <el-option label="提醒" value="warning" />
            <el-option label="紧急" value="danger" />
            <el-option label="完成" value="success" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布对象">
          <el-radio-group v-model="publishForm.publishMode">
            <el-radio value="scope">默认范围（{{ noticeStore.publishScopeLabel }}）</el-radio>
            <el-radio v-if="canChooseSpecificMembers" value="specific">指定成员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="publishForm.publishMode === 'specific'" label="接收成员">
          <el-select
            v-model="publishForm.targetUserIds"
            multiple
            filterable
            collapse-tags
            collapse-tags-tooltip
            :loading="memberLoading"
            placeholder="请选择一个或多个下级成员"
            style="width: 100%"
          >
            <el-option
              v-for="item in memberOptions"
              :key="item.id"
              :label="item.label"
              :value="item.id"
            />
          </el-select>
          <div class="target-tip">仅支持选择下级成员，可多选。</div>
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input
            v-model="publishForm.content"
            type="textarea"
            :rows="5"
            maxlength="1000"
            show-word-limit
            placeholder="请输入通知内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="publishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublishNotice">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, Check, Plus } from '@element-plus/icons-vue'
import { useNoticeCenterStore } from '@/store/noticeCenter'
import { useUserStore, ROLES, ETHICS_SUB_ROLES } from '@/store/user'
import { listUsers } from '@/api/system'

const router = useRouter()
const noticeStore = useNoticeCenterStore()
const userStore = useUserStore()

const filters = reactive({
  module: '',
  level: '',
  readStatus: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10
})

const publishDialogVisible = ref(false)
const memberLoading = ref(false)
const memberOptions = ref([])
const publishForm = reactive({
  title: '',
  level: 'info',
  content: '',
  publishMode: 'scope',
  targetUserIds: []
})

const canChooseSpecificMembers = computed(() => noticeStore.canPublishToSpecificMembers)
const publishScopeHint = computed(() => {
  if (publishForm.publishMode === 'specific') {
    return `本次发布范围：指定成员（${publishForm.targetUserIds.length}人）`
  }
  return `本次发布范围：${noticeStore.publishScopeLabel}`
})

const normalizeEthicsSubRole = (subRole) => {
  const value = String(subRole || '').trim().toLowerCase()
  if (!value) return ''
  if (value === 'chairman') return ETHICS_SUB_ROLES.CHAIRMAN
  if (value === 'vice_chairman') return ETHICS_SUB_ROLES.VICE_CHAIRMAN
  if (value === 'secretary') return ETHICS_SUB_ROLES.SECRETARY
  if (value === 'member') return ETHICS_SUB_ROLES.MEMBER
  return value
}

const getEthicsRoleLevel = (subRole) => {
  const normalized = normalizeEthicsSubRole(subRole)
  if (normalized === ETHICS_SUB_ROLES.CHAIRMAN) return 4
  if (normalized === ETHICS_SUB_ROLES.VICE_CHAIRMAN) return 3
  if (normalized === ETHICS_SUB_ROLES.MEMBER) return 2
  if (normalized === ETHICS_SUB_ROLES.SECRETARY) return 1
  return 0
}

const isActiveUser = (user) => {
  const status = user?.status
  if (status === 0 || status === '0' || status === 'inactive' || status === 'disabled') return false
  return true
}

const canAssignToCandidate = (candidate) => {
  if (!candidate || !isActiveUser(candidate)) return false
  if (candidate.role === ROLES.ADMIN || candidate.username === 'admin') return false

  const currentUserId = String(userStore.userInfo?.id ?? '')
  const candidateId = String(candidate.id ?? '')
  if (currentUserId && candidateId && currentUserId === candidateId) return false

  if (userStore.userRole === ROLES.DEPARTMENT_HEAD) {
    const currentDepartment = userStore.userInfo?.department || ''
    if (!currentDepartment) return false
    return candidate.role === ROLES.RESEARCHER && candidate.department === currentDepartment
  }

  if (userStore.userRole === ROLES.ETHICS_COMMITTEE) {
    const mySubRole = normalizeEthicsSubRole(userStore.ethicsSubRole)
    const canAssign = mySubRole === ETHICS_SUB_ROLES.CHAIRMAN || mySubRole === ETHICS_SUB_ROLES.VICE_CHAIRMAN
    if (!canAssign) return false
    if (candidate.role !== ROLES.ETHICS_COMMITTEE) return false
    const myLevel = getEthicsRoleLevel(mySubRole)
    const candidateLevel = getEthicsRoleLevel(candidate.ethicsSubRole)
    return candidateLevel > 0 && myLevel > candidateLevel
  }

  return false
}

const loadAssignableMembers = async () => {
  if (!canChooseSpecificMembers.value) {
    memberOptions.value = []
    return
  }
  memberLoading.value = true
  try {
    const res = await listUsers({ page: 1, pageSize: 500 })
    const users = Array.isArray(res?.data?.list) ? res.data.list : []
    const deduped = new Map()
    users.forEach(user => {
      if (!canAssignToCandidate(user)) return
      const id = String(user.id ?? '').trim()
      const name = String(user.name || '').trim()
      if (!id || !name || deduped.has(id)) return
      deduped.set(id, { id, name, label: name })
    })
    memberOptions.value = Array.from(deduped.values())
    const validIds = new Set(memberOptions.value.map(item => String(item.id)))
    publishForm.targetUserIds = publishForm.targetUserIds.filter(id => validIds.has(String(id)))
  } catch (error) {
    memberOptions.value = []
    ElMessage.error('加载下级成员失败')
  } finally {
    memberLoading.value = false
  }
}

const resetPublishForm = () => {
  publishForm.title = ''
  publishForm.level = 'info'
  publishForm.content = ''
  publishForm.publishMode = 'scope'
  publishForm.targetUserIds = []
}

const filteredNotices = computed(() => {
  const keyword = (filters.keyword || '').trim().toLowerCase()
  return noticeStore.notices.filter(item => {
    if (filters.module && item.module !== filters.module) {
      return false
    }
    if (filters.level && item.level !== filters.level) {
      return false
    }
    if (filters.readStatus === 'read' && !item.read) {
      return false
    }
    if (filters.readStatus === 'unread' && item.read) {
      return false
    }
    if (!keyword) {
      return true
    }
    const target = `${item.title || ''} ${item.content || ''} ${item.eventLabel || ''}`.toLowerCase()
    return target.includes(keyword)
  })
})

const pagedNotices = computed(() => {
  const start = (pagination.page - 1) * pagination.pageSize
  return filteredNotices.value.slice(start, start + pagination.pageSize)
})

watch(
  () => [filters.module, filters.level, filters.readStatus, filters.keyword],
  () => {
    pagination.page = 1
  }
)

watch(
  () => publishForm.publishMode,
  (mode) => {
    if (mode !== 'specific') {
      publishForm.targetUserIds = []
      return
    }
    if (memberOptions.value.length === 0) {
      loadAssignableMembers()
    }
  }
)

watch(
  () => canChooseSpecificMembers.value,
  (canChoose) => {
    if (!canChoose) {
      publishForm.publishMode = 'scope'
      publishForm.targetUserIds = []
      memberOptions.value = []
    }
  }
)

const getLevelText = (level) => {
  const map = {
    danger: '紧急',
    warning: '提醒',
    info: '信息',
    success: '完成'
  }
  return map[level] || '信息'
}

const getModuleTagType = (module) => {
  const map = {
    project: 'primary',
    fund: 'success',
    achievement: 'warning',
    ethics: 'danger'
  }
  return map[module] || 'info'
}

const handleRefresh = async () => {
  await noticeStore.refreshNotices({ background: false })
  ElMessage.success('通知已刷新')
}

const handleMarkRead = (row) => {
  noticeStore.markAsRead(row.id)
}

const handleMarkAllRead = () => {
  noticeStore.markAllAsRead()
  ElMessage.success('已全部标记为已读')
}

const openPublishDialog = () => {
  resetPublishForm()
  publishDialogVisible.value = true
  if (canChooseSpecificMembers.value) {
    loadAssignableMembers()
  }
}

const handlePublishNotice = async () => {
  const title = (publishForm.title || '').trim()
  const content = (publishForm.content || '').trim()
  if (!title) {
    ElMessage.warning('请输入通知标题')
    return
  }
  if (!content) {
    ElMessage.warning('请输入通知内容')
    return
  }
  if (publishForm.publishMode === 'specific' && publishForm.targetUserIds.length === 0) {
    ElMessage.warning('请至少选择一个接收成员')
    return
  }
  const selectedUserMap = new Map(memberOptions.value.map(item => [String(item.id), item]))
  const targetUsers = publishForm.targetUserIds.map(id => {
    const key = String(id)
    const user = selectedUserMap.get(key)
    return { id: key, name: user?.name || user?.label || key }
  })
  try {
    await noticeStore.publishNotice({
      title,
      content,
      level: publishForm.level,
      publishMode: publishForm.publishMode,
      targetUsers
    })
    publishDialogVisible.value = false
    resetPublishForm()
    ElMessage.success('通知发布成功')
  } catch (error) {
    ElMessage.error(error.message || '通知发布失败')
  }
}

const handleGoProcess = async (row) => {
  noticeStore.markAsRead(row.id)
  if (!row.route) {
    ElMessage.warning('该通知未配置处理页面')
    return
  }
  try {
    await router.push(row.route)
  } catch (error) {
    // ignore duplicated navigation
  }
}

const handleRowClick = (row) => {
  if (!row.read) {
    noticeStore.markAsRead(row.id)
  }
}

const handleResetFilters = () => {
  filters.module = ''
  filters.level = ''
  filters.readStatus = ''
  filters.keyword = ''
}

onMounted(async () => {
  await noticeStore.refreshNotices({ background: false })
})
</script>

<style scoped>
.dashboard-notice {
  padding: 0;
}

.header-card {
  margin-bottom: 16px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
}

.page-title {
  margin: 0;
  font-size: 22px;
  color: #1f2d3d;
}

.page-desc {
  margin: 8px 0 0;
  color: #606266;
}

.sync-time {
  margin: 4px 0 0;
  color: #909399;
  font-size: 12px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-card {
  margin-bottom: 16px;
}

.list-card {
  min-height: 520px;
}

.notice-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.notice-title {
  color: #303133;
  font-weight: 600;
}

.notice-text {
  color: #606266;
  line-height: 1.5;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.target-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

@media (max-width: 960px) {
  .header-content {
    flex-direction: column;
  }

  .header-actions {
    flex-wrap: wrap;
  }
}
</style>

