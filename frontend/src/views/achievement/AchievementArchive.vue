<template>
  <div class="achievement-archive-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2>成果归档</h2>
        <p class="subtitle">查看和管理已归档的科研成果</p>
      </div>
      <div class="header-right">
        <el-button :icon="Download" @click="handleExport">导出归档数据</el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="16">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(64, 158, 255, 0.1);">
              <el-icon :size="24" color="#409EFF"><FolderOpened /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ archiveStats.total }}</div>
              <div class="stat-label">归档总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(103, 194, 58, 0.1);">
              <el-icon :size="24" color="#67C23A"><Reading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ archiveStats.papers }}</div>
              <div class="stat-label">论文</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(230, 162, 60, 0.1);">
              <el-icon :size="24" color="#E6A23C"><Medal /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ archiveStats.patents }}</div>
              <div class="stat-label">专利</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(245, 108, 108, 0.1);">
              <el-icon :size="24" color="#F56C6C"><Trophy /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ archiveStats.others }}</div>
              <div class="stat-label">其他</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 筛选区域 -->
    <el-card class="filter-card" shadow="never">
      <el-form :model="filters" inline>
        <el-form-item label="成果类型">
          <el-select v-model="filters.type" placeholder="全部类型" clearable @change="handleSearch">
            <el-option label="论文" value="paper" />
            <el-option label="专利" value="patent" />
            <el-option label="著作" value="book" />
            <el-option label="获奖" value="award" />
            <el-option label="成果转化" value="transformation" />
          </el-select>
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="filters.department" placeholder="全部科室" clearable @change="handleSearch">
            <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="归档年份">
          <el-date-picker
            v-model="filters.archiveYear"
            type="year"
            placeholder="选择年份"
            value-format="YYYY"
            @change="handleSearch"
          />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索成果名称、作者"
            clearable
            @keyup.enter="handleSearch"
            style="width: 200px;"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 归档列表 -->
    <el-card class="list-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>归档列表</span>
          <div class="header-info">
            <span class="info-text">共 {{ pagination.total }} 条记录</span>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="archiveList"
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="成果名称" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">{{ getTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="第一作者/负责人" width="120" />
        <el-table-column prop="department" label="所属科室" width="120" />
        <el-table-column prop="publishDate" label="发表/授权日期" width="120" />
        <el-table-column prop="archiveDate" label="归档日期" width="120" />
        <el-table-column prop="archiveBy" label="归档人" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="handleDownload(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 统计图表 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span>归档成果类型分布</span>
          </template>
          <div ref="typeChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card" shadow="never">
          <template #header>
            <span>归档成果年度趋势</span>
          </template>
          <div ref="trendChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAchievementStore } from '@/store/achievement'
import { useDictStore } from '@/store/dict'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import {
  Download,
  Search,
  Refresh,
  FolderOpened,
  Reading,
  Medal,
  Trophy
} from '@element-plus/icons-vue'
import { exportArchivedAchievementList, getArchivedAchievementList } from '@/api/achievement'
import * as echarts from 'echarts'

const router = useRouter()
const achievementStore = useAchievementStore()
const dictStore = useDictStore()
const userStore = useUserStore()
const deptOptions = computed(() => dictStore.deptList)

// 加载状态
const loading = ref(false)

// 归档列表
const archiveList = ref([])

// 分页信息
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 筛选条件
const filters = reactive({
  type: '',
  department: '',
  archiveYear: '',
  keyword: ''
})

// 归档统计
const archiveStats = reactive({
  total: 0,
  papers: 0,
  patents: 0,
  others: 0
})

// 图表引用
const typeChartRef = ref(null)
const trendChartRef = ref(null)
let typeChart = null
let trendChart = null

// 页面加载
onMounted(async () => {
  dictStore.loadDeptList()
  await loadArchiveList()
  await loadArchiveStats()
  initCharts()
})

// 页面卸载
onUnmounted(() => {
  if (typeChart) {
    typeChart.dispose()
  }
  if (trendChart) {
    trendChart.dispose()
  }
})

// 加载归档列表
const loadArchiveList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    if (filters.type) params.type = filters.type
    if (filters.department) params.department = filters.department
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.archiveYear) {
      params.startDate = `${filters.archiveYear}-01-01`
      params.endDate = `${filters.archiveYear}-12-31`
    }
    const res = await getArchivedAchievementList(params)
    archiveList.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    ElMessage.error('加载归档列表失败')
  } finally {
    loading.value = false
  }
}

// 加载归档统计
const loadArchiveStats = async () => {
  try {
    // 获取所有归档数据用于统计（大分页）
    const params = { page: 1, pageSize: 10000 }
    const res = await getArchivedAchievementList(params)
    const allData = res.data.list || []
    const total = res.data.total || 0

    // 按类型统计
    const typeCount = { paper: 0, patent: 0, book: 0, award: 0, transformation: 0 }
    allData.forEach(item => {
      if (typeCount[item.type] !== undefined) {
        typeCount[item.type]++
      }
    })
    archiveStats.total = total
    archiveStats.papers = typeCount.paper
    archiveStats.patents = typeCount.patent
    archiveStats.others = total - typeCount.paper - typeCount.patent

    // 渲染类型分布饼图
    const typeLabels = { paper: '论文', patent: '专利', book: '著作', award: '获奖', transformation: '成果转化' }
    const typeChartData = Object.entries(typeCount)
      .filter(([, count]) => count > 0)
      .map(([key, count]) => ({ value: count, name: typeLabels[key] || key }))
    renderArchiveTypeChart(typeChartData)

    // 按归档年份统计趋势
    const yearMap = {}
    allData.forEach(item => {
      const y = item.archiveTime ? item.archiveTime.substring(0, 4) : null
      if (y) {
        yearMap[y] = (yearMap[y] || 0) + 1
      }
    })
    const sortedYears = Object.keys(yearMap).sort()
    const trendData = {
      years: sortedYears,
      counts: sortedYears.map(y => yearMap[y])
    }
    renderArchiveTrendChart(trendData)
  } catch (error) {
    console.error('加载归档统计失败', error)
  }
}

// 初始化图表实例
const initCharts = () => {
  if (typeChartRef.value && !typeChart) {
    typeChart = echarts.init(typeChartRef.value)
  }
  if (trendChartRef.value && !trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
}

// 渲染归档类型分布图
const renderArchiveTypeChart = (typeData) => {
  if (!typeChart) return
  typeChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '成果类型',
        type: 'pie',
        radius: '50%',
        data: typeData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  })
}

// 渲染归档年度趋势图
const renderArchiveTrendChart = (trendData) => {
  if (!trendChart) return
  trendChart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: trendData.years || []
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '归档数量',
        type: 'line',
        data: trendData.counts || [],
        smooth: true,
        itemStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          color: 'rgba(64, 158, 255, 0.2)'
        }
      }
    ]
  })
}

// 获取类型标签
const getTypeLabel = (type) => {
  const typeMap = {
    paper: '论文',
    patent: '专利',
    book: '著作',
    award: '获奖',
    transformation: '成果转化'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type) => {
  const typeMap = {
    paper: 'success',
    patent: 'warning',
    book: 'danger',
    award: 'info',
    transformation: ''
  }
  return typeMap[type] || ''
}

// 搜索
const handleSearch = async () => {
  pagination.page = 1
  await loadArchiveList()
}

// 重置
const handleReset = async () => {
  Object.assign(filters, {
    type: '',
    department: '',
    archiveYear: '',
    keyword: ''
  })
  pagination.page = 1
  await loadArchiveList()
}

// 分页大小变化
const handleSizeChange = async () => {
  await loadArchiveList()
}

// 页码变化
const handlePageChange = async () => {
  await loadArchiveList()
}

// 查看详情
const handleView = (row) => {
  router.push(`${userStore.homeRoute}/achievement/detail/${row.id}`)
}

// 下载
const handleDownload = (row) => {
  ElMessage.info('下载功能开发中...')
}

// 导出
const handleExport = async () => {
  try {
    const params = {
      type: filters.type || undefined,
      department: filters.department || undefined,
      keyword: filters.keyword || undefined
    }
    if (filters.archiveYear) {
      params.archiveYear = filters.archiveYear
    }
    const res = await exportArchivedAchievementList(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `\u6210\u679c\u5f52\u6863\u6570\u636e_${new Date().toISOString().split('T')[0]}.xlsx`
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
</script>

<style scoped>
.achievement-archive-container {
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

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  margin-right: 16px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.filter-card {
  margin-bottom: 20px;
}

.list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-text {
  font-size: 14px;
  color: #909399;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.chart-card {
  margin-bottom: 20px;
}
</style>
