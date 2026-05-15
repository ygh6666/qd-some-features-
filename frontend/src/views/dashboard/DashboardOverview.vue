<template>
  <div class="dashboard-container">
    <el-card class="role-banner" shadow="never">
      <div class="role-banner-title">{{ roleView.title }}</div>
      <div class="role-banner-desc">{{ roleView.description }}</div>
      <div class="role-banner-actions">
        <el-button
          v-for="action in roleView.quickActions"
          :key="action.label"
          size="small"
          type="primary"
          plain
          @click="goTo(action.path)"
        >
          {{ action.label }}
        </el-button>
      </div>
    </el-card>

    <el-row :gutter="20" class="stat-row">
      <el-col
        v-for="card in roleView.cards"
        :key="card.label"
        :xs="24"
        :sm="12"
        :md="8"
      >
        <div class="clickable-card" @click="goTo(card.path)">
          <StatCard
            :icon="card.icon"
            :icon-color="card.iconColor"
            :icon-bg-color="card.iconBgColor"
            :value="getCardValue(card)"
            :label="card.label"
            :unit="card.unit || ''"
            :trend="getCardTrend(card)"
          />
        </div>
      </el-col>
    </el-row>

    <el-row v-if="roleView.showPrimaryCharts" :gutter="20" class="chart-row">
      <el-col
        v-if="roleView.showDeptChart"
        :xs="24"
        :lg="roleView.showFundChart ? 12 : 24"
      >
        <ChartCard
          :title="roleView.deptChartTitle"
          :option="deptProjectOption"
          :height="320"
          :loading="loading"
        >
          <template v-if="roleView.deptChartMorePath" #header-extra>
            <el-button type="primary" link @click="goTo(roleView.deptChartMorePath)">
              查看详情
            </el-button>
          </template>
        </ChartCard>
      </el-col>
      <el-col
        v-if="roleView.showFundChart"
        :xs="24"
        :lg="roleView.showDeptChart ? 12 : 24"
      >
        <ChartCard
          :title="roleView.fundChartTitle"
          :option="fundBarOption"
          :height="320"
          :loading="loading"
        >
          <template v-if="roleView.fundChartMorePath" #header-extra>
            <el-button type="primary" link @click="goTo(roleView.fundChartMorePath)">
              查看详情
            </el-button>
          </template>
        </ChartCard>
      </el-col>
    </el-row>

    <el-row v-if="roleView.showTrendChart" :gutter="20" class="chart-row">
      <el-col :span="24">
        <ChartCard
          :title="roleView.trendChartTitle"
          :option="projectTrendOption"
          :height="300"
          :loading="loading"
        >
          <template #header-extra>
            <el-radio-group v-model="trendType" size="small" @change="handleTrendTypeChange">
              <el-radio-button value="month">月度</el-radio-button>
              <el-radio-button value="quarter">季度</el-radio-button>
              <el-radio-button value="year">年度</el-radio-button>
            </el-radio-group>
          </template>
        </ChartCard>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :xs="24" :lg="12">
        <TodoList
          :title="roleView.todoTitle"
          :todo-list="todoList"
          @view-all="handleViewAllTodo"
          @click="handleTodoClick"
        />
      </el-col>
      <el-col :xs="24" :lg="12">
        <ProjectTimeline
          :title="roleView.timelineTitle"
          :timeline-data="timelineData"
          @view-all="handleViewAllTimeline"
          @action="handleTimelineAction"
        />
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, markRaw, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  Document,
  Folder,
  Money,
  SetUp,
  Trophy,
  UserFilled
} from '@element-plus/icons-vue'
import StatCard from '@/components/dashboard/StatCard.vue'
import ChartCard from '@/components/charts/ChartCard.vue'
import TodoList from '@/components/dashboard/TodoList.vue'
import ProjectTimeline from '@/components/dashboard/ProjectTimeline.vue'
import {
  getDeptProjectPieOption,
  getFundBarOption,
  getProjectTrendOption
} from '@/components/charts/chartOptions'
import { ROLES, useUserStore } from '@/store/user'
import { useDictStore } from '@/store/dict'
import {
  getDashboardOverview,
  getDeptProjectDistribution,
  getFundUsageStatistics,
  getProjectTimeline,
  getProjectTrend,
  getTodoList
} from '@/api/dashboard'

const router = useRouter()
const userStore = useUserStore()
const dictStore = useDictStore()

const loading = ref(false)
const trendType = ref('month')
let refreshTimer = null

const statsData = reactive({
  totalProjects: 0,
  totalFund: 0,
  totalAchievements: 0,
  totalResearchers: 0,
  projectsTrend: 0,
  fundTrend: 0,
  achievementsTrend: 0,
  researchersTrend: 0
})

const deptProjectData = ref([])
const fundUsageData = reactive({
  departments: [],
  budget: [],
  used: []
})
const projectTrendData = reactive({
  months: [],
  newProjects: [],
  finishedProjects: []
})

const todoList = ref([])
const timelineData = ref([])

const currentRole = computed(() => userStore.userRole)

const cardCounters = computed(() => {
  const fundTodo = todoList.value.filter((item) => item.type === 'fund').length
  const ethicsTodo = todoList.value.filter((item) => item.type === 'ethics' || item.type === 'review').length
  return {
    todoTotal: todoList.value.length,
    fundTodo,
    ethicsTodo,
    timelineTotal: timelineData.value.length
  }
})

const iconSet = {
  project: markRaw(Folder),
  fund: markRaw(Money),
  achievement: markRaw(Trophy),
  user: markRaw(UserFilled),
  document: markRaw(Document),
  analysis: markRaw(DataAnalysis),
  setting: markRaw(SetUp)
}

const roleView = computed(() => {
  const common = {
    showDeptChart: true,
    showFundChart: true,
    showTrendChart: true,
    showPrimaryCharts: true,
    deptChartTitle: '科室项目分布',
    fundChartTitle: '经费使用情况',
    trendChartTitle: '项目趋势分析',
    deptChartMorePath: 'project/statistics',
    fundChartMorePath: 'fund/statistics',
    todoTitle: '待办事项',
    timelineTitle: '项目动态',
    quickActions: [
      { label: '项目列表', path: 'project/list' },
      { label: '流程引擎', path: 'project/process-engine' },
      { label: '统计分析', path: 'project/statistics' }
    ]
  }

  if (currentRole.value === ROLES.RESEARCH_MANAGER) {
    return {
      ...common,
      title: '科研管理总览',
      description: '聚焦全院科研项目、经费执行和成果产出。',
      cards: [
        {
          label: '全院项目',
          valueKey: 'totalProjects',
          trendKey: 'projectsTrend',
          unit: '项',
          icon: iconSet.project,
          iconColor: '#2c80ff',
          iconBgColor: 'rgba(44, 128, 255, 0.1)',
          path: 'project/list'
        },
        {
          label: '科研经费',
          valueKey: 'totalFund',
          trendKey: 'fundTrend',
          unit: '万元',
          icon: iconSet.fund,
          iconColor: '#67c23a',
          iconBgColor: 'rgba(103, 194, 58, 0.1)',
          path: 'fund/overview'
        },
        {
          label: '科研成果',
          valueKey: 'totalAchievements',
          trendKey: 'achievementsTrend',
          unit: '项',
          icon: iconSet.achievement,
          iconColor: '#e6a23c',
          iconBgColor: 'rgba(230, 162, 60, 0.1)',
          path: 'achievement/list'
        }
      ]
    }
  }

  if (currentRole.value === ROLES.DEPARTMENT_HEAD) {
    return {
      ...common,
      title: '科室主任总览',
      description: '关注本科室项目进展、资源投入和结题质量。',
      deptChartTitle: '本科室项目分布',
      fundChartTitle: '本科室经费执行',
      trendChartTitle: '本科室项目趋势',
      todoTitle: '科室待办',
      timelineTitle: '科室项目动态',
      quickActions: [
        { label: '项目初审', path: 'project/review' },
        { label: '进度督导', path: 'project/progress-monitor' },
        { label: '统计分析', path: 'project/statistics' }
      ],
      cards: [
        {
          label: '本科室项目',
          valueKey: 'totalProjects',
          trendKey: 'projectsTrend',
          unit: '项',
          icon: iconSet.project,
          iconColor: '#2c80ff',
          iconBgColor: 'rgba(44, 128, 255, 0.1)',
          path: 'project/list'
        },
        {
          label: '本科室经费',
          valueKey: 'totalFund',
          trendKey: 'fundTrend',
          unit: '万元',
          icon: iconSet.fund,
          iconColor: '#67c23a',
          iconBgColor: 'rgba(103, 194, 58, 0.1)',
          path: 'fund/overview'
        },
        {
          label: '本科室成果',
          valueKey: 'totalAchievements',
          trendKey: 'achievementsTrend',
          unit: '项',
          icon: iconSet.achievement,
          iconColor: '#e6a23c',
          iconBgColor: 'rgba(230, 162, 60, 0.1)',
          path: 'achievement/list'
        }
      ]
    }
  }

  if (currentRole.value === ROLES.RESEARCHER) {
    return {
      ...common,
      title: '科研人员总览',
      description: '以本人项目执行、经费申请和成果登记为核心。',
      showDeptChart: false,
      showPrimaryCharts: true,
      fundChartTitle: '经费执行概览',
      fundChartMorePath: 'fund/reimbursement',
      trendChartTitle: '我的项目趋势',
      todoTitle: '我的待办',
      timelineTitle: '我的项目动态',
      quickActions: [
        { label: '项目申报', path: 'project/apply' },
        { label: '提交进展报告', path: 'project/report-review' },
        { label: '成果登记', path: 'achievement/register' }
      ],
      cards: [
        {
          label: '我的项目',
          valueKey: 'totalProjects',
          trendKey: 'projectsTrend',
          unit: '项',
          icon: iconSet.project,
          iconColor: '#2c80ff',
          iconBgColor: 'rgba(44, 128, 255, 0.1)',
          path: 'project/list'
        },
        {
          label: '我的项目经费',
          valueKey: 'totalFund',
          trendKey: 'fundTrend',
          unit: '万元',
          icon: iconSet.fund,
          iconColor: '#67c23a',
          iconBgColor: 'rgba(103, 194, 58, 0.1)',
          path: 'fund/overview'
        },
        {
          label: '我的成果',
          valueKey: 'totalAchievements',
          trendKey: 'achievementsTrend',
          unit: '项',
          icon: iconSet.achievement,
          iconColor: '#e6a23c',
          iconBgColor: 'rgba(230, 162, 60, 0.1)',
          path: 'achievement/list'
        }
      ]
    }
  }

  if (currentRole.value === ROLES.FINANCE_STAFF) {
    return {
      ...common,
      title: '财务总览',
      description: '聚焦预算审核、报销审批和执行预警。',
      showDeptChart: false,
      showTrendChart: false,
      showPrimaryCharts: true,
      fundChartTitle: '经费执行与消耗',
      fundChartMorePath: 'fund/statistics',
      todoTitle: '财务待办',
      timelineTitle: '经费处理动态',
      quickActions: [
        { label: '预算管理', path: 'fund/budget' },
        { label: '报销审批', path: 'fund/reimbursement-approval' },
        { label: '预警监控', path: 'fund/warning' }
      ],
      cards: [
        {
          label: '经费总额',
          valueKey: 'totalFund',
          trendKey: 'fundTrend',
          unit: '万元',
          icon: iconSet.fund,
          iconColor: '#67c23a',
          iconBgColor: 'rgba(103, 194, 58, 0.1)',
          path: 'fund/overview'
        },
        {
          label: '待审报销',
          valueKey: 'fundTodo',
          unit: '项',
          icon: iconSet.document,
          iconColor: '#e6a23c',
          iconBgColor: 'rgba(230, 162, 60, 0.1)',
          path: 'fund/reimbursement-approval'
        },
        {
          label: '关联系统项目',
          valueKey: 'totalProjects',
          trendKey: 'projectsTrend',
          unit: '项',
          icon: iconSet.analysis,
          iconColor: '#2c80ff',
          iconBgColor: 'rgba(44, 128, 255, 0.1)',
          path: 'fund/statistics'
        }
      ]
    }
  }

  if (currentRole.value === ROLES.ETHICS_COMMITTEE) {
    return {
      ...common,
      title: '伦理审查总览',
      description: '聚焦伦理受理、评审流转和决议执行。',
      showFundChart: false,
      showTrendChart: false,
      showPrimaryCharts: true,
      deptChartTitle: '伦理申请科室分布',
      deptChartMorePath: 'review/stats',
      todoTitle: '伦理待办',
      timelineTitle: '伦理审查动态',
      quickActions: [
        { label: '审查申请', path: 'review/list' },
        { label: '待审筛选', path: 'review/pending' },
        { label: '审查统计', path: 'review/stats' }
      ],
      cards: [
        {
          label: '伦理相关项目',
          valueKey: 'totalProjects',
          trendKey: 'projectsTrend',
          unit: '项',
          icon: iconSet.project,
          iconColor: '#2c80ff',
          iconBgColor: 'rgba(44, 128, 255, 0.1)',
          path: 'review/list'
        },
        {
          label: '待审任务',
          valueKey: 'ethicsTodo',
          unit: '项',
          icon: iconSet.document,
          iconColor: '#e6a23c',
          iconBgColor: 'rgba(230, 162, 60, 0.1)',
          path: 'review/pending'
        },
        {
          label: '近期动态',
          valueKey: 'timelineTotal',
          unit: '条',
          icon: iconSet.analysis,
          iconColor: '#67c23a',
          iconBgColor: 'rgba(103, 194, 58, 0.1)',
          path: 'review/stats'
        }
      ]
    }
  }

  return {
    ...common,
    title: '系统管理总览',
    description: '关注用户、权限与平台运行状态。',
    showDeptChart: false,
    showFundChart: false,
    showTrendChart: false,
    showPrimaryCharts: false,
    todoTitle: '系统待办',
    timelineTitle: '系统动态',
    quickActions: [
      { label: '用户管理', path: 'system/user' },
      { label: '角色权限', path: 'system/role' },
      { label: '日志审计', path: 'system/log' }
    ],
    cards: [
      {
        label: '系统用户',
        valueKey: 'totalResearchers',
        trendKey: 'researchersTrend',
        unit: '人',
        icon: iconSet.user,
        iconColor: '#2c80ff',
        iconBgColor: 'rgba(44, 128, 255, 0.1)',
        path: 'system/user'
      },
      {
        label: '系统待办',
        valueKey: 'todoTotal',
        unit: '项',
        icon: iconSet.document,
        iconColor: '#e6a23c',
        iconBgColor: 'rgba(230, 162, 60, 0.1)',
        path: 'dashboard/todo'
      },
      {
        label: '运行动态',
        valueKey: 'timelineTotal',
        unit: '条',
        icon: iconSet.setting,
        iconColor: '#67c23a',
        iconBgColor: 'rgba(103, 194, 58, 0.1)',
        path: 'system/monitor'
      }
    ]
  }
})

const defaultDeptDistribution = [
  { value: 26, name: '内科' },
  { value: 18, name: '外科' },
  { value: 15, name: '儿科' },
  { value: 13, name: '妇产科' },
  { value: 11, name: '检验科' },
  { value: 9, name: '影像科' }
]

const defaultFundUsage = {
  departments: ['内科', '外科', '儿科', '妇产科', '检验科', '影像科'],
  budget: [520, 460, 320, 300, 260, 210],
  used: [410, 360, 260, 230, 190, 165]
}

const defaultTrendByType = {
  month: {
    labels: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
    newProjects: [8, 10, 12, 9, 14, 11, 16, 13, 18, 15, 20, 17],
    finishedProjects: [4, 5, 7, 6, 8, 7, 10, 9, 11, 10, 13, 12]
  },
  quarter: {
    labels: ['Q1', 'Q2', 'Q3', 'Q4'],
    newProjects: [30, 34, 38, 42],
    finishedProjects: [16, 19, 23, 28]
  },
  year: {
    labels: ['2022', '2023', '2024', '2025', '2026'],
    newProjects: [82, 95, 104, 118, 126],
    finishedProjects: [54, 62, 73, 81, 89]
  }
}

const deptProjectOption = computed(() => {
  const data = deptProjectData.value.length > 0 ? deptProjectData.value : defaultDeptDistribution
  return getDeptProjectPieOption(data)
})

const fundBarOption = computed(() => {
  const departments = fundUsageData.departments.length > 0 ? fundUsageData.departments : defaultFundUsage.departments
  const budget = fundUsageData.budget.length > 0 ? fundUsageData.budget : defaultFundUsage.budget
  const used = fundUsageData.used.length > 0 ? fundUsageData.used : defaultFundUsage.used
  return getFundBarOption(departments, budget, used)
})

const projectTrendOption = computed(() => {
  const fallback = defaultTrendByType[trendType.value] || defaultTrendByType.month
  const labels = projectTrendData.months.length > 0 ? projectTrendData.months : fallback.labels
  const newProjects = projectTrendData.newProjects.length > 0 ? projectTrendData.newProjects : fallback.newProjects
  const finishedProjects = projectTrendData.finishedProjects.length > 0
    ? projectTrendData.finishedProjects
    : fallback.finishedProjects
  return getProjectTrendOption(labels, newProjects, finishedProjects)
})

const getCardValue = (card) => {
  if (!card || !card.valueKey) {
    return 0
  }
  if (Object.prototype.hasOwnProperty.call(statsData, card.valueKey)) {
    return statsData[card.valueKey]
  }
  return cardCounters.value[card.valueKey] || 0
}

const getCardTrend = (card) => {
  if (!card || !card.trendKey) {
    return undefined
  }
  if (Object.prototype.hasOwnProperty.call(statsData, card.trendKey)) {
    return statsData[card.trendKey]
  }
  return undefined
}

const goTo = (path) => {
  if (!path) return
  if (path.startsWith('/')) {
    router.push(path)
    return
  }
  const basePath = userStore.homeRoute
  router.push(`${basePath}/${path}`)
}

const fetchOverviewData = async () => {
  try {
    const res = await getDashboardOverview()
    if (res.data) {
      Object.assign(statsData, res.data)
    }
  } catch (error) {
    console.error('获取总览数据失败:', error)
  }
}

const fetchDeptProjectData = async () => {
  try {
    const res = await getDeptProjectDistribution()
    if (res.data) {
      deptProjectData.value = Array.isArray(res.data) ? res.data : []
    }
  } catch (error) {
    console.error('获取项目分布失败:', error)
    deptProjectData.value = []
  }
}

const fetchFundUsageData = async () => {
  try {
    const res = await getFundUsageStatistics()
    if (res.data) {
      Object.assign(fundUsageData, res.data)
    }
  } catch (error) {
    console.error('获取经费数据失败:', error)
    fundUsageData.departments = []
    fundUsageData.budget = []
    fundUsageData.used = []
  }
}

const fetchProjectTrendData = async () => {
  try {
    const res = await getProjectTrend({ type: trendType.value })
    if (res.data) {
      Object.assign(projectTrendData, res.data)
    }
  } catch (error) {
    console.error('获取趋势数据失败:', error)
    projectTrendData.months = []
    projectTrendData.newProjects = []
    projectTrendData.finishedProjects = []
  }
}

const fetchTodoData = async () => {
  try {
    const res = await getTodoList({ page: 1, pageSize: 5 })
    if (res.data && Array.isArray(res.data.list)) {
      todoList.value = res.data.list
      return
    }
    todoList.value = []
  } catch (error) {
    console.error('获取待办失败:', error)
    todoList.value = []
  }
}

const fetchTimelineData = async () => {
  try {
    const res = await getProjectTimeline({ page: 1, pageSize: 5 })
    if (res.data && Array.isArray(res.data)) {
      timelineData.value = res.data
      return
    }
    timelineData.value = []
  } catch (error) {
    console.error('获取动态失败:', error)
    timelineData.value = []
  }
}

const loadAllData = async () => {
  loading.value = true
  try {
    const tasks = [fetchOverviewData(), fetchTodoData(), fetchTimelineData()]
    if (roleView.value.showDeptChart) {
      tasks.push(fetchDeptProjectData())
    }
    if (roleView.value.showFundChart) {
      tasks.push(fetchFundUsageData())
    }
    if (roleView.value.showTrendChart) {
      tasks.push(fetchProjectTrendData())
    }
    await Promise.all(tasks)
  } catch (error) {
    console.error('加载工作台数据失败:', error)
  } finally {
    loading.value = false
  }
}

const startAutoRefresh = () => {
  if (refreshTimer) {
    window.clearInterval(refreshTimer)
  }
  refreshTimer = window.setInterval(() => {
    loadAllData().catch(() => {})
  }, 60000)
}

const stopAutoRefresh = () => {
  if (!refreshTimer) {
    return
  }
  window.clearInterval(refreshTimer)
  refreshTimer = null
}

const handleTrendTypeChange = () => {
  if (!roleView.value.showTrendChart) {
    return
  }
  fetchProjectTrendData()
}

const handleViewAllTodo = () => {
  goTo('dashboard/todo')
}

const getTodoBizType = (item) => item?.bizType || item?.type || ''

const openBudgetTodo = (item) => {
  const budgetId = Number(item?.bizId || 0)
  if (currentRole.value === ROLES.FINANCE_STAFF) {
    const target = { path: `${userStore.homeRoute}/fund/budget-review` }
    if (budgetId) target.query = { id: String(budgetId) }
    router.push(target)
    return
  }
  goTo('fund/budget')
}

const openFundTodo = (item, fallbackPath) => {
  const bizType = getTodoBizType(item)
  if (bizType === 'budget_review' || bizType === 'budget_adjustment_review') {
    openBudgetTodo(item)
    return
  }
  if (bizType === 'budget') {
    goTo('fund/budget')
    return
  }
  goTo(fallbackPath)
}

const handleTodoClick = (item) => {
  if (!item || !item.type) {
    ElMessage.info('该待办暂无跳转页面')
    return
  }

  if (currentRole.value === ROLES.FINANCE_STAFF) {
    if (item.type === 'fund') {
      openFundTodo(item, 'fund/reimbursement-approval')
      return
    }
    goTo('fund/overview')
    return
  }

  if (currentRole.value === ROLES.ETHICS_COMMITTEE) {
    if (item.type === 'ethics' || item.type === 'review') {
      goTo('review/pending')
      return
    }
    goTo('review/list')
    return
  }

  if (currentRole.value === ROLES.RESEARCHER) {
    switch (item.type) {
      case 'fund':
        openFundTodo(item, 'fund/reimbursement')
        return
      case 'achievement':
        goTo('achievement/list')
        return
      default:
        goTo('project/list')
        return
    }
  }

  if (currentRole.value === ROLES.DEPARTMENT_HEAD) {
    switch (item.type) {
      case 'review':
        goTo('project/review')
        return
      case 'fund':
        openFundTodo(item, 'fund/reimbursement-approval')
        return
      case 'achievement':
        goTo('achievement/list')
        return
      default:
        goTo('project/list')
        return
    }
  }

  switch (item.type) {
    case 'review':
      goTo('project/review')
      break
    case 'fund':
      openFundTodo(item, 'fund/reimbursement-approval')
      break
    case 'change':
    case 'project':
      goTo('project/list')
      break
    case 'achievement':
      goTo('achievement/list')
      break
    case 'ethics':
      goTo('ethics/pending')
      break
    default:
      ElMessage.info(`查看待办: ${item.title || '未命名事项'}`)
      break
  }
}

const handleViewAllTimeline = () => {
  if (currentRole.value === ROLES.FINANCE_STAFF) {
    goTo('fund/overview')
    return
  }
  if (currentRole.value === ROLES.ETHICS_COMMITTEE) {
    goTo('review/list')
    return
  }
  goTo('project/list')
}

const handleTimelineAction = (item) => {
  if (!item) {
    return
  }

  if (item.status === 'warning') {
    if (currentRole.value === ROLES.FINANCE_STAFF) {
      goTo('fund/warning')
      return
    }
    if (currentRole.value === ROLES.ETHICS_COMMITTEE) {
      goTo('review/list')
      return
    }
    if (currentRole.value === ROLES.RESEARCH_MANAGER || currentRole.value === ROLES.ADMIN) {
      goTo('fund/warning')
      return
    }
    goTo('fund/overview')
    return
  }

  if (currentRole.value === ROLES.FINANCE_STAFF) {
    goTo('fund/overview')
    return
  }

  if (currentRole.value === ROLES.ETHICS_COMMITTEE) {
    goTo('review/list')
    return
  }

  if (item.id !== undefined && item.id !== null) {
    goTo(`project/detail/${item.id}`)
    return
  }
  ElMessage.info(`查看项目: ${item.projectName || '未命名项目'}`)
}

onMounted(() => {
  dictStore.loadDeptList()
  loadAllData()
  startAutoRefresh()
})

onBeforeUnmount(() => {
  stopAutoRefresh()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
  max-width: 1600px;
  margin: 0 auto;
}

.role-banner {
  margin-bottom: 24px;
  border: 1px solid #e4efff;
  border-radius: 12px;
  background: linear-gradient(120deg, #f4f8ff 0%, #f9fcff 55%, #eef6ff 100%);
}

.role-banner-title {
  color: #1a3a5f;
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
}

.role-banner-desc {
  color: #54657d;
  font-size: 14px;
}

.role-banner-actions {
  margin-top: 14px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.stat-row {
  margin-bottom: 24px;
}

.stat-row .el-col {
  margin-bottom: 0;
}

.clickable-card {
  cursor: pointer;
  transition: transform 0.3s ease;
  height: 100%;
}

.clickable-card:hover {
  transform: translateY(-2px);
}

.chart-row {
  margin-bottom: 24px;
}

.chart-row .el-col {
  margin-bottom: 0;
  display: flex;
}

.chart-row .el-col > * {
  flex: 1;
}

.content-row {
  margin-bottom: 0;
}

.content-row .el-col {
  margin-bottom: 0;
  display: flex;
}

.content-row .el-col > * {
  flex: 1;
  height: 100%;
}

@media (max-width: 1200px) {
  .dashboard-container {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .role-banner {
    margin-bottom: 16px;
  }

  .role-banner-title {
    font-size: 18px;
  }

  .stat-row {
    margin-bottom: 16px;
  }

  .chart-row {
    margin-bottom: 16px;
  }

  .stat-row .el-col,
  .chart-row .el-col,
  .content-row .el-col {
    margin-bottom: 16px;
  }

  .content-row .el-col:last-child {
    margin-bottom: 0;
  }
}
</style>
