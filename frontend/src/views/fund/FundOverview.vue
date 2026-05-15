<template>
  <div class="fund-overview">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon budget">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalBudget) }}</div>
              <div class="stat-label">预算总额（万元）</div>
            </div>
          </div>
          <div class="stat-footer">
            <span>涉及项目 {{ overview.projectCount }} 个</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon arrival">
              <el-icon><Download /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalArrival) }}</div>
              <div class="stat-label">到账总额（万元）</div>
            </div>
          </div>
          <div class="stat-footer">
            <span>到账率 {{ arrivalRate }}%</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon expense">
              <el-icon><Upload /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalExpense) }}</div>
              <div class="stat-label">支出总额（万元）</div>
            </div>
          </div>
          <div class="stat-footer">
            <span>执行率 {{ overview.budgetUsageRate }}%</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon balance">
              <el-icon><CreditCard /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalBalance) }}</div>
              <div class="stat-label">结余总额（万元）</div>
            </div>
          </div>
          <div class="stat-footer warning" v-if="overview.warningCount > 0">
            <el-icon><Warning /></el-icon>
            <span>{{ overview.warningCount }} 个预警待处理</span>
          </div>
          <div class="stat-footer" v-else>
            <span>经费使用正常</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-section">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>经费收支趋势</span>
              <el-radio-group v-model="trendType" size="small">
                <el-radio-button value="month">月度</el-radio-button>
                <el-radio-button value="quarter">季度</el-radio-button>
                <el-radio-button value="year">年度</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>支出类别分布</span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 经费收支趋势 -->
    <el-row :gutter="20" class="data-section">
      <el-col :xs="24" :lg="14">
        <el-card class="data-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>各科室经费使用情况</span>
              <el-button type="primary" link @click="goToStatistics">
                查看详情 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="departmentFunds" stripe style="width: 100%">
            <el-table-column prop="department" label="科室" min-width="120" />
            <el-table-column prop="budget" label="预算（万元）" width="100" align="right">
              <template #default="{ row }">
                {{ formatMoney(row.budget) }}
              </template>
            </el-table-column>
            <el-table-column prop="expense" label="支出（万元）" width="100" align="right">
              <template #default="{ row }">
                {{ formatMoney(row.expense) }}
              </template>
            </el-table-column>
            <el-table-column prop="usageRate" label="执行率" width="150">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.usageRate"
                  :color="getProgressColor(row.usageRate)"
                  :stroke-width="12"
                />
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.usageRate)" size="small">
                  {{ getStatusText(row.usageRate) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleDepartmentDetail(row)">
                  详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="10">
        <el-card class="data-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>经费预警</span>
              <el-button type="primary" link @click="goToWarning">
                全部预警 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="warning-list" v-if="warningList.length > 0">
            <div
              v-for="item in warningList"
              :key="item.id"
              class="warning-item"
              @click="handleWarningClick(item)"
            >
              <div class="warning-icon" :class="item.level">
                <el-icon v-if="item.level === 'high'"><CircleCloseFilled /></el-icon>
                <el-icon v-else-if="item.level === 'medium'"><WarningFilled /></el-icon>
                <el-icon v-else><InfoFilled /></el-icon>
              </div>
              <div class="warning-content">
                <div class="warning-title">{{ item.title }}</div>
                <div class="warning-desc">{{ item.description }}</div>
                <div class="warning-time">{{ item.createTime }}</div>
              </div>
              <el-tag :type="getWarningTagType(item.level)" size="small">
                {{ getWarningLevelText(item.level) }}
              </el-tag>
            </div>
          </div>
          <el-empty v-else description="暂无预警信息" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 待办事项 -->
    <el-row :gutter="20" class="todo-section">
      <el-col :xs="24" :lg="24">
        <el-card class="todo-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>待办事项</span>
              <el-button type="primary" link @click="goToReimbursement">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="todo-list" v-if="todoList.length > 0">
            <div
              v-for="item in todoList"
              :key="item.id"
              class="todo-item"
              @click="handleTodoClick(item)"
            >
              <div class="todo-icon">
                <el-icon :color="getTodoIconColor(item.bizType || item.type)">
                  <component :is="getTodoIcon(item.bizType || item.type)" />
                </el-icon>
              </div>
              <div class="todo-content">
                <div class="todo-title">{{ item.title }}</div>
                <div class="todo-desc">{{ item.description }}</div>
              </div>
              <div class="todo-time">{{ item.time }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无待办事项" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近报销记录 -->
    <el-card class="recent-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>最近报销记录</span>
          <el-button type="primary" link @click="goToReimbursement">
            全部记录 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      <el-table :data="recentReimbursements" stripe style="width: 100%">
        <el-table-column prop="code" label="报销单号" width="150" />
        <el-table-column prop="projectName" label="所属项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="amount" label="金额（万元）" width="120" align="right">
          <template #default="{ row }">
            <span class="amount">{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="category" label="支出类别" width="120">
          <template #default="{ row }">
            {{ getCategoryLabel(row.categoryLabel || row.categoryValue || row.category) }}
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getReimbursementStatusType(row.status)" size="small">
              {{ getReimbursementStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 科室经费详情弹窗 -->
    <el-dialog
      v-model="departmentDetailVisible"
      :title="'科室经费详情 - ' + currentDepartment.department"
      width="800px"
      destroy-on-close
    >
      <div class="department-detail-content">
        <!-- 科室经费概览 -->
        <el-row :gutter="20" class="detail-stat-cards">
          <el-col :span="6">
            <div class="detail-stat-card">
              <div class="detail-stat-value">{{ formatMoney(currentDepartment.budget) }}</div>
              <div class="detail-stat-label">预算总额（万元）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="detail-stat-card">
              <div class="detail-stat-value">{{ formatMoney(currentDepartment.arrival) }}</div>
              <div class="detail-stat-label">到账金额（万元）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="detail-stat-card">
              <div class="detail-stat-value">{{ formatMoney(currentDepartment.expense) }}</div>
              <div class="detail-stat-label">支出金额（万元）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="detail-stat-card">
              <div class="detail-stat-value highlight">{{ currentDepartment.usageRate }}%</div>
              <div class="detail-stat-label">执行率</div>
            </div>
          </el-col>
        </el-row>

        <!-- 项目经费明细 -->
        <div class="detail-section">
          <div class="detail-section-title">项目经费明细</div>
          <el-table :data="currentDepartment.projects" stripe border>
            <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="leader" label="负责人" width="100" />
            <el-table-column prop="budget" label="预算（万元）" width="100" align="right">
              <template #default="{ row }">{{ formatMoney(row.budget) }}</template>
            </el-table-column>
            <el-table-column prop="expense" label="支出（万元）" width="100" align="right">
              <template #default="{ row }">{{ formatMoney(row.expense) }}</template>
            </el-table-column>
            <el-table-column prop="balance" label="余额（万元）" width="100" align="right">
              <template #default="{ row }">{{ formatMoney(row.budget - row.expense) }}</template>
            </el-table-column>
            <el-table-column prop="usageRate" label="执行率" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.usageRate"
                  :color="getProgressColor(row.usageRate)"
                  :stroke-width="10"
                />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 支出类别分布 -->
        <div class="detail-section">
          <div class="detail-section-title">支出类别分布</div>
          <el-table :data="currentDepartment.expenseCategories" stripe border>
            <el-table-column prop="category" label="支出类别" width="150">
              <template #default="{ row }">
                {{ getCategoryLabel(row.categoryLabel || row.categoryValue || row.category) }}
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额（万元）" width="120" align="right">
              <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
            </el-table-column>
            <el-table-column prop="percentage" label="占比" width="150">
              <template #default="{ row }">
                <el-progress :percentage="row.percentage" :stroke-width="10" />
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明" min-width="200" show-overflow-tooltip />
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="departmentDetailVisible = false">关闭</el-button>
        <el-button type="primary" @click="goToDepartmentStatistics">查看完整统计</el-button>
      </template>
    </el-dialog>

    <!-- 经费预警详情弹窗 -->
    <el-dialog
      v-model="warningDetailVisible"
      :title="'预警详情'"
      width="650px"
      destroy-on-close
    >
      <div class="warning-detail-content">
        <!-- 预警级别标识 -->
        <div class="warning-level-banner" :class="currentWarning.level">
          <el-icon class="warning-level-icon">
            <CircleCloseFilled v-if="currentWarning.level === 'high'" />
            <WarningFilled v-else-if="currentWarning.level === 'medium'" />
            <InfoFilled v-else />
          </el-icon>
          <span class="warning-level-text">{{ getWarningLevelFullText(currentWarning.level) }}</span>
        </div>

        <!-- 预警基本信息 -->
        <el-descriptions :column="2" border class="warning-descriptions">
          <el-descriptions-item label="预警标题" :span="2">
            {{ currentWarning.title }}
          </el-descriptions-item>
          <el-descriptions-item label="预警类型">
            {{ currentWarning.typeName || '预算预警' }}
          </el-descriptions-item>
          <el-descriptions-item label="预警时间">
            {{ currentWarning.createTime }}
          </el-descriptions-item>
          <el-descriptions-item label="关联项目" :span="2">
            {{ currentWarning.projectName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="所属科室">
            {{ currentWarning.department || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="项目负责人">
            {{ currentWarning.leader || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="预警描述" :span="2">
            {{ currentWarning.description }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 预警指标详情 -->
        <div class="warning-metrics" v-if="currentWarning.metrics">
          <div class="metrics-title">预警指标</div>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="metric-item">
                <div class="metric-label">预算金额</div>
                <div class="metric-value">{{ formatMoney(currentWarning.metrics.budget) }} 万元</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="metric-item">
                <div class="metric-label">已支出</div>
                <div class="metric-value">{{ formatMoney(currentWarning.metrics.expense) }} 万元</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="metric-item">
                <div class="metric-label">使用率</div>
                <div class="metric-value warning-rate" :class="getRateClass(currentWarning.metrics.usageRate)">
                  {{ currentWarning.metrics.usageRate }}%
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="metrics-progress">
            <el-progress
              :percentage="currentWarning.metrics.usageRate"
              :color="getProgressColor(currentWarning.metrics.usageRate)"
              :stroke-width="20"
              :format="(p) => p + '%'"
            />
          </div>
        </div>

        <!-- 处理建议 -->
        <div class="warning-suggestion">
          <div class="suggestion-title">处理建议</div>
          <div class="suggestion-content">
            <p v-for="(suggestion, index) in currentWarning.suggestions" :key="index">
              {{ index + 1 }}. {{ suggestion }}
            </p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="warningDetailVisible = false">关闭</el-button>
        <el-button type="warning" @click="handleIgnoreWarning" v-if="currentWarning.status !== 'ignored'">
          忽略预警
        </el-button>
        <el-button type="primary" @click="handleProcessWarning" v-if="currentWarning.status !== 'handled'">
          处理预警
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  getFundOverview,
  getFundByDepartment,
  getFundTrend,
  getExpenseCategories,
  getReimbursementList,
  getWarningList
} from '@/api/fund'
import { getTodoList } from '@/api/dashboard'
import {
  DEFAULT_EXPENSE_CATEGORY_OPTIONS,
  getExpenseCategoryLabel,
  normalizeExpenseCategoryOptions
} from '@/utils/businessDict'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Wallet,
  Download,
  Upload,
  CreditCard,
  Warning,
  ArrowRight,
  CircleCloseFilled,
  WarningFilled,
  InfoFilled,
  Document,
  Coin
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const normalizedUserRole = computed(() => String(userStore.userRole || '').trim().toLowerCase())

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
let trendChart = null
let categoryChart = null

const departmentDetailVisible = ref(false)
const warningDetailVisible = ref(false)

const currentDepartment = ref({
  department: '',
  budget: 0,
  arrival: 0,
  expense: 0,
  usageRate: 0,
  projects: [],
  expenseCategories: [],
  trendData: {
    months: [],
    expense: [],
    arrival: []
  }
})

const currentWarning = ref({
  id: 0,
  level: 'low',
  title: '',
  description: '',
  createTime: '',
  typeName: '',
  projectName: '',
  department: '',
  leader: '',
  status: 'pending',
  metrics: null,
  suggestions: []
})

const trendType = ref('month')
const expenseCategoryOptions = ref(normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS))
const overview = ref({
  totalBudget: 0,
  totalArrival: 0,
  totalExpense: 0,
  totalBalance: 0,
  budgetUsageRate: 0,
  projectCount: 0,
  warningCount: 0
})

const departmentFunds = ref([])
const warningList = ref([])
const recentReimbursements = ref([])
const todoList = ref([])
const trendData = ref({
  months: [],
  budget: [],
  arrival: [],
  expense: []
})
const categoryChartData = ref([])

const arrivalRate = computed(() => {
  if (overview.value.totalBudget === 0) return '0.0'
  return ((overview.value.totalArrival / overview.value.totalBudget) * 100).toFixed(1)
})

const toNumber = (value) => {
  const numericValue = Number(value)
  return Number.isFinite(numericValue) ? numericValue : 0
}

const formatMoney = (value) => {
  const numericValue = toNumber(value)
  return numericValue.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const formatAmount = (value) => formatMoney(value)

const getCategoryLabel = (value) => getExpenseCategoryLabel(value, expenseCategoryOptions.value)

const getProgressColor = (rate) => {
  if (rate >= 90) return '#F56C6C'
  if (rate >= 70) return '#E6A23C'
  return '#67C23A'
}

const getStatusType = (rate) => {
  if (rate >= 90) return 'danger'
  if (rate >= 70) return 'warning'
  return 'success'
}

const getStatusText = (rate) => {
  if (rate >= 90) return '预警'
  if (rate >= 70) return '关注'
  return '正常'
}

const getWarningTagType = (level) => {
  const types = { high: 'danger', medium: 'warning', low: 'info' }
  return types[level] || 'info'
}

const getWarningLevelText = (level) => {
  const texts = { high: '高', medium: '中', low: '低' }
  return texts[level] || '低'
}

const getWarningLevelFullText = (level) => {
  const texts = { high: '高风险预警', medium: '中风险预警', low: '低风险提示' }
  return texts[level] || '提示'
}

const getReimbursementStatusType = (status) => {
  const types = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    paid: 'success'
  }
  return types[status] || 'info'
}

const getReimbursementStatusText = (status) => {
  const texts = {
    draft: '草稿',
    pending: '待审核',
    approved: '已通过',
    rejected: '已驳回',
    paid: '已支付'
  }
  return texts[status] || '未知'
}

const getTodoIcon = (type) => {
  const icons = {
    fund: Wallet,
    reimbursement: Coin,
    reimbursement_review: Coin,
    budget: Wallet,
    budget_review: Wallet,
    budget_adjustment_review: Wallet,
    arrival: Download,
    warning: Warning
  }
  return icons[type] || Document
}

const getTodoIconColor = (type) => {
  const colors = {
    fund: '#409EFF',
    reimbursement: '#409EFF',
    reimbursement_review: '#409EFF',
    budget: '#67C23A',
    budget_review: '#67C23A',
    budget_adjustment_review: '#E6A23C',
    arrival: '#E6A23C',
    warning: '#F56C6C'
  }
  return colors[type] || '#909399'
}

const getRateClass = (rate) => {
  if (rate >= 90) return 'danger'
  if (rate >= 70) return 'warning'
  return 'normal'
}

const buildWarningSuggestions = (warning = {}) => {
  const suggestions = []
  const usageRate = toNumber(warning.usageRate)
  if (usageRate >= 90) {
    suggestions.push('立即核查支出明细，确认是否存在超支风险')
    suggestions.push('必要时暂停新增报销并评估预算调整方案')
  } else if (usageRate >= 70) {
    suggestions.push('持续跟踪支出趋势，优先核对大额报销')
    suggestions.push('结合项目进度评估后续资金安排')
  } else {
    suggestions.push('保持常规监测，按月复核经费使用情况')
  }
  if (String(warning.status || '') === 'pending') {
    suggestions.push('请尽快完成预警处理并反馈结果')
  }
  return suggestions
}

const normalizeTrendSeries = (values, length) => {
  const series = Array.isArray(values) ? values.map(toNumber) : []
  if (typeof length === 'number' && length > series.length) {
    series.push(...Array.from({ length: length - series.length }, () => 0))
  }
  return typeof length === 'number' ? series.slice(0, length) : series
}

const normalizeTrendData = (data = {}) => {
  const months = Array.isArray(data.months) ? data.months : []
  const length = months.length
  return {
    months,
    budget: normalizeTrendSeries(data.budget, length),
    arrival: normalizeTrendSeries(data.arrival, length),
    expense: normalizeTrendSeries(data.expense, length)
  }
}

const normalizeProjectRow = (row = {}) => ({
  id: row.id,
  code: row.code || row.projectCode || '',
  name: row.name || row.projectName || '',
  projectName: row.projectName || row.name || '',
  projectType: row.projectType || row.type || '',
  projectTypeName: row.projectTypeName || row.typeName || row.type || '',
  department: row.department || '',
  leader: row.leader || '',
  budget: toNumber(row.budget),
  arrival: toNumber(row.arrival),
  expense: toNumber(row.expense),
  balance: toNumber(row.balance ?? toNumber(row.budget) - toNumber(row.expense)),
  usageRate: toNumber(row.usageRate),
  startDate: row.startDate || '',
  endDate: row.endDate || '',
  progress: toNumber(row.progress)
})

const normalizeCategoryItem = (item = {}) => ({
  category: item.category || '',
  categoryValue: item.categoryValue || item.category || '',
  categoryLabel: item.categoryLabel || item.category || '',
  amount: toNumber(item.amount),
  percentage: toNumber(item.percentage),
  description: item.description || ''
})

const normalizeDepartmentRow = (row = {}) => {
  const projects = Array.isArray(row.projects) ? row.projects.map(normalizeProjectRow) : []
  const expenseCategories = Array.isArray(row.expenseCategories)
    ? row.expenseCategories.map(normalizeCategoryItem)
    : []
  const budget = toNumber(row.totalBudget ?? row.budget)
  const arrival = toNumber(row.totalArrival ?? row.arrival)
  const expense = toNumber(row.totalExpense ?? row.expense)
  return {
    id: row.id,
    department: row.department || '',
    projectCount: toNumber(row.projectCount || projects.length),
    budget,
    totalBudget: budget,
    arrival,
    totalArrival: arrival,
    expense,
    totalExpense: expense,
    balance: toNumber(row.balance ?? budget - expense),
    usageRate: toNumber(row.usageRate),
    projects,
    expenseCategories,
    trendData: normalizeTrendData(row.trendData || {})
  }
}

const normalizeWarningRow = (row = {}) => {
  const budget = toNumber(row.budgetAmount ?? row.budget)
  const expense = toNumber(row.usedAmount ?? row.expense)
  const usageRate = toNumber(row.usageRate)
  return {
    ...row,
    id: row.id,
    level: row.level || 'low',
    title: row.title || row.message || '经费预警',
    description: row.description || row.message || '',
    createTime: row.createTime || row.createdAt || '',
    typeName: row.typeName || '经费预警',
    status: row.status || 'pending',
    metrics: {
      budget,
      expense,
      usageRate
    },
    suggestions: Array.isArray(row.suggestions) && row.suggestions.length > 0
      ? row.suggestions
      : buildWarningSuggestions({ ...row, budgetAmount: budget, usedAmount: expense, usageRate })
  }
}

const normalizeReimbursementRow = (row = {}) => ({
  ...row,
  id: row.id,
  code: row.code || '',
  projectName: row.projectName || '',
  applicant: row.applicant || '',
  amount: toNumber(row.amount),
  category: row.category || '',
  categoryLabel: row.categoryLabel || '',
  applyTime: row.applyTime || row.createdAt || '',
  status: row.status || 'pending'
})

const normalizeTodoRow = (row = {}) => ({
  ...row,
  id: row.id,
  title: row.title || '待办事项',
  description: row.description || row.source || '',
  time: row.time || '',
  type: row.type || '',
  bizType: row.bizType || '',
  bizId: row.bizId || null,
  priority: row.priority || 'medium',
  status: row.status || 'pending'
})

const buildCategoryChartData = (rows = []) => {
  const totals = new Map()
  rows.forEach((row) => {
    (row.expenseCategories || []).forEach((item) => {
      const amount = toNumber(item.amount)
      if (amount <= 0) return
      const categoryKey = item.categoryValue || item.category || 'other'
      const categoryName = getCategoryLabel(item.categoryLabel || item.categoryValue || item.category)
      const current = totals.get(categoryKey) || { name: categoryName, value: 0 }
      current.name = current.name || categoryName
      current.value += amount
      totals.set(categoryKey, current)
    })
  })
  const items = Array.from(totals.values()).sort((left, right) => right.value - left.value)
  if (items.length <= 6) return items
  const topItems = items.slice(0, 5)
  const otherValue = items.slice(5).reduce((sum, item) => sum + item.value, 0)
  if (otherValue > 0) {
    topItems.push({ name: '其他', value: otherValue })
  }
  return topItems
}

const renderTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.getInstanceByDom(trendChartRef.value) || echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => {
        const items = Array.isArray(params) ? params : [params]
        const header = items[0]?.axisValueLabel || items[0]?.name || ''
        const lines = items
          .map((item) => `${item.marker}${item.seriesName}: ${formatMoney(item.value)} 万元`)
          .join('<br/>')
        return header ? `${header}<br/>${lines}` : lines
      }
    },
    legend: {
      data: ['预算', '到账', '支出'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: trendData.value.months
    },
    yAxis: {
      type: 'value',
      name: '金额（万元）',
      axisLabel: {
        formatter: (value) => formatMoney(value)
      }
    },
    series: [
      {
        name: '预算',
        type: 'line',
        smooth: true,
        data: trendData.value.budget,
        itemStyle: { color: '#409EFF' },
        lineStyle: { color: '#409EFF' }
      },
      {
        name: '到账',
        type: 'line',
        smooth: true,
        data: trendData.value.arrival,
        itemStyle: { color: '#67C23A' },
        lineStyle: { color: '#67C23A' }
      },
      {
        name: '支出',
        type: 'line',
        smooth: true,
        data: trendData.value.expense,
        itemStyle: { color: '#E6A23C' },
        lineStyle: { color: '#E6A23C' }
      }
    ]
  }, true)
}

const initTrendChart = () => {
  renderTrendChart()
}

const renderCategoryChart = () => {
  if (!categoryChartRef.value) return
  categoryChart = echarts.getInstanceByDom(categoryChartRef.value) || echarts.init(categoryChartRef.value)
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#C0C4CC']
  categoryChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (params) => `${params.name}<br/>${formatMoney(params.value)} 万元 (${params.percent}%)`
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: categoryChartData.value.map((item, index) => ({
          name: item.name,
          value: item.value,
          itemStyle: {
            color: colors[index % colors.length]
          }
        }))
      }
    ]
  }, true)
}

const initCategoryChart = () => {
  renderCategoryChart()
}

const getRolePrefix = () => {
  const rolePrefixMap = {
    admin: 'admin',
    research_manager: 'research-manager',
    finance: 'finance',
    department: 'department',
    researcher: 'researcher'
  }
  if (rolePrefixMap[normalizedUserRole.value]) {
    return rolePrefixMap[normalizedUserRole.value]
  }
  const path = router.currentRoute.value.path
  if (path.startsWith('/admin')) return 'admin'
  if (path.startsWith('/research-manager')) return 'research-manager'
  if (path.startsWith('/finance')) return 'finance'
  if (path.startsWith('/department')) return 'department'
  return 'researcher'
}

const goToStatistics = () => {
  router.push(`/${getRolePrefix()}/fund/statistics`)
}

const goToWarning = () => {
  router.push(`/${getRolePrefix()}/fund/warning`)
}

const goToReimbursement = () => {
  router.push(`/${getRolePrefix()}/fund/reimbursement`)
}

const handleWarningClick = (item) => {
  currentWarning.value = normalizeWarningRow(item)
  warningDetailVisible.value = true
}

const handleDepartmentDetail = (row) => {
  currentDepartment.value = normalizeDepartmentRow(row)
  departmentDetailVisible.value = true
}

const goToDepartmentStatistics = () => {
  departmentDetailVisible.value = false
  goToStatistics()
}

const syncWarningAfterAction = (nextStatus) => {
  currentWarning.value.status = nextStatus
  warningList.value = warningList.value.filter((warning) => warning.id !== currentWarning.value.id)
  overview.value.warningCount = Math.max(0, toNumber(overview.value.warningCount) - 1)
  warningDetailVisible.value = false
}

const handleProcessWarning = () => {
  ElMessage.success('预警已标记为已处理')
  syncWarningAfterAction('handled')
}

const handleIgnoreWarning = () => {
  ElMessage.warning('预警已忽略')
  syncWarningAfterAction('ignored')
}

const handleTodoClick = (item) => {
  const rolePrefix = getRolePrefix()
  const bizType = item?.bizType || item?.type
  const budgetId = Number(item?.bizId || 0)

  if (bizType === 'budget_review' || bizType === 'budget_adjustment_review') {
    if (rolePrefix === 'finance') {
      const target = { path: `/${rolePrefix}/fund/budget-review` }
      if (budgetId) target.query = { id: String(budgetId) }
      router.push(target)
      return
    }
    router.push(`/${rolePrefix}/fund/budget`)
    return
  }

  if (bizType === 'reimbursement_review' || item?.type === 'reimbursement' || item?.type === 'fund') {
    router.push(`/${rolePrefix}/fund/reimbursement-approval`)
  } else if (bizType === 'budget') {
    router.push(`/${rolePrefix}/fund/budget`)
  } else if (bizType === 'arrival') {
    router.push(`/${rolePrefix}/fund/arrival`)
  }
}

const handleResize = () => {
  trendChart?.resize()
  categoryChart?.resize()
}

watch(trendType, () => {
  loadTrendData()
})

const loadOverviewData = async () => {
  try {
    const response = await getFundOverview()
    if (response.code === 200 && response.data) {
      const totalBudget = toNumber(response.data.totalBudget)
      const totalArrival = toNumber(response.data.totalArrival)
      const totalExpense = toNumber(response.data.totalExpense)
      overview.value = {
        ...overview.value,
        ...response.data,
        totalBudget,
        totalArrival,
        totalExpense,
        totalBalance: toNumber(response.data.totalBalance ?? totalBudget - totalExpense),
        budgetUsageRate: toNumber(response.data.budgetUsageRate ?? (totalBudget > 0 ? (totalExpense / totalBudget) * 100 : 0)),
        projectCount: toNumber(response.data.projectCount),
        warningCount: toNumber(response.data.warningCount)
      }
    }
  } catch (error) {
    console.error('获取经费概览失败:', error)
  }
}

const loadTrendData = async () => {
  try {
    const response = await getFundTrend({ type: trendType.value })
    if (response.code === 200 && response.data) {
      trendData.value = normalizeTrendData(response.data)
      renderTrendChart()
      return
    }
  } catch (error) {
    console.error('获取经费收支趋势失败:', error)
  }
  trendData.value = normalizeTrendData()
  renderTrendChart()
}

const loadExpenseCategoryOptions = async () => {
  try {
    const response = await getExpenseCategories()
    expenseCategoryOptions.value = normalizeExpenseCategoryOptions(response?.data)
  } catch (error) {
    expenseCategoryOptions.value = normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS)
    console.error('获取经费支出分类失败:', error)
  }
}

const loadDepartmentFunds = async () => {
  try {
    const response = await getFundByDepartment()
    if (response.code === 200 && response.data) {
      const rows = Array.isArray(response.data) ? response.data : (response.data?.list || [])
      departmentFunds.value = rows.map(normalizeDepartmentRow)
      categoryChartData.value = buildCategoryChartData(departmentFunds.value)
      renderCategoryChart()
      return
    }
  } catch (error) {
    console.error('获取科室经费数据失败:', error)
  }
  departmentFunds.value = []
  categoryChartData.value = []
  renderCategoryChart()
}

const loadWarningData = async () => {
  try {
    const response = await getWarningList({ pageSize: 5, status: 'pending' })
    if (response.code === 200 && response.data) {
      const rows = Array.isArray(response.data.list) ? response.data.list : []
      warningList.value = rows.map(normalizeWarningRow)
      overview.value.warningCount = toNumber(response.data.statistics?.pending ?? warningList.value.length)
    }
  } catch (error) {
    console.error('获取预警数据失败:', error)
  }
}

const loadRecentReimbursements = async () => {
  try {
    const response = await getReimbursementList({ pageSize: 5 })
    if (response.code === 200 && response.data) {
      const rows = Array.isArray(response.data.list) ? response.data.list : []
      recentReimbursements.value = rows.map(normalizeReimbursementRow)
    }
  } catch (error) {
    console.error('获取最近报销失败:', error)
  }
}

const loadTodoListData = async () => {
  try {
    const response = await getTodoList({ pageSize: 5, type: 'fund' })
    if (response.code === 200 && response.data) {
      const rows = Array.isArray(response.data.list) ? response.data.list : []
      todoList.value = rows.map(normalizeTodoRow)
    }
  } catch (error) {
    console.error('获取待办事项失败:', error)
  }
}

const loadPageData = async () => {
  await loadExpenseCategoryOptions()
  await Promise.all([
    loadOverviewData(),
    loadTrendData(),
    loadDepartmentFunds(),
    loadWarningData(),
    loadRecentReimbursements(),
    loadTodoListData()
  ])
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  initTrendChart()
  initCategoryChart()
  loadPageData()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  categoryChart?.dispose()
})
</script>

<style scoped>
.fund-overview {
  padding: 20px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.stat-icon .el-icon {
  font-size: 28px;
  color: #fff;
}

.stat-icon.budget {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
}

.stat-icon.arrival {
  background: linear-gradient(135deg, #67C23A, #85ce61);
}

.stat-icon.expense {
  background: linear-gradient(135deg, #E6A23C, #ebb563);
}

.stat-icon.balance {
  background: linear-gradient(135deg, #909399, #a6a9ad);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-footer {
  padding-top: 12px;
  border-top: 1px solid #EBEEF5;
  font-size: 13px;
  color: #909399;
}

.stat-footer.warning {
  color: #E6A23C;
  display: flex;
  align-items: center;
  gap: 4px;
}

.chart-section {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 320px;
}

.data-section {
  margin-bottom: 20px;
}

.data-card {
  margin-bottom: 20px;
}

.warning-list {
  max-height: 360px;
  overflow-y: auto;
}

.warning-item {
  display: flex;
  align-items: flex-start;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.warning-item:hover {
  background-color: #F5F7FA;
}

.warning-item + .warning-item {
  border-top: 1px solid #EBEEF5;
}

.warning-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
}

.warning-icon .el-icon {
  font-size: 20px;
  color: #fff;
}

.warning-icon.high {
  background-color: #F56C6C;
}

.warning-icon.medium {
  background-color: #E6A23C;
}

.warning-icon.low {
  background-color: #909399;
}

.warning-content {
  flex: 1;
  min-width: 0;
}

.warning-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.warning-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.warning-time {
  font-size: 12px;
  color: #909399;
}

.todo-section {
  margin-bottom: 20px;
}

.todo-card {
  margin-bottom: 20px;
}

.todo-list {
  max-height: 400px;
  overflow-y: auto;
}

.todo-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.todo-item:hover {
  background-color: #F5F7FA;
}

.todo-item + .todo-item {
  border-top: 1px solid #EBEEF5;
}

.todo-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;
  background-color: #F5F7FA;
}

.todo-icon .el-icon {
  font-size: 20px;
}

.todo-content {
  flex: 1;
  min-width: 0;
}

.todo-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.todo-desc {
  font-size: 13px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-time {
  font-size: 12px;
  color: #909399;
  margin-left: 12px;
  flex-shrink: 0;
}

.recent-card {
  margin-bottom: 20px;
}

.amount {
  font-weight: 500;
  color: #303133;
}

/* 科室经费详情弹窗样式 */
.department-detail-content {
  max-height: 500px;
  overflow-y: auto;
}

.detail-stat-cards {
  margin-bottom: 20px;
}

.detail-stat-card {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}

.detail-stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.detail-stat-value.highlight {
  color: #409EFF;
}

.detail-stat-label {
  font-size: 13px;
  color: #909399;
}

.detail-section {
  margin-top: 20px;
}

.detail-section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid #409EFF;
}

/* 预警详情弹窗样式 */
.warning-detail-content {
  max-height: 550px;
  overflow-y: auto;
}

.warning-level-banner {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.warning-level-banner.high {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
  color: #F56C6C;
}

.warning-level-banner.medium {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
  color: #E6A23C;
}

.warning-level-banner.low {
  background: linear-gradient(135deg, #f4f4f5 0%, #e9e9eb 100%);
  color: #909399;
}

.warning-level-icon {
  font-size: 32px;
  margin-right: 12px;
}

.warning-level-text {
  font-size: 18px;
  font-weight: 600;
}

.warning-descriptions {
  margin-bottom: 20px;
}

.warning-metrics {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.metrics-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.metric-item {
  text-align: center;
}

.metric-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.metric-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.metric-value.warning-rate.danger {
  color: #F56C6C;
}

.metric-value.warning-rate.warning {
  color: #E6A23C;
}

.metric-value.warning-rate.normal {
  color: #67C23A;
}

.metrics-progress {
  margin-top: 16px;
}

.warning-suggestion {
  background-color: #ecf5ff;
  border-radius: 8px;
  padding: 16px;
  border-left: 4px solid #409EFF;
}

.suggestion-title {
  font-size: 14px;
  font-weight: 600;
  color: #409EFF;
  margin-bottom: 12px;
}

.suggestion-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.8;
}

.suggestion-content p {
  margin: 0 0 8px 0;
}

.suggestion-content p:last-child {
  margin-bottom: 0;
}
</style>
