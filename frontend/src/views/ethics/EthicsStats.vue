<template>
  <div class="ethics-stats-container">
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="handleStatClick('total')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon :size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statsData.total }}</div>
              <div class="stat-label">总申请数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="handleStatClick('pending')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon :size="32"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statsData.pending }}</div>
              <div class="stat-label">待审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="handleStatClick('reviewing')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon :size="32"><Edit /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statsData.reviewing }}</div>
              <div class="stat-label">审查中</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="handleStatClick('approved')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon :size="32"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statsData.approved }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header"><span class="title">审查状态分布</span></div>
          </template>
          <div ref="statusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header"><span class="title">审查类型分布</span></div>
          </template>
          <div ref="typeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="title">月度审查趋势</span>
              <el-radio-group v-model="trendType" size="small" @change="updateTrendChart">
                <el-radio-button value="申请数量" />
                <el-radio-button value="通过数量" />
                <el-radio-button value="通过率" />
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header"><span class="title">科室申请排名</span></div>
          </template>
          <div ref="departmentChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header"><span class="title">平均审查周期</span></div>
          </template>
          <div class="cycle-stats">
            <div class="cycle-item">
              <div class="cycle-label">形式预审</div>
              <div class="cycle-value">{{ cycleData.precheck }} <span class="unit">天</span></div>
            </div>
            <div class="cycle-item">
              <div class="cycle-label">伦理评审</div>
              <div class="cycle-value">{{ cycleData.review }} <span class="unit">天</span></div>
            </div>
            <div class="cycle-item">
              <div class="cycle-label">审查决议</div>
              <div class="cycle-value">{{ cycleData.decision }} <span class="unit">天</span></div>
            </div>
            <div class="cycle-item">
              <div class="cycle-label">总周期</div>
              <div class="cycle-value">{{ cycleData.total }} <span class="unit">天</span></div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'
import { Document, Clock, Edit, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useEthicsStore } from '@/store/ethics'
import * as echarts from 'echarts'

const ethicsStore = useEthicsStore()
const trendType = ref('申请数量')
const statusChartRef = ref(null)
const typeChartRef = ref(null)
const trendChartRef = ref(null)
const departmentChartRef = ref(null)
let statusChart = null
let typeChart = null
let trendChart = null
let departmentChart = null

const statsData = reactive({ total: 0, pending: 0, reviewing: 0, approved: 0 })
const cycleData = reactive({ precheck: 3.5, review: 12.8, decision: 2.3, total: 18.6 })

// 从store获取真实项目数据，与审查模块同步
const applicationData = computed(() => {
  const list = ethicsStore.applicationList
  if (list && list.length > 0) return list
  // 如果store中没有数据，返回空数组
  return []
})

const loadData = async () => {
  try {
    await ethicsStore.fetchApplicationList({ page: 1, pageSize: 9999 })
  } catch (error) {
    console.error('加载审查数据失败:', error)
  }
}

const computeStats = () => {
  const list = applicationData.value
  statsData.total = list.length
  statsData.pending = list.filter(a => a.status === 'pending' || a.status === 'draft').length
  statsData.reviewing = list.filter(a => ['reviewing', 'prechecked', 'assigned'].includes(a.status)).length
  statsData.approved = list.filter(a => a.status === 'approved').length
}

const handleStatClick = (type) => {
  const labels = { total: '总申请数', pending: '待审核', reviewing: '审查中', approved: '已通过' }
  ElMessage.info(`${labels[type]}：${statsData[type]} 项`)
}

const initStatusChart = () => {
  if (!statusChartRef.value) return
  statusChart = echarts.init(statusChartRef.value)
  const list = applicationData.value
  const data = [
    { value: list.filter(a => a.status === 'pending' || a.status === 'draft').length, name: '待审核', itemStyle: { color: '#909399' } },
    { value: list.filter(a => a.status === 'prechecked' || a.status === 'assigned').length, name: '预审通过', itemStyle: { color: '#409EFF' } },
    { value: list.filter(a => a.status === 'reviewing').length, name: '伦理评审中', itemStyle: { color: '#E6A23C' } },
    { value: list.filter(a => a.status === 'approved').length, name: '已通过', itemStyle: { color: '#67C23A' } },
    { value: list.filter(a => a.status === 'rejected').length, name: '未通过', itemStyle: { color: '#F56C6C' } }
  ].filter(d => d.value > 0)
  statusChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{ type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
      labelLine: { show: false }, data }]
  })
}

const initTypeChart = () => {
  if (!typeChartRef.value) return
  typeChart = echarts.init(typeChartRef.value)
  const list = applicationData.value
  // 兼容 reviewType 或 review_type 字段
  const getType = (a) => a.reviewType || a.review_type || ''
  const data = [
    { value: list.filter(a => getType(a) === 'initial').length, name: '初始审查', itemStyle: { color: '#5470C6' } },
    { value: list.filter(a => getType(a) === 'annual').length, name: '年度跟踪审查', itemStyle: { color: '#91CC75' } },
    { value: list.filter(a => getType(a) === 'amendment').length, name: '修正案审查', itemStyle: { color: '#FAC858' } }
  ].filter(d => d.value > 0)
  typeChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: 10, top: 'center' },
    series: [{ type: 'pie', radius: '65%', center: ['40%', '50%'], data,
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } } }]
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  updateTrendChart()
}

const updateTrendChart = () => {
  if (!trendChart) return
  const list = applicationData.value
  const months = ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月']
  // 兼容不同数据格式：applyMonth 或从 createTime/applyDate 提取月份
  const getMonth = (a) => {
    if (a.applyMonth) return a.applyMonth
    const dateStr = a.createTime || a.applyDate || a.create_time
    if (dateStr) return new Date(dateStr).getMonth() + 1
    return 0
  }
  const appByMonth = months.map((_, i) => list.filter(a => getMonth(a) === i + 1).length)
  const approvedByMonth = months.map((_, i) => list.filter(a => getMonth(a) === i + 1 && a.status === 'approved').length)
  const rateByMonth = appByMonth.map((v, i) => v > 0 ? ((approvedByMonth[i] / v) * 100).toFixed(1) : 0)

  let option = {}
  if (trendType.value === '申请数量') {
    option = { tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: months, boundaryGap: false }, yAxis: { type: 'value', name: '数量' },
      series: [{ name: '申请数量', type: 'line', data: appByMonth, smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(64,158,255,0.3)'},{offset:1,color:'rgba(64,158,255,0.05)'}]) },
        itemStyle: { color: '#409EFF' } }] }
  } else if (trendType.value === '通过数量') {
    option = { tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: months, boundaryGap: false }, yAxis: { type: 'value', name: '数量' },
      series: [{ name: '通过数量', type: 'line', data: approvedByMonth, smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(103,194,58,0.3)'},{offset:1,color:'rgba(103,194,58,0.05)'}]) },
        itemStyle: { color: '#67C23A' } }] }
  } else {
    option = { tooltip: { trigger: 'axis', formatter: '{b}: {c}%' }, xAxis: { type: 'category', data: months, boundaryGap: false },
      yAxis: { type: 'value', name: '通过率(%)', min: 0, max: 100 },
      series: [{ name: '通过率', type: 'line', data: rateByMonth, smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(230,162,60,0.3)'},{offset:1,color:'rgba(230,162,60,0.05)'}]) },
        itemStyle: { color: '#E6A23C' } }] }
  }
  trendChart.setOption(option)
}

const initDepartmentChart = () => {
  if (!departmentChartRef.value) return
  departmentChart = echarts.init(departmentChartRef.value)
  const list = applicationData.value
  const deptMap = {}
  list.forEach(a => { const dept = a.department || '未知科室'; deptMap[dept] = (deptMap[dept] || 0) + 1 })
  const sorted = Object.entries(deptMap).sort((a, b) => a[1] - b[1])
  departmentChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: sorted.map(s => s[0]) },
    series: [{ name: '申请数量', type: 'bar', data: sorted.map(s => s[1]),
      itemStyle: { color: new echarts.graphic.LinearGradient(0,0,1,0,[{offset:0,color:'#83bff6'},{offset:1,color:'#188df0'}]), borderRadius: [0,5,5,0] } }]
  })
}

const handleResize = () => { statusChart?.resize(); typeChart?.resize(); trendChart?.resize(); departmentChart?.resize() }

// 监听store数据变化，自动刷新统计和图表
watch(() => ethicsStore.applicationList, () => {
  computeStats()
  if (statusChart) initStatusChart()
  if (typeChart) initTypeChart()
  if (trendChart) updateTrendChart()
  if (departmentChart) initDepartmentChart()
}, { deep: true })

onMounted(async () => {
  await loadData()
  computeStats()
  initStatusChart()
  initTypeChart()
  initTrendChart()
  initDepartmentChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  statusChart?.dispose(); typeChart?.dispose(); trendChart?.dispose(); departmentChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.ethics-stats-container { padding: 20px; }
.stats-cards { margin-bottom: 20px; }
.stat-card { cursor: pointer; transition: transform 0.3s; }
.stat-card:hover { transform: translateY(-5px); }
.stat-content { display: flex; align-items: center; gap: 20px; }
.stat-icon { width: 64px; height: 64px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.stat-info { flex: 1; }
.stat-value { font-size: 28px; font-weight: 600; color: #303133; line-height: 1.2; margin-bottom: 5px; }
.stat-label { font-size: 14px; color: #909399; }
.chart-row { margin-bottom: 20px; }
.chart-card { height: 100%; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header .title { font-size: 16px; font-weight: 600; color: #303133; }
.chart-container { width: 100%; height: 300px; }
.cycle-stats { display: grid; grid-template-columns: repeat(2, 1fr); gap: 30px; padding: 40px 20px; }
.cycle-item { text-align: center; }
.cycle-label { font-size: 14px; color: #909399; margin-bottom: 10px; }
.cycle-value { font-size: 36px; font-weight: 600; color: #409EFF; }
.cycle-value .unit { font-size: 16px; color: #909399; margin-left: 5px; }
</style>
