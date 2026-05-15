<template>
  <div class="dashboard-quick">
    <el-card class="header-card" shadow="never">
      <div class="header-content">
        <div class="title-section">
          <h2 class="page-title">快捷操作</h2>
          <el-tag type="primary" size="large">常用功能快速入口</el-tag>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="quick-actions-row">
      <el-col
        v-for="action in quickActions"
        :key="action.id"
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
      >
        <el-card class="action-card" shadow="hover" @click="handleAction(action)">
          <div class="action-icon" :style="{ background: action.bgColor }">
            <el-icon :size="32" :color="action.color">
              <component :is="action.icon" />
            </el-icon>
          </div>
          <div class="action-content">
            <div class="action-title">{{ action.title }}</div>
            <div class="action-desc">{{ action.description }}</div>
          </div>
          <div class="action-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="recent-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">最近使用</span>
          <el-button type="primary" link :icon="Delete" @click="handleClearRecent">
            清空记录
          </el-button>
        </div>
      </template>
      <el-empty v-if="recentActions.length === 0" description="暂无使用记录" />
      <div v-else class="recent-list">
        <div
          v-for="item in recentActions"
          :key="item.id"
          class="recent-item"
          @click="handleAction(item.action)"
        >
          <div class="recent-icon" :style="{ background: item.action.bgColor }">
            <el-icon :size="24" :color="item.action.color">
              <component :is="item.action.icon" />
            </el-icon>
          </div>
          <div class="recent-content">
            <div class="recent-title">{{ item.action.title }}</div>
            <div class="recent-time">{{ item.time }}</div>
          </div>
          <el-icon class="recent-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </el-card>

    <el-card class="links-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">常用链接</span>
          <el-button type="primary" link :icon="Plus" @click="handleAddLink">
            添加链接
          </el-button>
        </div>
      </template>
      <el-row :gutter="16">
        <el-col
          v-for="link in commonLinks"
          :key="link.id"
          :xs="24"
          :sm="12"
          :md="8"
        >
          <div class="link-item" @click="handleOpenLink(link)">
            <div class="link-icon">
              <el-icon :size="20">
                <component :is="link.icon" />
              </el-icon>
            </div>
            <div class="link-content">
              <div class="link-title">{{ link.title }}</div>
              <div class="link-url">{{ link.url }}</div>
            </div>
            <div class="link-actions">
              <el-button type="primary" link :icon="Edit" @click.stop="handleEditLink(link)" />
              <el-button type="danger" link :icon="Delete" @click.stop="handleDeleteLink(link)" />
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="guide-card" shadow="never">
      <template #header>
        <span class="card-title">操作指南</span>
      </template>
      <el-collapse accordion>
        <el-collapse-item
          v-for="guide in operationGuides"
          :key="guide.id"
          :name="guide.id"
        >
          <template #title>
            <div class="guide-title">
              <el-icon :size="18" :color="guide.color">
                <component :is="guide.icon" />
              </el-icon>
              <span>{{ guide.title }}</span>
            </div>
          </template>
          <div class="guide-content">
            <ol class="guide-steps">
              <li v-for="(step, index) in guide.steps" :key="index">
                {{ step }}
              </li>
            </ol>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <el-dialog
      v-model="linkDialogVisible"
      :title="linkDialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="linkForm" label-width="80px">
        <el-form-item label="链接名称" required>
          <el-input v-model="linkForm.title" placeholder="请输入链接名称" />
        </el-form-item>
        <el-form-item label="链接地址" required>
          <el-input v-model="linkForm.url" placeholder="请输入链接地址" />
        </el-form-item>
        <el-form-item label="图标">
          <el-select v-model="linkForm.icon" placeholder="请选择图标" style="width: 100%">
            <el-option label="链接" value="Link" />
            <el-option label="文档" value="Document" />
            <el-option label="文件夹" value="Folder" />
            <el-option label="设置" value="Setting" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="linkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitLink">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, markRaw, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Edit,
  Delete,
  ArrowRight,
  Link,
  Document,
  Folder,
  Setting,
  DocumentAdd,
  Money,
  Trophy,
  Search,
  Upload,
  Download,
  ChatDotRound,
  Bell,
  DataAnalysis,
  Checked
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import {
  getRecentActions,
  saveRecentAction,
  clearRecentActions,
  getCommonLinks,
  addCommonLink,
  updateCommonLink,
  deleteCommonLink
} from '@/api/dashboard'

const router = useRouter()
const userStore = useUserStore()
const permStore = usePermissionStore()

const routePrefixMap = {
  admin: '/admin',
  research_manager: '/research-manager',
  finance_staff: '/finance',
  department_head: '/department',
  researcher: '/researcher',
  ethics_committee: '/ethics'
}

const linkDialogVisible = ref(false)
const linkDialogTitle = ref('添加链接')
const currentLink = ref(null)
const loading = ref(false)
const recentActions = ref([])
const commonLinks = ref([])

const linkForm = reactive({
  title: '',
  url: '',
  icon: 'Link'
})

const iconMap = {
  DocumentAdd: markRaw(DocumentAdd),
  Money: markRaw(Money),
  Trophy: markRaw(Trophy),
  Search: markRaw(Search),
  Upload: markRaw(Upload),
  Download: markRaw(Download),
  ChatDotRound: markRaw(ChatDotRound),
  Bell: markRaw(Bell),
  DataAnalysis: markRaw(DataAnalysis),
  Checked: markRaw(Checked),
  Edit: markRaw(Edit),
  Link: markRaw(Link),
  Document: markRaw(Document),
  Folder: markRaw(Folder),
  Setting: markRaw(Setting)
}

const getRoutePrefix = () => routePrefixMap[userStore.userRole] || '/researcher'

const baseQuickActions = [
  {
    id: 1,
    title: '项目申报',
    description: '提交新的项目申报申请',
    icon: markRaw(DocumentAdd),
    color: '#409eff',
    bgColor: 'rgba(64, 158, 255, 0.1)',
    routePath: '/project/apply'
  },
  {
    id: 2,
    title: '经费报销',
    description: '提交经费报销申请',
    icon: markRaw(Money),
    color: '#67c23a',
    bgColor: 'rgba(103, 194, 58, 0.1)',
    routePath: '/fund/reimbursement-apply'
  },
  {
    id: 3,
    title: '成果登记',
    description: '登记科研成果信息',
    icon: markRaw(Trophy),
    color: '#e6a23c',
    bgColor: 'rgba(230, 162, 60, 0.1)',
    routePath: '/achievement/register'
  },
  {
    id: 4,
    title: '项目查询',
    description: '查看项目列表与详情',
    icon: markRaw(Search),
    color: '#409eff',
    bgColor: 'rgba(64, 158, 255, 0.1)',
    routePath: '/project/list'
  },
  {
    id: 5,
    title: '经费总览',
    description: '查看经费使用情况',
    icon: markRaw(Money),
    color: '#f56c6c',
    bgColor: 'rgba(245, 108, 108, 0.1)',
    routePath: '/fund/overview'
  },
  {
    id: 6,
    title: '成果列表',
    description: '查看科研成果列表',
    icon: markRaw(Trophy),
    color: '#909399',
    bgColor: 'rgba(144, 147, 153, 0.1)',
    routePath: '/achievement/list'
  },
  {
    id: 7,
    title: '待办事项',
    description: '查看当前待处理任务',
    icon: markRaw(Checked),
    color: '#9c27b0',
    bgColor: 'rgba(156, 39, 176, 0.1)',
    routePath: '/dashboard/todo'
  },
  {
    id: 8,
    title: '通知公告',
    description: '查看最新通知公告',
    icon: markRaw(Bell),
    color: '#ff9800',
    bgColor: 'rgba(255, 152, 0, 0.1)',
    routePath: '/dashboard/notice'
  },
  {
    id: 9,
    title: '数据统计',
    description: '查看个人科研统计信息',
    icon: markRaw(DataAnalysis),
    color: '#00bcd4',
    bgColor: 'rgba(0, 188, 212, 0.1)',
    routePath: '/dashboard/statistics'
  },
  {
    id: 10,
    title: '会议日程',
    description: '查看近期会议安排',
    icon: markRaw(ChatDotRound),
    color: '#e6a23c',
    bgColor: 'rgba(230, 162, 60, 0.1)',
    routePath: '/dashboard/calendar'
  },
  {
    id: 12,
    title: '数据总览',
    description: '查看系统概览数据',
    icon: markRaw(DataAnalysis),
    color: '#409eff',
    bgColor: 'rgba(64, 158, 255, 0.1)',
    routePath: '/dashboard/overview'
  }
]

const quickActions = computed(() => {
  const role = userStore.userRole

  return baseQuickActions
    .filter((action) => {
      switch (action.id) {
        case 1:
          return permStore.canCreateProject
        case 2:
          return permStore.canSubmitReimbursement || role === 'finance_staff'
        case 3:
          return permStore.canCreateAchievement
        case 5:
          return permStore.canReadFund
        case 6:
          return permStore.canReadAchievement
        default:
          return true
      }
    })
    .map((action) => {
      if (action.id === 2 && role === 'finance_staff') {
        return {
          ...action,
          title: '报销审批',
          description: '处理待审批的报销申请',
          routePath: '/fund/reimbursement-approval'
        }
      }
      return action
    })
})

const operationGuides = ref([
  {
    id: 1,
    title: '如何申报新项目',
    icon: markRaw(DocumentAdd),
    color: '#409eff',
    steps: [
      '进入项目申报页面。',
      '填写项目基本信息和研究内容。',
      '补充预算、计划和附件材料。',
      '提交申请并等待审核。'
    ]
  },
  {
    id: 2,
    title: '如何提交经费报销',
    icon: markRaw(Money),
    color: '#67c23a',
    steps: [
      '进入经费报销页面。',
      '选择所属项目和经费科目。',
      '填写报销金额和用途说明。',
      '上传票据附件并提交申请。'
    ]
  },
  {
    id: 3,
    title: '如何登记科研成果',
    icon: markRaw(Trophy),
    color: '#e6a23c',
    steps: [
      '进入成果登记页面。',
      '选择成果类型。',
      '填写成果明细和作者信息。',
      '上传证明材料并提交。'
    ]
  },
  {
    id: 4,
    title: '如何提交项目变更',
    icon: markRaw(Edit),
    color: '#e6a23c',
    steps: [
      '在项目列表中找到目标项目。',
      '进入项目变更页面。',
      '填写变更原因和调整内容。',
      '提交后等待审核。'
    ]
  },
  {
    id: 5,
    title: '如何提交项目结题',
    icon: markRaw(Checked),
    color: '#67c23a',
    steps: [
      '确认项目研究任务已完成。',
      '准备结题报告和相关成果材料。',
      '填写结题信息并上传附件。',
      '提交结题申请。'
    ]
  }
])

const defaultLinks = [
  { id: 1, title: '国家自然科学基金委', url: 'https://www.nsfc.gov.cn', icon: markRaw(Link) },
  { id: 2, title: '科学技术部', url: 'https://www.most.gov.cn', icon: markRaw(Link) },
  { id: 3, title: '中国知网', url: 'https://www.cnki.net', icon: markRaw(Document) },
  { id: 4, title: 'PubMed', url: 'https://pubmed.ncbi.nlm.nih.gov', icon: markRaw(Document) },
  { id: 5, title: '系统帮助文档', url: '/help/docs', icon: markRaw(Folder) },
  { id: 6, title: '系统设置', url: '/settings', icon: markRaw(Setting) }
]

const normalizeServerLink = (link) => ({
  ...link,
  icon: iconMap[link.icon] || markRaw(Link)
})

const pushRecentAction = (action, time) => {
  const existingIndex = recentActions.value.findIndex((item) => item.action.id === action.id)
  if (existingIndex !== -1) {
    recentActions.value.splice(existingIndex, 1)
  }

  recentActions.value.unshift({
    id: Date.now(),
    action,
    time
  })

  if (recentActions.value.length > 10) {
    recentActions.value = recentActions.value.slice(0, 10)
  }
}

const handleAction = async (action) => {
  pushRecentAction(
    action,
    new Date().toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  )

  try {
    await saveRecentAction(action.id)
  } catch (error) {
    console.error('save recent action failed', error)
  }

  const fullPath = `${getRoutePrefix()}${action.routePath}`
  if (router.currentRoute.value.path === fullPath) {
    ElMessage.info('当前已在该页面')
    return
  }

  try {
    await router.push(fullPath)
  } catch (error) {
    console.error('route navigation failed', error)
    ElMessage.warning('该功能页面暂未开放')
  }
}

const loadCommonLinks = async () => {
  try {
    const res = await getCommonLinks()
    const items = Array.isArray(res.data) ? res.data : []
    commonLinks.value = items.length > 0 ? items.map(normalizeServerLink) : [...defaultLinks]
  } catch (error) {
    console.error('load common links failed', error)
    commonLinks.value = [...defaultLinks]
  }
}

const loadRecentActions = async () => {
  try {
    const res = await getRecentActions()
    const items = Array.isArray(res.data) ? res.data : []
    recentActions.value = items
      .map((item) => {
        const action = quickActions.value.find((candidate) => candidate.id === item.actionId)
        if (!action) {
          return null
        }
        return {
          id: item.id,
          action,
          time: item.time
        }
      })
      .filter(Boolean)
  } catch (error) {
    console.error('load recent actions failed', error)
  }
}

const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([loadCommonLinks(), loadRecentActions()])
  } finally {
    loading.value = false
  }
}

const handleClearRecent = () => {
  ElMessageBox.confirm('确定要清空最近使用记录吗？', '清空记录', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await clearRecentActions()
      } catch (error) {
        console.error('clear recent actions failed', error)
      }
      recentActions.value = []
      ElMessage.success('已清空记录')
    })
    .catch(() => {})
}

const handleAddLink = () => {
  linkDialogTitle.value = '添加链接'
  currentLink.value = null
  linkForm.title = ''
  linkForm.url = ''
  linkForm.icon = 'Link'
  linkDialogVisible.value = true
}

const handleEditLink = (link) => {
  linkDialogTitle.value = '编辑链接'
  currentLink.value = link
  linkForm.title = link.title
  linkForm.url = link.url
  linkForm.icon = Object.keys(iconMap).find((key) => iconMap[key] === link.icon) || 'Link'
  linkDialogVisible.value = true
}

const removeLinkFromList = (id) => {
  const index = commonLinks.value.findIndex((item) => item.id === id)
  if (index !== -1) {
    commonLinks.value.splice(index, 1)
  }
}

const handleDeleteLink = (link) => {
  ElMessageBox.confirm('确定要删除这个链接吗？', '删除链接', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteCommonLink(link.id)
      } catch (error) {
        console.error('delete common link failed', error)
      }
      removeLinkFromList(link.id)
      ElMessage.success('删除成功')
    })
    .catch(() => {})
}

const handleSubmitLink = async () => {
  if (!linkForm.title || !linkForm.url) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const linkData = {
    title: linkForm.title,
    url: linkForm.url,
    icon: linkForm.icon
  }

  try {
    if (currentLink.value) {
      await updateCommonLink(currentLink.value.id, linkData)
      currentLink.value.title = linkForm.title
      currentLink.value.url = linkForm.url
      currentLink.value.icon = iconMap[linkForm.icon] || markRaw(Link)
      ElMessage.success('编辑成功')
    } else {
      await addCommonLink(linkData)
      commonLinks.value.push({
        id: Date.now(),
        title: linkForm.title,
        url: linkForm.url,
        icon: iconMap[linkForm.icon] || markRaw(Link)
      })
      ElMessage.success('添加成功')
    }
    linkDialogVisible.value = false
  } catch (error) {
    console.error('save common link failed', error)
    if (currentLink.value) {
      currentLink.value.title = linkForm.title
      currentLink.value.url = linkForm.url
      currentLink.value.icon = iconMap[linkForm.icon] || markRaw(Link)
      ElMessage.success('编辑成功')
    } else {
      commonLinks.value.push({
        id: Date.now(),
        title: linkForm.title,
        url: linkForm.url,
        icon: iconMap[linkForm.icon] || markRaw(Link)
      })
      ElMessage.success('添加成功')
    }
    linkDialogVisible.value = false
  }
}

const handleOpenLink = (link) => {
  if (link.url.startsWith('http')) {
    window.open(link.url, '_blank')
    return
  }

  const fullPath = `${getRoutePrefix()}${link.url}`
  router.push(fullPath).catch(() => {
    router.push(link.url).catch(() => {
      ElMessage.warning('页面不存在')
    })
  })
}

onMounted(() => {
  loadAllData()
})
</script>

<style scoped>
.dashboard-quick {
  padding: 0;
}

.header-card {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1a3a5f;
}

.quick-actions-row {
  margin-bottom: 20px;
}

.action-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  padding: 20px;
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.action-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  margin-right: 16px;
  flex-shrink: 0;
}

.action-content {
  flex: 1;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 13px;
  color: #909399;
}

.action-arrow {
  color: #c0c4cc;
  font-size: 18px;
  transition: all 0.3s;
}

.action-card:hover .action-arrow {
  color: #409eff;
  transform: translateX(4px);
}

.recent-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.recent-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recent-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
}

.recent-item:hover {
  background: #e6f0ff;
}

.recent-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  margin-right: 12px;
  flex-shrink: 0;
}

.recent-content {
  flex: 1;
}

.recent-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.recent-time {
  font-size: 12px;
  color: #909399;
}

.recent-arrow {
  color: #c0c4cc;
  font-size: 16px;
}

.links-card {
  margin-bottom: 20px;
}

.link-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 12px;
}

.link-item:hover {
  background: #e6f0ff;
}

.link-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
  margin-right: 12px;
  flex-shrink: 0;
}

.link-content {
  flex: 1;
  min-width: 0;
}

.link-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.link-url {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.link-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s;
}

.link-item:hover .link-actions {
  opacity: 1;
}

.guide-card {
  margin-bottom: 20px;
}

.guide-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.guide-content {
  padding: 12px 0;
}

.guide-steps {
  margin: 0;
  padding-left: 24px;
  color: #606266;
  line-height: 1.8;
}

.guide-steps li {
  margin-bottom: 8px;
}

@media (max-width: 768px) {
  .quick-actions-row .el-col {
    margin-bottom: 0;
  }

  .action-card {
    margin-bottom: 12px;
  }
}
</style>
