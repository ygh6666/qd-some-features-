<template>
  <div class="achievement-statistics-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2>成果统计</h2>
        <p class="subtitle">多维度统计分析科研成果数据</p>
      </div>
      <div class="header-right">
        <el-date-picker
          v-model="year"
          type="year"
          placeholder="选择年份"
          format="YYYY"
          value-format="YYYY"
          @change="handleYearChange"
          style="width: 120px; margin-right: 12px;"
        />
        <el-button :icon="Refresh" @click="refreshData">刷新数据</el-button>
      </div>
    </div>

    <!-- 概览统计卡片 -->
    <el-row :gutter="16" class="overview-cards">
      <el-col :span="4">
        <div class="overview-card" style="border-top: 3px solid #409EFF;">
          <div class="overview-value">{{ statistics.total }}</div>
          <div class="overview-label">成果总数</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card" style="border-top: 3px solid #67C23A;">
          <div class="overview-value">{{ statistics.papers }}</div>
          <div class="overview-label">论文</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card" style="border-top: 3px solid #E6A23C;">
          <div class="overview-value">{{ statistics.patents }}</div>
          <div class="overview-label">专利</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card" style="border-top: 3px solid #F56C6C;">
          <div class="overview-value">{{ statistics.books }}</div>
          <div class="overview-label">著作</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card" style="border-top: 3px solid #909399;">
          <div class="overview-value">{{ statistics.awards }}</div>
          <div class="overview-label">获奖</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="overview-card" style="border-top: 3px solid #673AB7;">
          <div class="overview-value">{{ statistics.transformations }}</div>
          <div class="overview-label">成果转化</div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域第一行：类型分布 + 科室分布 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="chart-title">成果类型分布</span>
          </template>
          <div ref="typeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="chart-title">科室成果分布</span>
          </template>
          <div ref="deptChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域第二行：年度趋势 + 状态分布 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="chart-title">年度成果趋势</span>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="chart-title">成果状态分布</span>
          </template>
          <div ref="statusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 科室成果排名表格 -->
    <el-card shadow="never" class="rank-card">
      <template #header>
        <span class="chart-title">科室成果排名</span>
      </template>
      <el-table :data="departmentRankList" stripe style="width: 100%">
        <el-table-column type="index" label="排名" width="70" align="center">
          <template #default="{ $index }">
            <span
              class="rank-badge"
              :class="{ 'rank-top': $index < 3 }"
            >{{ $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="科室名称" min-width="150" />
        <el-table-column prop="count" label="成果总数" width="120" align="center" sortable />
        <el-table-column label="占比" width="200">
          <template #default="{ row }">
            <el-progress
              :percentage="statistics.total ? Math.round(row.count / statistics.total * 100) : 0"
              :stroke-width="14"
              :color="'#409EFF'"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useAchievementStore } from '@/store/achievement'
import { Refresh } from '@element-plus/icons-vue'
import { getAchievementTrend } from '@/api/achievement'
import * as echarts from 'echarts'

const achievementStore = useAchievementStore()

// 年份筛选
const year = ref(new Date().getFullYear().toString())

// 统计数据
const statistics = reactive({
  total: 0,
  papers: 0,
  patents: 0,
  books: 0,
  awards: 0,
  transformations: 0,
  pending: 0,
  approved: 0,
  archived: 0
})

// 科室排名数据
const departmentRankList = ref([])

// 图表 DOM 引用
const typeChartRef = ref(null)
const deptChartRef = ref(null)
const trendChartRef = ref(null)
const statusChartRef = ref(null)

// 图表实例
let typeChart = null
let deptChart = null
let trendChart = null
let statusChart = null

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await achievementStore.fetchStatistics()
    if (res && res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (e) {
    console.error('加载统计概览失败', e)
  }
}

// 加载类型统计并渲染饼图
const loadTypeChart = async () => {
  try {
    const res = await achievementStore.fetchTypeStatistics()
    const data = res?.data || []
    renderTypeChart(data)
  } catch (e) {
    console.error('加载类型统计失败', e)
  }
}

// 加载科室统计并渲染柱状图
const loadDeptChart = async () => {
  try {
    const res = await achievementStore.fetchDepartmentStatistics()
    const data = res?.data || []
    departmentRankList.value = [...data].sort((a, b) => b.count - a.count)
    renderDeptChart(data)
  } catch (e) {
    console.error('加载科室统计失败', e)
  }
}

// 渲染类型分布饼图
const renderTypeChart = (data) => {
  if (!typeChartRef.value) return
  if (!typeChart) {
    typeChart = echarts.init(typeChartRef.value)
  }
  const colorMap = {
    paper: '#67C23A',
    patent: '#E6A23C',
    book: '#F56C6C',
    award: '#909399',
    transformation: '#673AB7'
  }
  typeChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 10, left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{c}项' },
      data: data.map(item => ({
        name: item.name,
        value: item.count,
        itemStyle: { color: colorMap[item.type] || '#409EFF' }
      }))
    }]
  })
}

// 渲染科室分布柱状图
const renderDeptChart = (data) => {
  if (!deptChartRef.value) return
  if (!deptChart) {
    deptChart = echarts.init(deptChartRef.value)
  }
  const sorted = [...data].sort((a, b) => b.count - a.count)
  deptChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: sorted.map(d => d.department),
      axisLabel: { rotate: 30 }
    },
    yAxis: { type: 'value', name: '成果数量' },
    series: [{
      type: 'bar',
      data: sorted.map(d => d.count),
      barWidth: '50%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: '#79bbff' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

// 加载年度趋势数据
const loadTrendChart = async () => {
  try {
    const res = await getAchievementTrend({})
    const data = res?.data || {}
    renderTrendChart(data)
  } catch (e) {
    console.error('加载年度趋势失败', e)
  }
}

// 渲染年度趋势折线图
const renderTrendChart = (data) => {
  if (!trendChartRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  const years = data.years || []
  const seriesConfig = [
    { key: 'paper', name: '论文', color: '#67C23A' },
    { key: 'patent', name: '专利', color: '#E6A23C' },
    { key: 'book', name: '著作', color: '#F56C6C' },
    { key: 'award', name: '获奖', color: '#909399' },
    { key: 'transformation', name: '成果转化', color: '#673AB7' }
  ]
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: seriesConfig.map(s => s.name), bottom: 10 },
    grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
    xAxis: { type: 'category', data: years, boundaryGap: false },
    yAxis: { type: 'value', name: '数量' },
    series: seriesConfig.map(s => ({
      name: s.name,
      type: 'line',
      smooth: true,
      data: data[s.key] || [],
      lineStyle: { color: s.color },
      itemStyle: { color: s.color }
    }))
  })
}

// 渲染状态分布饼图
const renderStatusChart = () => {
  if (!statusChartRef.value) return
  if (!statusChart) {
    statusChart = echarts.init(statusChartRef.value)
  }
  statusChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 10, left: 'center' },
    series: [{
      type: 'pie',
      radius: '65%',
      label: { show: true, formatter: '{b}\n{c}项' },
      data: [
        { name: '待审核', value: statistics.pending, itemStyle: { color: '#E6A23C' } },
        { name: '已通过', value: statistics.approved, itemStyle: { color: '#67C23A' } },
        { name: '已归档', value: statistics.archived, itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  typeChart?.resize()
  deptChart?.resize()
  trendChart?.resize()
  statusChart?.resize()
}

// 年份切换
const handleYearChange = () => {
  refreshData()
}

// 刷新所有数据
const refreshData = async () => {
  await loadStatistics()
  await loadTypeChart()
  await loadDeptChart()
  await loadTrendChart()
  await nextTick()
  renderStatusChart()
}

onMounted(async () => {
  await refreshData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  typeChart?.dispose()
  deptChart?.dispose()
  trendChart?.dispose()
  statusChart?.dispose()
})
</script>

<style scoped>
.achievement-statistics-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-left .subtitle {
  margin: 5px 0 0 0;
  font-size: 14px;
  color: #909399;
}

.overview-cards {
  margin-bottom: 20px;
}

.overview-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.overview-label {
  font-size: 14px;
  color: #909399;
}

.chart-row {
  margin-bottom: 16px;
}

.chart-card {
  height: 100%;
}

.chart-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.chart-container {
  width: 100%;
  height: 350px;
}

.rank-card {
  margin-bottom: 20px;
}

.rank-badge {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: 50%;
  font-size: 12px;
  font-weight: bold;
  background: #ebeef5;
  color: #606266;
}

.rank-badge.rank-top {
  background: #409EFF;
  color: #fff;
}
</style>
