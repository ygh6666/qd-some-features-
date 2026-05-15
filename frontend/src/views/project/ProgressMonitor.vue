<template>
  <div class="progress-monitor-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="进度状态">
          <el-select v-model="searchForm.progressStatus" placeholder="请选择" clearable>
            <el-option label="正常" value="ontrack" />
            <el-option label="超前" value="ahead" />
            <el-option label="滞后" value="delayed" />
            <el-option label="预警" value="warning" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属科室">
          <el-input v-model="searchForm.department" placeholder="请输入科室" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-number" style="color: #409eff">{{ stats.total }}</div>
            <div class="stat-label">在研项目</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-number" style="color: #67c23a">{{ stats.ontrack }}</div>
            <div class="stat-label">进度正常</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-number" style="color: #e6a23c">{{ stats.delayed }}</div>
            <div class="stat-label">进度滞后</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-number" style="color: #f56c6c">{{ stats.warning }}</div>
            <div class="stat-label">预警项目</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span class="title">项目进度监控</span>
          <el-button type="success" :icon="Download" @click="handleExport">导出报表</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectCode" label="项目编号" width="130" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="90" />
        <el-table-column prop="department" label="科室" width="110" />
        <el-table-column prop="progress" label="进度" width="160">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :color="getProgressColor(row.progress)" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column prop="expectedProgress" label="计划进度" width="90">
          <template #default="{ row }">{{ row.expectedProgress }}%</template>
        </el-table-column>
        <el-table-column prop="deviation" label="偏差" width="80">
          <template #default="{ row }">
            <span :style="{ color: row.deviation >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.deviation >= 0 ? '+' : '' }}{{ row.deviation }}%
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="progressStatus" label="状态" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.progressStatus === 'ahead'" type="success">超前</el-tag>
            <el-tag v-else-if="row.progressStatus === 'ontrack'" type="primary">正常</el-tag>
            <el-tag v-else-if="row.progressStatus === 'delayed'" type="warning">滞后</el-tag>
            <el-tag v-else-if="row.progressStatus === 'warning'" type="danger">预警</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="endDate" label="截止日期" width="110" />
        <el-table-column prop="remainDays" label="剩余天数" width="90">
          <template #default="{ row }">
            <span :style="{ color: row.remainDays < 90 ? '#f56c6c' : '#303133' }">{{ row.remainDays }}天</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">详情</el-button>
            <el-button v-if="canSendRemind && !isResearcher" link type="warning" @click="handleRemind(row)">催办</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getProgressMonitorList, getProgressStats, sendRemindNotice, exportProgressMonitor } from '@/api/project'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const searchForm = reactive({ projectName: '', progressStatus: '', department: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref([])

const stats = ref({ total: 0, ontrack: 0, delayed: 0, warning: 0 })

const getProgressColor = (progress) => {
  if (progress >= 80) return '#67c23a'
  if (progress >= 50) return '#409eff'
  if (progress >= 30) return '#e6a23c'
  return '#f56c6c'
}

const loadStats = async () => {
  try {
    const res = await getProgressStats()
    if (res.code === 200) {
      stats.value = res.data || { total: 0, ontrack: 0, delayed: 0, warning: 0 }
    }
  } catch (e) {
    console.error('获取进度统计失败:', e)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getProgressMonitorList({
      page: pagination.page,
      size: pagination.size,
      projectName: searchForm.projectName,
      progressStatus: searchForm.progressStatus,
      department: searchForm.department
    })
    if (res.code === 200) {
      tableData.value = res.data.list || res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e) {
    console.error('获取进度监控列表失败:', e)
    ElMessage.error('获取进度监控列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { projectName: '', progressStatus: '', department: '' }); handleSearch() }

const handleView = (row) => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/detail/${row.id}`)
}

const canSendRemind = computed(() =>
  ['researcher', 'department_head', 'research_manager'].includes(userStore.userRole)
)

const isResearcher = computed(() => userStore.userRole === 'researcher')

const handleRemind = async (row) => {
  try {
    const res = await sendRemindNotice(row.id)
    if (res.code === 200) {
      const result = res.data || {}
      if (result.success) {
        ElMessage.success(result.message || '已发送催办通知')
      } else {
        ElMessage.warning(result.message || '无法发送催办')
      }
    }
  } catch (e) {
    ElMessage.error(e?.rawMessage || e?.message || '发送催办通知失败')
  }
}

const handleExport = async () => {
  try {
    const res = await exportProgressMonitor({
      projectName: searchForm.projectName,
      progressStatus: searchForm.progressStatus,
      department: searchForm.department
    })
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `项目进度监控_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error('导出失败:', e)
    ElMessage.error('导出Excel失败')
  }
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped>
.progress-monitor-container { padding: 20px; }
.search-card { margin-bottom: 20px; }
.search-form { margin-bottom: 0; }
.stat-row { margin-bottom: 20px; }
.stat-card { border-radius: 8px; }
.stat-content { text-align: center; padding: 10px 0; }
.stat-number { font-size: 32px; font-weight: 700; }
.stat-label { font-size: 14px; color: #909399; margin-top: 8px; }
.table-card { min-height: 600px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header .title { font-size: 16px; font-weight: 600; color: #303133; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
