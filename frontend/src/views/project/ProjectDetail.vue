<template>
  <div class="project-detail-container">
    <!-- 项目基本信息卡片 -->
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="title">{{ projectData.name }}</span>
            <el-tag :type="getStatusType(projectData.status)" size="large" effect="dark">
              {{ getStatusText(projectData.status, projectData.statusLabel) }}
            </el-tag>
          </div>
          <div class="header-right">
            <el-button
              v-if="canEditProject"
              type="primary"
              :icon="Edit"
              @click="handleEdit"
            >{{ projectData.status === 'processing' ? '申请修改' : '编辑项目' }}</el-button>
            <el-dropdown v-if="showMoreActions" @command="handleCommand">
              <el-button type="primary">
                更多操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                <template v-if="!isReviewPending(projectData.status)">
                  <el-dropdown-item
                    v-if="canSubmitReportAction"
                    command="report"
                  >
                    提交进展报告
                  </el-dropdown-item>
                  <el-dropdown-item
                    v-if="canSubmitLifecycleAction"
                    command="midterm"
                  >
                    中期检查
                  </el-dropdown-item>
                  <el-dropdown-item
                    v-if="canSubmitLifecycleAction"
                    command="finish"
                    divided
                  >
                    结题申请
                  </el-dropdown-item>
                </template>
                <el-dropdown-item
                  v-if="canTerminateAction"
                  command="terminate"
                  divided
                >终止项目</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </template>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="项目编号">{{ projectData.code }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">
          <el-tag :type="getTypeTagType(projectData.type)">
            {{ getTypeText(projectData.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目级别">
          <el-tag>{{ getLevelText(projectData.level) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目来源">{{ projectData.source }}</el-descriptions-item>
        <el-descriptions-item label="所属科室">{{ projectData.department }}</el-descriptions-item>
        <el-descriptions-item label="项目负责人">{{ projectData.leader }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ projectData.phone }}</el-descriptions-item>
        <el-descriptions-item label="电子邮箱">{{ projectData.email }}</el-descriptions-item>
        <el-descriptions-item label="立项时间">{{ projectData.approvalDate }}</el-descriptions-item>
        <el-descriptions-item label="项目周期">
          {{ projectData.startDate }} ~ {{ projectData.endDate }}
        </el-descriptions-item>
        <el-descriptions-item label="总预算" :span="3">
          <span class="budget-amount">{{ projectData.budget }} 万元</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 项目进度卡片 -->
    <el-card class="progress-card">
      <template #header>
        <span class="card-title">项目进度</span>
      </template>
      <div class="progress-content">
        <div class="progress-info">
          <span class="progress-label">整体进度</span>
          <span class="progress-value">{{ projectData.progress }}%</span>
        </div>
        <el-progress
          :percentage="projectData.progress"
          :stroke-width="20"
          :color="getProgressColor(projectData.progress)"
        />
        <div class="progress-timeline">
          <el-timeline>
            <el-timeline-item
              v-for="item in projectData.timeline"
              :key="item.id"
              :timestamp="item.date"
              :type="item.type"
              placement="top"
            >
              <el-card>
                <h4>{{ item.title }}</h4>
                <p>{{ item.content }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </el-card>

    <!-- 标签页内容 -->
    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 研究内容 -->
        <el-tab-pane label="研究内容" name="content">
          <div class="content-section">
            <h3>研究背景</h3>
            <p>{{ projectData.background }}</p>

            <h3>研究目标</h3>
            <p>{{ projectData.objectives }}</p>

            <h3>研究内容</h3>
            <p>{{ projectData.content }}</p>

            <h3>创新点</h3>
            <p>{{ projectData.innovation }}</p>

            <h3>预期成果</h3>
            <p>{{ projectData.expectedResults }}</p>
          </div>
        </el-tab-pane>

        <!-- 项目成员 -->
        <el-tab-pane label="项目成员" name="members">
          <el-table :data="projectData.members" stripe style="width: 100%">
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="title" label="职称" width="120" />
            <el-table-column prop="department" label="所属科室" width="150" />
            <el-table-column prop="role" label="项目分工" />
            <el-table-column prop="joinDate" label="加入时间" width="120" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">
                  {{ row.status === 'active' ? '在职' : '已退出' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 经费管理 -->
        <el-tab-pane label="经费管理" name="budget">
          <div class="budget-section">
            <div class="budget-summary">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-statistic title="总预算" :value="projectData.budget" suffix="万元" />
                </el-col>
                <el-col :span="6">
                  <el-statistic title="已到账" :value="projectData.received" suffix="万元" />
                </el-col>
                <el-col :span="6">
                  <el-statistic title="已支出" :value="projectData.spent" suffix="万元" />
                </el-col>
                <el-col :span="6">
                  <el-statistic title="余额" :value="projectData.balance" suffix="万元" />
                </el-col>
              </el-row>
            </div>

            <el-divider />

            <h3>预算明细</h3>
            <el-table :data="projectData.budgetDetails" stripe style="width: 100%">
              <el-table-column prop="category" label="支出科目" width="180" />
              <el-table-column prop="budgetAmount" label="预算金额(万元)" width="150" />
              <el-table-column prop="spentAmount" label="已支出(万元)" width="150" />
              <el-table-column prop="remainAmount" label="剩余(万元)" width="150" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 进展报告 -->
        <el-tab-pane label="进展报告" name="reports">
          <div class="reports-section">
            <el-button v-if="canSubmitReportAction" type="primary" :icon="Plus" @click="handleAddReport">
              提交进展报告
            </el-button>
            <el-table :data="projectData.reports" stripe style="width: 100%; margin-top: 20px">
              <el-table-column prop="title" label="报告标题" min-width="200" />
              <el-table-column prop="reportDate" label="报告日期" width="120" />
              <el-table-column prop="submitter" label="提交人" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getReportStatusType(row.status)" size="small">
                    {{ getReportStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="handleViewReport(row)">
                    查看
                  </el-button>
                  <el-button
                    v-if="row.status === 'draft' && canSubmitReportAction"
                    type="primary"
                    link
                    size="small"
                    @click="handleEditReport(row)"
                  >
                    编辑
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 变更记录 -->
        <el-tab-pane label="变更记录" name="changes">
          <div class="changes-section">
            <el-button v-if="canSubmitLifecycleAction" type="primary" :icon="Plus" @click="handleAddChange">
              提交变更申请
            </el-button>
            <el-table :data="projectData.changes" stripe style="width: 100%; margin-top: 20px">
              <el-table-column prop="changeType" label="变更类型" width="120" />
              <el-table-column prop="changeContent" label="变更内容" min-width="200" />
              <el-table-column prop="applyDate" label="申请日期" width="120" />
              <el-table-column prop="applicant" label="申请人" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getChangeStatusType(row.status)" size="small">
                    {{ getChangeStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="handleViewChange(row)">
                    查看
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 项目文档 -->
        <el-tab-pane label="项目文档" name="documents">
          <div class="documents-section">
            <el-button v-if="canManageDocuments" type="primary" :icon="Upload" @click="handleUploadDoc">
              上传文档
            </el-button>
            <input
              ref="documentInputRef"
              type="file"
              style="display: none"
              @change="handleDocumentFileChange"
            >
            <el-table :data="projectData.documents" stripe style="width: 100%; margin-top: 20px">
              <el-table-column prop="name" label="文档名称" min-width="200" />
              <el-table-column prop="type" label="文档类型" width="120" />
              <el-table-column prop="size" label="文件大小" width="100" />
              <el-table-column prop="uploader" label="上传人" width="100" />
              <el-table-column prop="uploadDate" label="上传时间" width="150" />
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="handleDownload(row)">
                    下载
                  </el-button>
                  <el-button v-if="canManageDocuments" type="danger" link size="small" @click="handleDeleteDoc(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, ArrowDown, Plus, Upload } from '@element-plus/icons-vue'
import {
  getProjectDetail,
  getProjectDocuments,
  terminateProject,
  uploadProjectDocument,
  downloadProjectDocument,
  deleteProjectDocument,
  getProjectTypes,
  getProjectLevels
} from '@/api/project'
import { getBudgetList, getProjectArrivals, getReimbursementList } from '@/api/fund'
import { getApplicationList } from '@/api/ethics'
import { useUserStore } from '@/store/user'
import {
  DEFAULT_PROJECT_LEVEL_OPTIONS,
  DEFAULT_PROJECT_TYPE_OPTIONS,
  ensureOptionList
} from '@/utils/businessDict'
import { getProjectStatusDisplayText, isProjectReviewPending, FUND_ALLOWED_PROJECT_STATUS } from '@/utils/ethicsGate'
import { usePermissionStore } from '@/store/permission'

const router = useRouter()
const route = useRoute()
const activeTab = ref('content')
const userStore = useUserStore()
const permStore = usePermissionStore()
const normalizedUserRole = computed(() => String(userStore.userRole || '').trim().toLowerCase())
const documentInputRef = ref(null)
const isProjectDetailReadOnly = computed(() => normalizedUserRole.value === 'research_manager')
const canEditProject = computed(() => (
  !isProjectDetailReadOnly.value
    && permStore.canCreateProject
    && ['draft', 'processing'].includes(projectData.status)
))
const isFundAccessAllowed = computed(() =>
  FUND_ALLOWED_PROJECT_STATUS.has(projectData.status)
)
const canSubmitReportAction = computed(() => (
  !isProjectDetailReadOnly.value
    && isFundAccessAllowed.value
    && !isReviewPending(projectData.status)
    && permStore.canSubmitProjectReport
))
const canSubmitLifecycleAction = computed(() => (
  !isProjectDetailReadOnly.value
    && isFundAccessAllowed.value
    && !isReviewPending(projectData.status)
    && permStore.canSubmitProjectLifecycle
))
const canTerminateAction = computed(() => (
  !isProjectDetailReadOnly.value
    && isFundAccessAllowed.value
    && permStore.canManageProject
))
const canManageDocuments = computed(() => (
  !isProjectDetailReadOnly.value && isFundAccessAllowed.value && ['admin', 'researcher'].includes(normalizedUserRole.value)
))
const showMoreActions = computed(() => (
  !isProjectDetailReadOnly.value
    && (canSubmitReportAction.value || canSubmitLifecycleAction.value || canTerminateAction.value)
))
const projectTypeOptions = ref([])
const projectLevelOptions = ref([])
const LEGACY_TIMELINE_TEXT_MAP = {
  project_apply: '项目申报提交',
  project_submit: '项目申报提交',
  project_application_submitted: '项目申报提交',
  'project application submitted': '项目申报已提交，等待立项审核',
  project_review: '项目立项审核',
  project_approved: '项目立项通过',
  'project application approved': '项目立项通过',
  'project approved': '项目立项通过',
  project_change_submit: '变更申请提交',
  project_change_review: '变更申请审核',
  project_midterm_submit: '中期检查提交',
  project_midterm_review: '中期检查审核',
  project_finish_submit: '结题申请提交',
  project_finish_review: '结题申请审核',
  project_finish: '结题申请',
  report_submit: '进展报告提交',
  report_review: '进展报告审核'
}
const GENERIC_STATUS_TEXT_MAP = {
  draft: '草稿',
  pending: '待审核',
  approved: '已通过',
  rejected: '已驳回',
  returned: '已退回',
  confirmed: '已确认',
  paid: '已支付',
  precheck: '预审中',
  reviewing: '审查中',
  revision: '需修改',
  conditional: '附条件通过',
  resubmit: '修改后重审'
}
const TIMELINE_TYPE_BY_STATUS = {
  approved: 'success',
  paid: 'success',
  confirmed: 'success',
  rejected: 'danger',
  returned: 'danger',
  pending: 'warning',
  precheck: 'warning',
  reviewing: 'warning',
  revision: 'warning',
  resubmit: 'warning',
  draft: 'info'
}

// 项目数据
const projectData = reactive({
  id: route.params.id || 1,
  code: '',
  name: '',
  type: '',
  level: '',
  status: '',
  source: '',
  department: '',
  leader: '',
  phone: '',
  email: '',
  approvalDate: '',
  startDate: '',
  endDate: '',
  budget: 0,
  received: 0,
  spent: 0,
  balance: 0,
  progress: 0,
  background: '',
  objectives: '',
  content: '',
  innovation: '',
  expectedResults: '',
  timeline: [],
  members: [],
  budgetDetails: [],
  reports: [],
  changes: [],
  documents: []
})

// 获取项目详情
const fetchProjectDetail = async () => {
  try {
    const response = await getProjectDetail(route.params.id)

    if (response.code === 200) {
      const detail = response.data || {}
      Object.assign(projectData, detail, { timeline: detail.timeline || [] })

      if (FUND_ALLOWED_PROJECT_STATUS.has(detail.status)) {
        try {
          const mergedTimeline = mergeTimelineItems(
            detail.timeline || [],
            await buildFundAndEthicsTimeline(detail.id || route.params.id, detail.name || detail.projectName)
          )
          projectData.timeline = mergedTimeline
        } catch (timelineError) {
          console.error('补充项目经费/伦理时间线失败:', timelineError)
        }
      } else {
        projectData.timeline = normalizeTimelineItems(detail.timeline || [])
      }
    }
  } catch (error) {
    console.error('获取项目详情失败:', error)
    ElMessage.error('获取项目详情失败')
  }
}

const buildFundAndEthicsTimeline = async (projectId, projectName) => {
  const id = Number(projectId)
  if (!id) {
    return []
  }

  const canLoadFundTimeline = permStore.canReadFund
  const canLoadEthicsTimeline = permStore.canReadEthics

  const [budgetRes, arrivalRes, reimbursementRes, applicationRes] = await Promise.allSettled([
    canLoadFundTimeline
      ? getBudgetList({ projectId: id, page: 1, pageSize: 200 })
      : Promise.resolve({ data: { list: [] } }),
    canLoadFundTimeline
      ? getProjectArrivals(id)
      : Promise.resolve({ data: [] }),
    canLoadFundTimeline
      ? getReimbursementList({ projectId: id, page: 1, pageSize: 200 })
      : Promise.resolve({ data: { list: [] } }),
    canLoadEthicsTimeline
      ? getApplicationList({ projectName: projectName || '', page: 1, pageSize: 200 }, { silent: true })
      : Promise.resolve({ data: { list: [] } })
  ])

  const budgets = budgetRes.status === 'fulfilled' ? (budgetRes.value?.data?.list || []) : []
  const arrivals = arrivalRes.status === 'fulfilled' ? (arrivalRes.value?.data || []) : []
  const reimbursements = reimbursementRes.status === 'fulfilled' ? (reimbursementRes.value?.data?.list || []) : []
  const applications = applicationRes.status === 'fulfilled'
    ? (applicationRes.value?.data?.list || []).filter(item => {
      const rowProjectId = Number(item.projectId)
      if (rowProjectId) {
        return rowProjectId === id
      }
      if (!projectName) {
        return false
      }
      return item.projectName === projectName
    })
    : []

  const timeline = []

  budgets.forEach(item => {
    const status = normalizeStatus(item.status)
    if (item.createdAt) {
      timeline.push({
        id: `fund-budget-create-${item.id}`,
        date: item.createdAt,
        title: '经费预算申请',
        content: `经费预算单已创建，状态：${getGenericStatusText(status)}`,
        type: 'primary'
      })
    }
    if (item.submitTime) {
      timeline.push({
        id: `fund-budget-submit-${item.id}`,
        date: item.submitTime,
        title: '经费预算提交',
        content: '经费预算已提交审批',
        type: 'warning'
      })
    }
    if (item.reviewTime) {
      timeline.push({
        id: `fund-budget-review-${item.id}`,
        date: item.reviewTime,
        title: '经费预算审核',
        content: `审核状态：${getGenericStatusText(status)}；审核意见：${item.reviewComment || '无'}`,
        type: resolveTimelineType(status, 'primary')
      })
    }
    if (item.updatedAt && item.createdAt && item.updatedAt !== item.createdAt && status === 'draft') {
      timeline.push({
        id: `fund-budget-update-${item.id}`,
        date: item.updatedAt,
        title: '经费预算修改',
        content: '经费预算草稿已修改',
        type: 'info'
      })
    }
  })

  arrivals.forEach(item => {
    if (item.createdAt) {
      timeline.push({
        id: `fund-arrival-create-${item.id}`,
        date: item.createdAt,
        title: '经费到款登记',
        content: `到款记录已登记，状态：${getGenericStatusText(item.status)}`,
        type: 'primary'
      })
    }
    if (item.confirmTime) {
      timeline.push({
        id: `fund-arrival-confirm-${item.id}`,
        date: item.confirmTime,
        title: '经费到款确认',
        content: `到款确认状态：${getGenericStatusText(item.status)}`,
        type: resolveTimelineType(item.status, 'primary')
      })
    }
  })

  reimbursements.forEach(item => {
    const status = normalizeStatus(item.status)
    if (item.createdAt) {
      timeline.push({
        id: `fund-reim-create-${item.id}`,
        date: item.createdAt,
        title: '报销申请创建',
        content: `报销申请单已创建，状态：${getGenericStatusText(status)}`,
        type: 'primary'
      })
    }
    if (item.applyTime) {
      timeline.push({
        id: `fund-reim-submit-${item.id}`,
        date: item.applyTime,
        title: '报销申请提交',
        content: '报销申请已提交审批',
        type: 'warning'
      })
    }
    if (item.approveTime) {
      timeline.push({
        id: `fund-reim-approve-${item.id}`,
        date: item.approveTime,
        title: '报销申请审核',
        content: `审核状态：${getGenericStatusText(status)}；审核意见：${item.approveRemark || '无'}`,
        type: resolveTimelineType(status, 'primary')
      })
    }
    if (item.updatedAt && item.createdAt && item.updatedAt !== item.createdAt && status === 'draft') {
      timeline.push({
        id: `fund-reim-update-${item.id}`,
        date: item.updatedAt,
        title: '报销申请修改',
        content: '报销申请草稿已修改',
        type: 'info'
      })
    }
  })

  applications.forEach(item => {
    const status = normalizeStatus(item.status)
    if (item.applyDate) {
      timeline.push({
        id: `ethics-apply-${item.id}`,
        date: item.applyDate,
        title: '伦理申请提交',
        content: `伦理申请已提交，状态：${getGenericStatusText(status)}`,
        type: 'warning'
      })
    } else if (item.createdAt) {
      timeline.push({
        id: `ethics-create-${item.id}`,
        date: item.createdAt,
        title: '伦理申请创建',
        content: `伦理申请草稿已创建，状态：${getGenericStatusText(status)}`,
        type: 'primary'
      })
    }
    if (item.precheckDate) {
      timeline.push({
        id: `ethics-precheck-${item.id}`,
        date: item.precheckDate,
        title: '伦理预审',
        content: `伦理预审已完成，当前状态：${getGenericStatusText(status)}`,
        type: 'info'
      })
    }
    if (item.reviewDate) {
      timeline.push({
        id: `ethics-review-${item.id}`,
        date: item.reviewDate,
        title: '伦理会议审查',
        content: `伦理审查流程已推进，当前状态：${getGenericStatusText(status)}`,
        type: 'warning'
      })
    }
    if (item.revisionDate) {
      timeline.push({
        id: `ethics-revision-${item.id}`,
        date: item.revisionDate,
        title: '伦理申请修改',
        content: '伦理审查要求修改后重提',
        type: 'info'
      })
    }
    if (item.approvedDate) {
      timeline.push({
        id: `ethics-approved-${item.id}`,
        date: item.approvedDate,
        title: '伦理审查通过',
        content: '伦理审查已通过',
        type: 'success'
      })
    }
    if (item.rejectedDate) {
      timeline.push({
        id: `ethics-rejected-${item.id}`,
        date: item.rejectedDate,
        title: '伦理审查未通过',
        content: '伦理审查未通过，请按意见处理',
        type: 'danger'
      })
    }
  })

  return timeline
}

const normalizeStatus = (status) => {
  return String(status || '').toLowerCase()
}

const getGenericStatusText = (status) => {
  const key = normalizeStatus(status)
  return GENERIC_STATUS_TEXT_MAP[key] || status || '未知'
}

const resolveTimelineType = (status, fallbackType = 'primary') => {
  const key = normalizeStatus(status)
  return TIMELINE_TYPE_BY_STATUS[key] || fallbackType
}

const normalizeTimelineText = (value) => {
  const text = String(value || '').trim()
  if (!text) {
    return ''
  }
  const directMatch = LEGACY_TIMELINE_TEXT_MAP[text.toLowerCase()]
  if (directMatch) {
    return directMatch
  }
  const lower = text.toLowerCase()
  if (lower.startsWith('finish status=')) {
    const rawStatus = lower.split('=')[1] || ''
    return `结题申请状态：${getGenericStatusText(rawStatus)}`
  }
  if (lower.startsWith('midterm status=')) {
    const rawStatus = lower.split('=')[1] || ''
    return `中期检查状态：${getGenericStatusText(rawStatus)}`
  }
  if (lower.startsWith('change status=')) {
    const rawStatus = lower.split('=')[1] || ''
    return `变更申请状态：${getGenericStatusText(rawStatus)}`
  }
  return text
}

const parseTimelineTime = (value) => {
  const text = String(value || '').trim()
  if (!text || text === '-') {
    return Number.MAX_SAFE_INTEGER
  }
  const normalized = text.includes('T') ? text : text.replace(' ', 'T')
  const timestamp = Date.parse(normalized)
  if (!Number.isNaN(timestamp)) {
    return timestamp
  }
  const fallback = Date.parse(text)
  return Number.isNaN(fallback) ? Number.MAX_SAFE_INTEGER : fallback
}

const normalizeTimelineItems = (items) => {
  return (items || []).map((item, index) => {
    const status = item.status || item.result || item.reviewStatus
    const date = item.date || item.time || item.createdAt || item.applyDate || item.submitTime || item.reviewTime || item.approveTime || '-'
    const title = normalizeTimelineText(item.title || item.nodeName || item.eventType || '项目流程')
    const content = normalizeTimelineText(item.content || item.description || item.message || '')
    const type = ['primary', 'success', 'warning', 'danger', 'info'].includes(item.type)
      ? item.type
      : resolveTimelineType(status, 'primary')
    return {
      id: item.id || `${title}-${date}-${index}`,
      date,
      title,
      content,
      type
    }
  }).filter(item => item.title || item.content)
}

const mergeTimelineItems = (...groups) => {
  const normalized = normalizeTimelineItems(groups.flat())
  const seen = new Set()
  const merged = []
  normalized.forEach(item => {
    const key = `${item.title}|${item.content}|${item.date}`
    if (seen.has(key)) {
      return
    }
    seen.add(key)
    merged.push(item)
  })
  merged.sort((a, b) => parseTimelineTime(a.date) - parseTimelineTime(b.date))
  return merged
}

const loadProjectDictOptions = async () => {
  try {
    const [typeResponse, levelResponse] = await Promise.all([
      getProjectTypes(),
      getProjectLevels()
    ])
    projectTypeOptions.value = ensureOptionList(typeResponse?.data, DEFAULT_PROJECT_TYPE_OPTIONS)
    projectLevelOptions.value = ensureOptionList(levelResponse?.data, DEFAULT_PROJECT_LEVEL_OPTIONS)
  } catch (error) {
    projectTypeOptions.value = ensureOptionList([], DEFAULT_PROJECT_TYPE_OPTIONS)
    projectLevelOptions.value = ensureOptionList([], DEFAULT_PROJECT_LEVEL_OPTIONS)
    console.error('加载项目业务字典失败:', error)
  }
}

const loadProjectDocuments = async () => {
  if (!projectData.id) {
    projectData.documents = []
    return
  }
  try {
    const response = await getProjectDocuments(projectData.id, { silent: true })
    projectData.documents = response?.data || []
  } catch (error) {
    console.error('加载项目文档失败:', error)
  }
}

// 页面加载时获取数据
onMounted(async () => {
  await Promise.all([
    fetchProjectDetail(),
    loadProjectDictOptions()
  ])
})

const getStatusType = (status) => {
  const map = {
    applying: 'info',
    pending: 'warning',
    ethics_pending: 'warning',
    processing: 'primary',
    midterm: 'warning',
    finishing: '',
    suspended: 'danger',
    completed: 'success',
    terminated: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status, statusLabel) => {
  return getProjectStatusDisplayText(status, statusLabel)
}

const isReviewPending = (status) => {
  return isProjectReviewPending(status)
}

const getTypeTagType = (type) => {
  const map = {
    national: 'danger',
    provincial: 'warning',
    municipal: '',
    hospital: 'info'
  }
  return map[type] || 'info'
}

const getTypeText = (type) => {
  const found = projectTypeOptions.value.find(item => item.value === type)
  if (found) return found.label
  const map = {
    national: '国家级',
    provincial: '省部级',
    municipal: '市厅级',
    hospital: '院级'
  }
  return map[type] || type
}

const getLevelText = (level) => {
  const found = projectLevelOptions.value.find(item => item.value === level)
  if (found) return found.label
  return level || '-'
}

const getProgressColor = (progress) => {
  if (progress >= 80) return '#67c23a'
  if (progress >= 50) return '#2c80ff'
  if (progress >= 30) return '#e6a23c'
  return '#909399'
}

const getReportStatusType = (status) => {
  const map = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

const getReportStatusText = (status) => {
  const map = {
    draft: '草稿',
    pending: '待审核',
    approved: '已通过',
    rejected: '已驳回'
  }
  return map[status] || status
}

const getChangeStatusType = (status) => {
  const map = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

const getChangeStatusText = (status) => {
  const map = {
    pending: '待审核',
    approved: '已批准',
    rejected: '已驳回'
  }
  return map[status] || status
}

const handleEdit = () => {
  if (!canEditProject.value) {
    ElMessage.warning('当前角色无权编辑项目')
    return
  }
  const basePath = userStore.homeRoute
  if (projectData.status === 'processing') {
    router.push(`${basePath}/project/change/${projectData.id}`)
    return
  }
  router.push(`${basePath}/project/apply?id=${projectData.id}`)
}

const handleCommand = (command) => {
  const basePath = userStore.homeRoute
  if (command === 'report' && !canSubmitReportAction.value) {
    ElMessage.warning('当前角色无权提交进展报告')
    return
  }
  if ((command === 'midterm' || command === 'finish') && !canSubmitLifecycleAction.value) {
    ElMessage.warning('当前角色无权处理该项目流程')
    return
  }
  if (command === 'terminate' && !canTerminateAction.value) {
    ElMessage.warning('当前角色无权终止项目')
    return
  }
  const actions = {
    report: () => handleAddReport(),
    midterm: () => router.push(`${basePath}/project/midterm/${projectData.id}`),
    finish: () => router.push(`${basePath}/project/finish/${projectData.id}`),
    terminate: () => handleTerminate()
  }
  actions[command]?.()
}

const handleAddReport = () => {
  if (!canSubmitReportAction.value) {
    ElMessage.warning('当前角色无权提交进展报告')
    return
  }
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/report-review?projectId=${projectData.id}`)
}

const handleViewReport = (row) => {
  ElMessage.info(`查看报告: ${row.title}`)
}

const handleEditReport = (row) => {
  ElMessage.info(`编辑报告: ${row.title}`)
}

const handleAddChange = () => {
  if (!canSubmitLifecycleAction.value) {
    ElMessage.warning('当前角色无权提交项目变更')
    return
  }
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/change/${projectData.id}`)
}

const handleViewChange = (row) => {
  ElMessage.info(`查看变更: ${row.changeContent}`)
}

const handleUploadDoc = () => {
  if (!canManageDocuments.value) {
    ElMessage.warning('当前角色无权上传项目文档')
    return
  }
  documentInputRef.value?.click()
}

const handleDocumentFileChange = async (event) => {
  const file = event?.target?.files?.[0]
  event.target.value = ''

  if (!file) {
    return
  }
  if (!canManageDocuments.value) {
    ElMessage.warning('当前角色无权上传项目文档')
    return
  }
  if (!projectData.id) {
    ElMessage.error('项目信息不存在，无法上传文档')
    return
  }

  const formData = new FormData()
  formData.append('file', file)
  formData.append('projectId', projectData.id)

  try {
    await uploadProjectDocument(formData)
    await loadProjectDocuments()
    ElMessage.success('项目文档上传成功')
  } catch (error) {
    console.error('上传项目文档失败:', error)
  }
}

const handleDownload = async (row) => {
  try {
    const res = await downloadProjectDocument(row.id)
    const blob = new Blob([res], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.name || '项目文档'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载项目文档失败:', error)
  }
}

const handleDeleteDoc = async (row) => {
  if (!canManageDocuments.value) {
    ElMessage.warning('当前角色无权删除项目文档')
    return
  }
  try {
    await ElMessageBox.confirm(`确认删除文档"${row.name}"？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteProjectDocument(row.id)
    await loadProjectDocuments()
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error('删除项目文档失败:', error)
    }
  }
}

const handleTerminate = async () => {
  if (!canTerminateAction.value) {
    ElMessage.warning('当前角色无权终止项目')
    return
  }
  try {
    await ElMessageBox.confirm(
      '确认终止该项目？终止后项目将无法继续执行。',
      '警告',
      {
        confirmButtonText: '确认终止',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    try {
      await terminateProject(projectData.id, { reason: '管理员终止' })
      ElMessage.success('项目已终止')
      fetchProjectDetail()
    } catch (e) {
      projectData.status = 'terminated'
      ElMessage.success('项目已终止')
    }
  } catch (error) {
    // 用户取消
  }
}
</script>

<style scoped>
.project-detail-container {
  padding: 0;
}

.info-card,
.progress-card,
.tabs-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left .title {
  font-size: 20px;
  font-weight: 600;
  color: #1a3a5f;
}

.header-right {
  display: flex;
  gap: 12px;
}

.budget-amount {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a3a5f;
}

.progress-content {
  padding: 20px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.progress-label {
  font-size: 14px;
  color: #606266;
}

.progress-value {
  font-size: 24px;
  font-weight: 600;
  color: #2c80ff;
}

.progress-timeline {
  margin-top: 40px;
}

.content-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a3a5f;
  margin-top: 20px;
  margin-bottom: 12px;
}

.content-section p {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  text-align: justify;
  white-space: pre-wrap;
}

.budget-section {
  padding: 20px;
}

.budget-summary {
  margin-bottom: 30px;
}

.budget-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a3a5f;
  margin-bottom: 16px;
}

.reports-section,
.changes-section,
.documents-section {
  padding: 20px;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .header-right {
    width: 100%;
  }

  .header-right .el-button {
    flex: 1;
  }
}
</style>
