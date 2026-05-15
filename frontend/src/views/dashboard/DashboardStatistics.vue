<template>
  <div class="dashboard-statistics">
    <el-card class="header-card" shadow="never">
      <div class="header-content">
        <div class="title-section">
          <h2 class="page-title">统计分析</h2>
          <el-tag type="primary" size="large">
            数据更新时间：{{ updateTime }}
          </el-tag>
        </div>
        <div class="action-section">
          <el-button :icon="Refresh" :loading="loading" @click="handleRefresh">刷新数据</el-button>
          <el-button type="primary" :icon="Download" :loading="exportLoading" @click="handleExport">
            导出报表
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="统计维度">
          <el-radio-group v-model="dimension" @change="handleDimensionChange">
            <el-radio-button value="month">月度</el-radio-button>
            <el-radio-button value="quarter">季度</el-radio-button>
            <el-radio-button value="year">年度</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 300px"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="科室">
          <el-select
            v-model="selectedDept"
            placeholder="全部科室"
            clearable
            style="width: 150px"
            @change="handleDeptChange"
          >
            <el-option label="全部科室" value="" />
            <el-option
              v-for="dept in deptOptions"
              :key="dept.id"
              :label="dept.name"
              :value="dept.name"
            />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="8">
        <div class="stat-card projects clickable" @click="handleStatCardClick('projects')">
          <div class="stat-icon">
            <el-icon><Folder /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ coreMetrics.projects }}</div>
            <div class="stat-label">在研项目</div>
            <div class="stat-trend">
              <el-icon :class="['trend-icon', coreMetrics.projectsTrend >= 0 ? 'up' : 'down']">
                <component :is="coreMetrics.projectsTrend >= 0 ? Top : Bottom" />
              </el-icon>
              <span :class="['trend-value', coreMetrics.projectsTrend >= 0 ? 'up' : 'down']">
                {{ Math.abs(coreMetrics.projectsTrend) }}%
              </span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <div class="stat-card funds clickable" @click="handleStatCardClick('funds')">
          <div class="stat-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ coreMetrics.funds }}</div>
            <div class="stat-label">经费总额（万元）</div>
            <div class="stat-trend">
              <el-icon :class="['trend-icon', coreMetrics.fundsTrend >= 0 ? 'up' : 'down']">
                <component :is="coreMetrics.fundsTrend >= 0 ? Top : Bottom" />
              </el-icon>
              <span :class="['trend-value', coreMetrics.fundsTrend >= 0 ? 'up' : 'down']">
                {{ Math.abs(coreMetrics.fundsTrend) }}%
              </span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="8">
        <div class="stat-card achievements clickable" @click="handleStatCardClick('achievements')">
          <div class="stat-icon">
            <el-icon><Trophy /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ coreMetrics.achievements }}</div>
            <div class="stat-label">科研成果</div>
            <div class="stat-trend">
              <el-icon :class="['trend-icon', coreMetrics.achievementsTrend >= 0 ? 'up' : 'down']">
                <component :is="coreMetrics.achievementsTrend >= 0 ? Top : Bottom" />
              </el-icon>
              <span :class="['trend-value', coreMetrics.achievementsTrend >= 0 ? 'up' : 'down']">
                {{ Math.abs(coreMetrics.achievementsTrend) }}%
              </span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="card-title">项目趋势分析</span>
              <el-radio-group v-model="projectChartType" size="small">
                <el-radio-button value="count">数量</el-radio-button>
                <el-radio-button value="fund">经费</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <ChartCard :option="projectTrendOption" :height="320" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span class="card-title">科室项目分布</span>
          </template>
          <ChartCard :option="deptDistributionOption" :height="320" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span class="card-title">经费使用情况</span>
          </template>
          <ChartCard :option="fundUsageOption" :height="320" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span class="card-title">成果类型分布</span>
          </template>
          <ChartCard :option="achievementTypeOption" :height="320" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span class="card-title">项目状态统计</span>
          </template>
          <ChartCard :option="projectStatusOption" :height="280" />
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="card-title">科室详细数据</span>
          <el-button type="primary" link :icon="Download" @click="handleExportTable">
            导出表格
          </el-button>
        </div>
      </template>
      <el-table :data="deptDetailData" stripe border>
        <el-table-column prop="dept" label="科室" width="150" />
        <el-table-column prop="projects" label="在研项目" align="center" sortable />
        <el-table-column prop="totalFund" label="经费总额（万元）" align="center" sortable />
        <el-table-column prop="usedFund" label="已使用（万元）" align="center" sortable />
        <el-table-column prop="usageRate" label="使用率" align="center" sortable>
          <template #default="{ row }">
            <el-progress :percentage="row.usageRate" :color="getProgressColor(row.usageRate)" />
          </template>
        </el-table-column>
        <el-table-column prop="achievements" label="科研成果" align="center" sortable />
        <el-table-column prop="researchers" label="科研人员" align="center" sortable />
        <el-table-column prop="avgFund" label="人均经费（万元）" align="center" sortable />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Refresh, Download, Folder, Money, Trophy, Top, Bottom
} from '@element-plus/icons-vue'
import ChartCard from '@/components/charts/ChartCard.vue'
import { useDictStore } from '@/store/dict'
import { useUserStore } from '@/store/user'
import {
  getStatisticsCards,
  getDeptProjectDistribution,
  getFundUsageStatistics,
  getProjectTrend,
  getAchievementTypeDistribution,
  getProjectStatusStatistics,
  getDeptDetailData,
  exportStatisticsReport
} from '@/api/dashboard'

const router = useRouter()
const dictStore = useDictStore()
const userStore = useUserStore()
const deptOptions = computed(() => dictStore.deptList)

const formatNow = () => new Date().toLocaleString('zh-CN', {
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
  hour: '2-digit',
  minute: '2-digit'
})

const updateTime = ref(formatNow())
const dimension = ref('month')
const dateRange = ref([])
const selectedDept = ref('')
const projectChartType = ref('count')
const loading = ref(false)
const exportLoading = ref(false)

const coreMetrics = reactive({
  projects: 0,
  projectsTrend: 0,
  funds: 0,
  fundsTrend: 0,
  achievements: 0,
  achievementsTrend: 0,
  researchers: 0,
  researchersTrend: 0
})

const deptDistributionData = ref([])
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
const achievementTypeData = ref([])
const projectStatusData = reactive({
  departments: [],
  series: []
})
const deptDetailData = ref([])

const defaultMonths = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']

const projectTrendOption = computed(() => {
  const xData = projectTrendData.months.length > 0 ? projectTrendData.months : defaultMonths
  const defaultNew = [12, 15, 18, 14, 22, 19, 25, 21, 28, 24, 30, 26]
  const defaultFinished = [8, 10, 12, 9, 15, 13, 18, 16, 20, 17, 22, 19]
  const newProjects = projectTrendData.newProjects.length > 0 ? projectTrendData.newProjects : defaultNew
  const finishedProjects = projectTrendData.finishedProjects.length > 0 ? projectTrendData.finishedProjects : defaultFinished

  const isFund = projectChartType.value === 'fund'
  const firstSeries = isFund ? newProjects.map(v => v * 20) : newProjects
  const secondSeries = isFund ? finishedProjects.map(v => v * 15) : finishedProjects

  return {
    tooltip: { trigger: 'axis' },
    legend: {
      data: isFund ? ['新增经费', '结题经费'] : ['新增项目', '结题项目']
    },
    xAxis: { type: 'category', data: xData },
    yAxis: { type: 'value' },
    series: [
      {
        name: isFund ? '新增经费' : '新增项目',
        type: 'line',
        smooth: true,
        data: firstSeries,
        itemStyle: { color: '#409eff' }
      },
      {
        name: isFund ? '结题经费' : '结题项目',
        type: 'line',
        smooth: true,
        data: secondSeries,
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
})

const deptDistributionOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: {
    orient: 'vertical',
    right: 10,
    top: 'center'
  },
  series: [
    {
      type: 'pie',
      radius: ['40%', '70%'],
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
      data: deptDistributionData.value.length > 0 ? deptDistributionData.value : [
        { value: 35, name: '心内科' },
        { value: 28, name: '神经内科' },
        { value: 22, name: '肿瘤科' },
        { value: 18, name: '骨科' },
        { value: 15, name: '儿科' },
        { value: 12, name: '妇产科' },
        { value: 26, name: '其他科室' }
      ]
    }
  ]
}))

const fundUsageOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  legend: {
    data: ['预算总额', '已使用']
  },
  xAxis: {
    type: 'category',
    data: fundUsageData.departments.length > 0 ? fundUsageData.departments : ['心内科', '神经内科', '肿瘤科', '骨科', '儿科', '妇产科']
  },
  yAxis: {
    type: 'value',
    name: '万元'
  },
  series: [
    {
      name: '预算总额',
      type: 'bar',
      data: fundUsageData.budget.length > 0 ? fundUsageData.budget : [580, 420, 380, 320, 280, 250],
      itemStyle: { color: '#409eff' }
    },
    {
      name: '已使用',
      type: 'bar',
      data: fundUsageData.used.length > 0 ? fundUsageData.used : [420, 350, 290, 240, 180, 160],
      itemStyle: { color: '#67c23a' }
    }
  ]
}))

const achievementTypeOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 10 },
  series: [
    {
      type: 'pie',
      radius: '65%',
      center: ['50%', '45%'],
      data: achievementTypeData.value.length > 0 ? achievementTypeData.value : [
        { value: 145, name: '论文' },
        { value: 68, name: '专利' },
        { value: 52, name: '著作' },
        { value: 38, name: '获奖' },
        { value: 25, name: '成果转化' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
}))

const projectStatusOption = computed(() => {
  const defaultSeries = [
    { name: '立项', type: 'bar', stack: 'total', data: [8, 6, 5, 4, 3, 3, 6], itemStyle: { color: '#409eff' } },
    { name: '在研', type: 'bar', stack: 'total', data: [15, 12, 10, 8, 7, 5, 10], itemStyle: { color: '#67c23a' } },
    { name: '中期检查', type: 'bar', stack: 'total', data: [6, 5, 4, 3, 2, 2, 5], itemStyle: { color: '#e6a23c' } },
    { name: '结题', type: 'bar', stack: 'total', data: [4, 3, 2, 2, 2, 1, 3], itemStyle: { color: '#f56c6c' } },
    { name: '归档', type: 'bar', stack: 'total', data: [2, 2, 1, 1, 1, 1, 2], itemStyle: { color: '#909399' } }
  ]

  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const seriesData = projectStatusData.series.length > 0
    ? projectStatusData.series.map((item, index) => ({
      name: item.name,
      type: 'bar',
      stack: 'total',
      data: item.data,
      itemStyle: { color: colors[index] || '#409eff' }
    }))
    : defaultSeries

  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['立项', '在研', '中期检查', '结题', '归档']
    },
    xAxis: {
      type: 'category',
      data: projectStatusData.departments.length > 0
        ? projectStatusData.departments
        : ['心内科', '神经内科', '肿瘤科', '骨科', '儿科', '妇产科', '其他']
    },
    yAxis: { type: 'value' },
    series: seriesData
  }
})

const getProgressColor = (percentage) => {
  if (percentage < 60) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  return '#f56c6c'
}

const loadStatisticsCards = async () => {
  try {
    const res = await getStatisticsCards()
    if (res.data) {
      Object.assign(coreMetrics, res.data)
    }
  } catch (error) {
    console.error('获取统计卡片数据失败:', error)
  }
}

const loadDeptProjectDistribution = async () => {
  try {
    const res = await getDeptProjectDistribution()
    if (res.data) {
      deptDistributionData.value = res.data
    }
  } catch (error) {
    console.error('获取科室项目分布失败:', error)
  }
}

const loadFundUsageStatistics = async () => {
  try {
    const res = await getFundUsageStatistics()
    if (res.data) {
      fundUsageData.departments = res.data.departments || []
      fundUsageData.budget = res.data.budget || []
      fundUsageData.used = res.data.used || []
    }
  } catch (error) {
    console.error('获取经费使用情况失败:', error)
  }
}

const loadProjectTrend = async () => {
  try {
    const params = { dimension: dimension.value }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getProjectTrend(params)
    if (res.data) {
      projectTrendData.months = res.data.months || []
      projectTrendData.newProjects = res.data.newProjects || []
      projectTrendData.finishedProjects = res.data.finishedProjects || []
    }
  } catch (error) {
    console.error('获取项目趋势失败:', error)
  }
}

const loadAchievementTypeDistribution = async () => {
  try {
    const res = await getAchievementTypeDistribution()
    if (res.data) {
      achievementTypeData.value = res.data
    }
  } catch (error) {
    console.error('获取成果类型分布失败:', error)
  }
}

const loadProjectStatusStatistics = async () => {
  try {
    const res = await getProjectStatusStatistics()
    if (res.data) {
      projectStatusData.departments = res.data.departments || []
      projectStatusData.series = res.data.series || []
    }
  } catch (error) {
    console.error('获取项目状态统计失败:', error)
  }
}

const loadDeptDetailData = async () => {
  try {
    const params = {}
    if (selectedDept.value) {
      params.dept = selectedDept.value
    }
    const res = await getDeptDetailData(params)
    if (res.data) {
      deptDetailData.value = res.data
    }
  } catch (error) {
    console.error('获取科室详细数据失败:', error)
  }
}

const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadStatisticsCards(),
      loadDeptProjectDistribution(),
      loadFundUsageStatistics(),
      loadProjectTrend(),
      loadAchievementTypeDistribution(),
      loadProjectStatusStatistics(),
      loadDeptDetailData()
    ])
    updateTime.value = formatNow()
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleStatCardClick = (type) => {
  const basePath = userStore.homeRoute
  if (type === 'projects') {
    router.push(`${basePath}/project/list`)
    return
  }
  if (type === 'funds') {
    router.push(`${basePath}/fund/overview`)
    return
  }
  if (type === 'achievements') {
    router.push(`${basePath}/achievement/list`)
  }
}

const handleRefresh = async () => {
  await loadAllData()
  ElMessage.success('数据已刷新')
}

const handleExport = async () => {
  exportLoading.value = true
  try {
    const params = {
      dimension: dimension.value,
      dept: selectedDept.value
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await exportStatisticsReport(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `科研统计报表_${new Date().toISOString().split('T')[0]}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('报表导出成功')
  } catch (error) {
    console.error('导出报表失败:', error)
    ElMessage.error('导出报表失败，请稍后重试')
  } finally {
    exportLoading.value = false
  }
}

const handleExportTable = async () => {
  try {
    const headers = ['科室', '在研项目', '经费总额（万元）', '已使用（万元）', '使用率', '科研成果', '科研人员', '人均经费（万元）']
    const rows = deptDetailData.value.map(row => [
      row.dept,
      row.projects,
      row.totalFund,
      row.usedFund,
      `${row.usageRate}%`,
      row.achievements,
      row.researchers,
      row.avgFund
    ])

    const csvContent = [headers.join(','), ...rows.map(row => row.join(','))].join('\n')
    const blob = new Blob([`\ufeff${csvContent}`], { type: 'text/csv;charset=utf-8' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `科室详细数据_${new Date().toISOString().split('T')[0]}.csv`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('表格导出成功')
  } catch (error) {
    console.error('导出表格失败:', error)
    ElMessage.error('导出表格失败')
  }
}

const handleDimensionChange = async () => {
  const text = dimension.value === 'month' ? '月度' : dimension.value === 'quarter' ? '季度' : '年度'
  ElMessage.info(`已切换为${text}统计`)
  await loadProjectTrend()
}

const handleDateChange = async () => {
  ElMessage.info('时间范围已更新')
  await loadProjectTrend()
}

const handleDeptChange = async () => {
  ElMessage.info('科室筛选已更新')
  await loadDeptDetailData()
}

onMounted(() => {
  dictStore.loadDeptList()
  loadAllData()
})
</script>

<style scoped>
.dashboard-statistics {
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

.action-section {
  display: flex;
  gap: 12px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  margin: 0;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  font-size: 28px;
  margin-right: 16px;
}

.projects .stat-icon {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.funds .stat-icon {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.achievements .stat-icon {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.researchers .stat-icon {
  background: rgba(156, 39, 176, 0.1);
  color: #9c27b0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 4px;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.trend-icon {
  font-size: 14px;
}

.trend-icon.up,
.trend-value.up {
  color: #67c23a;
}

.trend-icon.down,
.trend-value.down {
  color: #f56c6c;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  height: 100%;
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

.table-card {
  margin-bottom: 20px;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .title-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .stat-row .el-col,
  .chart-row .el-col {
    margin-bottom: 16px;
  }

  .filter-form {
    display: flex;
    flex-direction: column;
  }

  .filter-form :deep(.el-form-item) {
    margin-bottom: 12px;
    width: 100%;
  }

  .filter-form :deep(.el-radio-group),
  .filter-form :deep(.el-date-picker),
  .filter-form :deep(.el-select) {
    width: 100% !important;
  }
}
</style>



