<template>
  <div class="statistics-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>经费统计分析</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="margin-right: 10px"
          @change="handleDateChange"
        />
        <el-button type="primary" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出报表
        </el-button>
      </div>
    </div>

    <!-- 概览统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #ecf5ff; color: #409eff">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalBudget) }} 万元</div>
              <div class="stat-label">预算总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f0f9ff; color: #67c23a">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalArrival) }} 万元</div>
              <div class="stat-label">到账总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fdf6ec; color: #e6a23c">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatMoney(overview.totalExpense) }} 万元</div>
              <div class="stat-label">支出总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fef0f0; color: #f56c6c">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ overview.usageRate }}%</div>
              <div class="stat-label">预算使用率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="charts-row">
      <!-- 经费趋势图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>经费趋势分析</span>
              <el-radio-group v-model="trendType" size="small" @change="handleTrendTypeChange">
                <el-radio-button value="month">月度</el-radio-button>
                <el-radio-button value="quarter">季度</el-radio-button>
                <el-radio-button value="year">年度</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <v-chart :option="trendChartOption" style="height: 350px" />
        </el-card>
      </el-col>

      <!-- 经费分布饼图 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>经费分布情况</span>
              <el-radio-group v-model="distributionType" size="small" @change="handleDistributionTypeChange">
                <el-radio-button value="department">按科室</el-radio-button>
                <el-radio-button value="projectLevel">按项目级别</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <v-chart :option="distributionChartOption" style="height: 350px" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="charts-row">
      <!-- 支出类别统计 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>支出类别统计</span>
          </template>
          <v-chart :option="expenseChartOption" style="height: 350px" />
        </el-card>
      </el-col>

      <!-- 预算执行率排名 -->
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>预算执行率 TOP10</span>
          </template>
          <v-chart :option="executionChartOption" style="height: 350px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 科室经费统计表 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span>科室经费统计</span>
          <el-input
            v-model="deptSearchKeyword"
            placeholder="搜索科室"
            clearable
            style="width: 200px"
            @input="handleDeptSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </template>

      <el-table
        v-loading="tableLoading"
        :data="departmentStats"
        stripe
        style="width: 100%"
        :default-sort="{ prop: 'totalBudget', order: 'descending' }"
      >
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="department" label="科室名称" min-width="150" />
        <el-table-column prop="projectCount" label="项目数" width="100" align="center" sortable />
        <el-table-column prop="totalBudget" label="预算总额（万元）" width="140" align="right" sortable>
          <template #default="{ row }">
            {{ formatMoney(row.totalBudget) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalArrival" label="到账金额（万元）" width="140" align="right" sortable>
          <template #default="{ row }">
            {{ formatMoney(row.totalArrival) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalExpense" label="支出金额（万元）" width="140" align="right" sortable>
          <template #default="{ row }">
            <span class="amount-text">{{ formatMoney(row.totalExpense) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="balance" label="余额（万元）" width="140" align="right" sortable>
          <template #default="{ row }">
            {{ formatMoney(row.balance) }}
          </template>
        </el-table-column>
        <el-table-column prop="usageRate" label="使用率" width="140" align="center" sortable>
          <template #default="{ row }">
            <el-progress
              :percentage="row.usageRate"
              :color="getProgressColor(row.usageRate)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 人员经费统计表 -->
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span>人员经费统计 TOP20</span>
          <el-select
            v-model="personDepartment"
            placeholder="选择科室"
            clearable
            style="width: 200px"
            @change="handlePersonDeptChange"
          >
            <el-option
              v-for="dept in departmentList"
              :key="dept.value"
              :label="dept.label"
              :value="dept.value"
            />
          </el-select>
        </div>
      </template>

      <el-table
        v-loading="tableLoading"
        :data="personStats"
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="department" label="科室" width="150" />
        <el-table-column prop="projectCount" label="项目数" width="100" align="center" />
        <el-table-column prop="totalBudget" label="预算总额（万元）" width="140" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.totalBudget) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalExpense" label="支出金额（万元）" width="140" align="right">
          <template #default="{ row }">
            <span class="amount-text">{{ formatMoney(row.totalExpense) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="usageRate" label="使用率" width="140" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.usageRate"
              :color="getProgressColor(row.usageRate)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="paperCount" label="论文数" width="100" align="center" />
        <el-table-column prop="patentCount" label="专利数" width="100" align="center" />
      </el-table>
    </el-card>

    <!-- 科室经费详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="'科室经费详情 - ' + currentDepartment.department"
      width="900px"
      destroy-on-close
    >
      <div class="department-detail-content">
        <el-row :gutter="16" class="detail-stat-row">
          <el-col :span="6">
            <div class="detail-stat-card blue">
              <div class="detail-stat-value">{{ formatMoney(currentDepartment.totalBudget) }}</div>
              <div class="detail-stat-label">预算总额（万元）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="detail-stat-card green">
              <div class="detail-stat-value">{{ formatMoney(currentDepartment.totalArrival) }}</div>
              <div class="detail-stat-label">到账金额（万元）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="detail-stat-card orange">
              <div class="detail-stat-value">{{ formatMoney(currentDepartment.totalExpense) }}</div>
              <div class="detail-stat-label">支出金额（万元）</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="detail-stat-card" :class="getUsageRateClass(currentDepartment.usageRate)">
              <div class="detail-stat-value">{{ currentDepartment.usageRate }}%</div>
              <div class="detail-stat-label">使用率</div>
            </div>
          </el-col>
        </el-row>

        <div class="detail-section">
          <div class="detail-section-title">项目经费明细</div>
          <el-table :data="currentDepartment.projects" stripe border size="small">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
            <el-table-column prop="projectType" label="项目类型" width="120">
              <template #default="{ row }">
                <el-tag size="small" :type="getProjectTypeTag(row.projectType)">
                  {{ row.projectTypeName || row.projectType || '-' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="budget" label="预算（万元）" width="120" align="right">
              <template #default="{ row }">{{ formatMoney(row.budget) }}</template>
            </el-table-column>
            <el-table-column prop="expense" label="支出（万元）" width="120" align="right">
              <template #default="{ row }">{{ formatMoney(row.expense) }}</template>
            </el-table-column>
            <el-table-column prop="balance" label="结余（万元）" width="120" align="right">
              <template #default="{ row }">{{ formatMoney(row.balance) }}</template>
            </el-table-column>
            <el-table-column prop="usageRate" label="使用率" width="120">
              <template #default="{ row }">
                <el-progress
                  :percentage="row.usageRate"
                  :color="getProgressColor(row.usageRate)"
                  :stroke-width="8"
                />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="detail-section">
          <div class="detail-section-title">支出类别分布</div>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-table :data="currentDepartment.expenseCategories" stripe border size="small">
                <el-table-column prop="category" label="支出类别" width="140">
                  <template #default="{ row }">
                    {{ getCategoryLabel(row.categoryLabel || row.categoryValue || row.category) }}
                  </template>
                </el-table-column>
                <el-table-column prop="amount" label="金额（万元）" width="140" align="right">
                  <template #default="{ row }">{{ formatMoney(row.amount) }}</template>
                </el-table-column>
                <el-table-column prop="percentage" label="占比" width="120">
                  <template #default="{ row }">
                    <el-progress :percentage="row.percentage" :stroke-width="8" />
                  </template>
                </el-table-column>
              </el-table>
            </el-col>
            <el-col :span="12">
              <div class="expense-chart-container">
                <v-chart :option="expensePieOption" style="height: 250px" />
              </div>
            </el-col>
          </el-row>
        </div>

        <div class="detail-section">
          <div class="detail-section-title">经费使用趋势（近6个月）</div>
          <v-chart :option="deptTrendOption" style="height: 280px" />
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleExportDeptDetail">导出报表</el-button>
      </template>
    </el-dialog>  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import {
  getFundStatistics,
  getFundTrend,
  getFundByProjectLevel,
  getDepartmentFundStatistics,
  getPersonFundStatistics,
  getProjectFundStatistics,
  getExpenseCategories,
  exportFundReport
} from '@/api/fund'
import {
  DEFAULT_EXPENSE_CATEGORY_OPTIONS,
  DEFAULT_PROJECT_LEVEL_OPTIONS,
  getExpenseCategoryLabel,
  normalizeExpenseCategoryOptions
} from '@/utils/businessDict'
import {
  Wallet,
  Money,
  Coin,
  TrendCharts,
  Download,
  Search
} from '@element-plus/icons-vue'

use([
  CanvasRenderer,
  LineChart,
  BarChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

const detailDialogVisible = ref(false)
const currentDepartment = ref({
  department: '',
  projectCount: 0,
  totalBudget: 0,
  totalArrival: 0,
  totalExpense: 0,
  balance: 0,
  usageRate: 0,
  projects: [],
  expenseCategories: [],
  trendData: {
    months: [],
    expense: []
  }
})

const tableLoading = ref(false)
const dateRange = ref([])
const trendType = ref('month')
const distributionType = ref('department')
const deptSearchKeyword = ref('')
const personDepartment = ref('')

const overview = reactive({
  totalBudget: 0,
  totalArrival: 0,
  totalExpense: 0,
  usageRate: 0
})

const departmentStats = ref([])
const departmentStatsAll = ref([])
const expenseCategoryOptions = ref(normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS))
const personStats = ref([])
const departmentList = ref([{ label: '全部科室', value: '' }])

const trendData = ref({
  months: [],
  budget: [],
  arrival: [],
  expense: []
})

const distributionData = ref([])
const expenseData = ref([])
const executionData = ref([])

const projectLevelLabelMap = Object.fromEntries(
  DEFAULT_PROJECT_LEVEL_OPTIONS.map(item => [item.value, item.label])
)

const toNumber = (value) => Number(value ?? 0) || 0

const normalizeSeries = (values, length) => {
  const result = Array.isArray(values) ? values.map(toNumber) : []
  if (typeof length === 'number' && length > result.length) {
    result.push(...Array(length - result.length).fill(0))
  }
  return result.slice(0, typeof length === 'number' ? length : result.length)
}

const formatMoney = (value) => {
  const numericValue = toNumber(value)
  return numericValue.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const getCategoryLabel = (value) => getExpenseCategoryLabel(value, expenseCategoryOptions.value)
const getProjectLevelLabel = (value) => projectLevelLabelMap[value] || value || '-'

const buildQueryParams = () => {
  if (!Array.isArray(dateRange.value) || dateRange.value.length !== 2) {
    return {}
  }
  const [startDate, endDate] = dateRange.value
  return { startDate, endDate }
}

const normalizeTrendData = (data = {}) => {
  const months = Array.isArray(data.months) ? data.months : []
  const length = months.length
  return {
    months,
    budget: normalizeSeries(data.budget, length),
    arrival: normalizeSeries(data.arrival, length),
    expense: normalizeSeries(data.expense, length)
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

const normalizeDepartmentRow = (row = {}) => ({
  id: row.id,
  department: row.department || '',
  projectCount: toNumber(row.projectCount),
  totalBudget: toNumber(row.totalBudget ?? row.budget),
  totalArrival: toNumber(row.totalArrival ?? row.arrival),
  totalExpense: toNumber(row.totalExpense ?? row.expense),
  balance: toNumber(row.balance ?? toNumber(row.totalBudget ?? row.budget) - toNumber(row.totalExpense ?? row.expense)),
  usageRate: toNumber(row.usageRate),
  projects: Array.isArray(row.projects) ? row.projects.map(normalizeProjectRow) : [],
  expenseCategories: Array.isArray(row.expenseCategories)
    ? row.expenseCategories.map(item => ({
        category: item.category || '',
        categoryValue: item.categoryValue || item.category || '',
        categoryLabel: item.categoryLabel || item.category || '',
        amount: toNumber(item.amount),
        percentage: toNumber(item.percentage),
        description: item.description || ''
      }))
    : [],
  trendData: normalizeTrendData(row.trendData || {})
})
const applyOverview = (data = {}) => {
  overview.totalBudget = toNumber(data.totalBudget)
  overview.totalArrival = toNumber(data.totalArrival)
  overview.totalExpense = toNumber(data.totalExpense)
  overview.usageRate = toNumber(data.budgetUsageRate ?? data.usageRate)
}

const buildDepartmentOptions = (rows = []) => {
  const options = [{ label: '全部科室', value: '' }]
  const seen = new Set()
  rows.forEach((row) => {
    const department = row.department || ''
    if (!department || seen.has(department)) {
      return
    }
    seen.add(department)
    options.push({ label: department, value: department })
  })
  departmentList.value = options
}

const buildDepartmentDistributionData = (rows = []) => (
  rows
    .map(row => ({
      name: row.department || '-',
      value: toNumber(row.totalBudget)
    }))
    .filter(item => item.name !== '-' && item.value > 0)
    .sort((left, right) => right.value - left.value)
)

const buildExpenseCategoryData = (rows = []) => {
  const categoryTotals = new Map()
  rows.forEach(row => {
    (row.expenseCategories || []).forEach(item => {
      const amount = toNumber(item.amount)
      if (amount <= 0) {
        return
      }
      const categoryKey = item.categoryValue || item.category || 'other'
      const categoryName = getCategoryLabel(item.categoryLabel || item.categoryValue || item.category)
      const current = categoryTotals.get(categoryKey) || { name: categoryName, value: 0 }
      current.value += amount
      categoryTotals.set(categoryKey, current)
    })
  })
  return Array.from(categoryTotals.values()).sort((left, right) => right.value - left.value)
}

const buildProjectLevelDistributionData = async () => {
  const response = await getFundByProjectLevel(buildQueryParams())
  if (response.code !== 200 || !response.data) {
    distributionData.value = []
    return
  }
  const rows = Array.isArray(response.data) ? response.data : []
  distributionData.value = rows
    .map(row => ({
      name: getProjectLevelLabel(row.level || row.levelName || row.label || row.type),
      value: toNumber(row.budget)
    }))
    .filter(item => item.name && item.value > 0)
    .sort((left, right) => right.value - left.value)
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

const loadOverviewData = async () => {
  try {
    const response = await getFundStatistics(buildQueryParams())
    if (response.code === 200 && response.data) {
      applyOverview(response.data)
      return
    }
  } catch (error) {
    console.error('获取经费统计概览失败:', error)
  }
  applyOverview()
}

const loadTrendData = async () => {
  try {
    const response = await getFundTrend({ type: trendType.value, ...buildQueryParams() })
    if (response.code === 200 && response.data) {
      trendData.value = normalizeTrendData(response.data)
      return
    }
  } catch (error) {
    console.error('鑾峰彇经费收支趋势澶辫触:', error)
  }
  trendData.value = normalizeTrendData()
}

const loadDepartmentStats = async () => {
  tableLoading.value = true
  try {
    const response = await getDepartmentFundStatistics(buildQueryParams())
    if (response.code === 200 && response.data) {
      const rows = (Array.isArray(response.data) ? response.data : []).map(normalizeDepartmentRow)
      departmentStatsAll.value = rows
      departmentStats.value = rows
      buildDepartmentOptions(rows)
      expenseData.value = buildExpenseCategoryData(rows)
      if (distributionType.value === 'department') {
        distributionData.value = buildDepartmentDistributionData(rows)
      }
      return
    }
    departmentStatsAll.value = []
    departmentStats.value = []
    departmentList.value = [{ label: '全部科室', value: '' }]
    expenseData.value = []
    if (distributionType.value === 'department') {
      distributionData.value = []
    }
  } catch (error) {
    console.error('获取科室经费统计失败:', error)
    departmentStatsAll.value = []
    departmentStats.value = []
    departmentList.value = [{ label: '全部科室', value: '' }]
    expenseData.value = []
    if (distributionType.value === 'department') {
      distributionData.value = []
    }
    ElMessage.error('获取科室经费统计失败')
  } finally {
    tableLoading.value = false
  }
}

const loadDistributionData = async () => {
  if (distributionType.value === 'department') {
    distributionData.value = buildDepartmentDistributionData(departmentStatsAll.value)
    return
  }
  try {
    await buildProjectLevelDistributionData()
  } catch (error) {
    console.error('获取经费分布数据失败:', error)
    distributionData.value = []
  }
}

const loadPersonStats = async () => {
  tableLoading.value = true
  try {
    const response = await getPersonFundStatistics({
      ...buildQueryParams(),
      department: personDepartment.value,
      top: 20
    })
    if (response.code === 200 && response.data) {
      personStats.value = (Array.isArray(response.data) ? response.data : []).map(row => ({
        ...row,
        projectCount: toNumber(row.projectCount),
        totalBudget: toNumber(row.totalBudget),
        totalExpense: toNumber(row.totalExpense),
        usageRate: toNumber(row.usageRate),
        paperCount: toNumber(row.paperCount),
        patentCount: toNumber(row.patentCount)
      }))
      return
    }
    personStats.value = []
  } catch (error) {
    console.error('获取人员经费统计失败:', error)
    personStats.value = []
    ElMessage.error('获取人员经费统计失败')
  } finally {
    tableLoading.value = false
  }
}

const loadExecutionData = async () => {
  try {
    const response = await getProjectFundStatistics(buildQueryParams())
    if (response.code === 200 && response.data) {
      const projects = Array.isArray(response.data) ? response.data : (response.data?.list || [])
      executionData.value = projects
        .map(project => ({
          name: project.name || project.projectName || '未命名项目',
          value: toNumber(project.usageRate)
        }))
        .filter(item => item.name)
        .sort((left, right) => right.value - left.value)
        .slice(0, 10)
      return
    }
  } catch (error) {
    console.error('获取预算执行率排名失败:', error)
  }
  executionData.value = []
}


const handleDateChange = () => {
  loadPageData()
}

const handleTrendTypeChange = () => {
  loadTrendData()
}

const handleDistributionTypeChange = () => {
  loadDistributionData()
}

const handleDeptSearch = () => {
  const keyword = deptSearchKeyword.value.trim()
  if (!keyword) {
    departmentStats.value = [...departmentStatsAll.value]
    return
  }
  departmentStats.value = departmentStatsAll.value.filter(item => item.department.includes(keyword))
}

const handlePersonDeptChange = () => {
  loadPersonStats()
}

const handleViewDetail = (row) => {
  currentDepartment.value = {
    ...row,
    balance: toNumber(row.balance ?? toNumber(row.totalBudget) - toNumber(row.totalExpense)),
    trendData: normalizeTrendData(row.trendData || {})
  }
  detailDialogVisible.value = true
}

const trendChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'cross'
    },
    formatter: (params) => {
      const items = Array.isArray(params) ? params : [params]
      const header = items[0]?.axisValueLabel || items[0]?.name || ''
      const lines = items
        .map(item => `${item.marker}${item.seriesName}: ${formatMoney(item.value)} 万元`)
        .join('<br/>')
      return `${header}<br/>${lines}`
    }
  },
  legend: {
    data: ['预算', '到账', '支出']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: trendData.value.months
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      formatter: (value) => formatMoney(value)
    }
  },
  series: [
    {
      name: '预算',
      type: 'line',
      data: trendData.value.budget,
      smooth: true,
      itemStyle: { color: '#409eff' }
    },
    {
      name: '到账',
      type: 'line',
      data: trendData.value.arrival,
      smooth: true,
      itemStyle: { color: '#67c23a' }
    },
    {
      name: '支出',
      type: 'line',
      data: trendData.value.expense,
      smooth: true,
      itemStyle: { color: '#e6a23c' }
    }
  ]
}))

const distributionChartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: (params) => `${params.name}<br/>${formatMoney(params.value)} 万元 (${params.percent}%)`
  },
  legend: {
    orient: 'vertical',
    right: 10,
    top: 'center'
  },
  series: [
    {
      name: '经费分布',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 20,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: distributionData.value
    }
  ]
}))

const expenseChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'shadow'
    },
    formatter: (params) => {
      const item = Array.isArray(params) ? params[0] : params
      return `${item.name}<br/>${formatMoney(item.value)} 万元`
    }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'value',
    axisLabel: {
      formatter: (value) => formatMoney(value)
    }
  },
  yAxis: {
    type: 'category',
    data: expenseData.value.map(item => item.name)
  },
  series: [
    {
      type: 'bar',
      data: expenseData.value.map(item => item.value),
      itemStyle: {
        color: '#409eff',
        borderRadius: [0, 4, 4, 0]
      },
      label: {
        show: true,
        position: 'right',
        formatter: (params) => `${formatMoney(params.value)} 万元`
      }
    }
  ]
}))

const executionChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'shadow'
    },
    formatter: (params) => {
      const item = Array.isArray(params) ? params[0] : params
      return `${item.name}<br/>执行率 ${item.value}%`
    }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: executionData.value.map(item => item.name),
    axisLabel: {
      interval: 0,
      rotate: 30
    }
  },
  yAxis: {
    type: 'value',
    max: 100,
    axisLabel: {
      formatter: '{value}%'
    }
  },
  series: [
    {
      type: 'bar',
      data: executionData.value.map(item => ({
        value: item.value,
        itemStyle: {
          color: item.value >= 80 ? '#67c23a' : item.value >= 60 ? '#e6a23c' : '#f56c6c'
        }
      })),
      itemStyle: {
        borderRadius: [4, 4, 0, 0]
      },
      label: {
        show: true,
        position: 'top',
        formatter: '{c}%'
      }
    }
  ]
}))

const expensePieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: (params) => `${params.name}<br/>${formatMoney(params.value)} 万元 (${params.percent}%)`
  },
  series: [
    {
      type: 'pie',
      radius: ['35%', '65%'],
      center: ['50%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 6,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}\n{d}%',
        fontSize: 11
      },
      data: (currentDepartment.value.expenseCategories || []).map((item, index) => ({
        name: getCategoryLabel(item.categoryLabel || item.categoryValue || item.category),
        value: item.amount,
        itemStyle: {
          color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399'][index % 5]
        }
      }))
    }
  ]
}))
const deptTrendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' },
    formatter: (params) => {
      const item = Array.isArray(params) ? params[0] : params
      return `${item.name}<br/>支出: ${formatMoney(item.value)} 万元`
    }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '10%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: currentDepartment.value.trendData?.months || []
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      formatter: (value) => formatMoney(value)
    }
  },
  series: [
    {
      type: 'bar',
      data: currentDepartment.value.trendData?.expense || [],
      itemStyle: {
        color: '#409eff',
        borderRadius: [4, 4, 0, 0]
      },
      label: {
        show: true,
        position: 'top',
        formatter: (params) => `${formatMoney(params.value)} 万元`,
        fontSize: 11
      }
    }
  ]
}))
const getProgressColor = (percentage) => {
  if (percentage < 60) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

const getUsageRateClass = (rate) => {
  if (rate >= 90) return 'red'
  if (rate >= 70) return 'orange'
  return 'green'
}

const getProjectTypeTag = (type) => {
  const typeMap = {
    national: 'danger',
    provincial: 'warning',
    municipal: 'success',
    hospital: 'info'
  }
  return typeMap[type] || 'info'
}

const handleExportDeptDetail = () => {
  ElMessage.success(`${currentDepartment.value.department || '该科室'}经费详情已导出`)
  detailDialogVisible.value = false
}
const handleExport = async () => {
  try {
    const res = await exportFundReport(buildQueryParams())
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `\u7ecf\u8d39\u7edf\u8ba1\u62a5\u8868_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('\u5bfc\u51fa\u6210\u529f')
  } catch (e) {
    console.error('\u5bfc\u51fa\u5931\u8d25:', e)
    ElMessage.error('\u5bfc\u51faExcel\u5931\u8d25')
  }
}

const handleSearch = () => {
  handleDeptSearch()
}

const getCategoryBudget = (item = {}) => toNumber(item.budgetAmount ?? item.amount ?? 0)

const loadWarningData = async () => {
  try {
    const response = await getFundStatistics(buildQueryParams())
    if (response.code === 200 && response.data) {
      applyOverview(response.data)
    }
  } catch (error) {
    console.error('获取经费统计概览失败:', error)
  }
}

const loadPageData = async () => {
  await loadExpenseCategoryOptions()
  await loadOverviewData()
  await loadTrendData()
  await loadDepartmentStats()
  await loadDistributionData()
  await loadPersonStats()
  await loadExecutionData()
}

watch(trendType, () => {
  loadTrendData()
})

watch(distributionType, () => {
  loadDistributionData()
})

onMounted(() => {
  loadPageData()
})
</script>

<style scoped>
.statistics-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.header-actions {
  display: flex;
  align-items: center;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.charts-row {
  margin-bottom: 16px;
}

.chart-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.amount-text {
  color: #e6a23c;
  font-weight: 500;
}

/* 科室详情弹窗样式 */
.department-detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.detail-stat-row {
  margin-bottom: 20px;
}

.detail-stat-card {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
  transition: all 0.3s;
}

.detail-stat-card.blue {
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
}

.detail-stat-card.green {
  background: linear-gradient(135deg, #f0f9eb 0%, #e1f3d8 100%);
}

.detail-stat-card.orange {
  background: linear-gradient(135deg, #fdf6ec 0%, #faecd8 100%);
}

.detail-stat-card.red {
  background: linear-gradient(135deg, #fef0f0 0%, #fde2e2 100%);
}

.detail-stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.detail-stat-card.blue .detail-stat-value {
  color: #409eff;
}

.detail-stat-card.green .detail-stat-value {
  color: #67c23a;
}

.detail-stat-card.orange .detail-stat-value {
  color: #e6a23c;
}

.detail-stat-card.red .detail-stat-value {
  color: #f56c6c;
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
  border-left: 3px solid #409eff;
}

.expense-chart-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}
</style>







