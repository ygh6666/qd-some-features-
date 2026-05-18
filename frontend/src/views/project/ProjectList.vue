<template>
  <div class="project-list-container">
    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="项目名称">
          <el-input
            v-model="filterForm.keyword"
            placeholder="请输入项目名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="项目状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="草稿" value="draft" />
            <el-option label="申报中" value="applying" />
            <el-option label="进行中" value="processing" />
            <el-option label="中期检查" value="midterm" />
            <el-option label="待结题" value="finishing" />
            <el-option label="已结题" value="completed" />
            <el-option label="已终止" value="terminated" />
            <el-option label="已归档" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属科室">
          <el-select v-model="filterForm.department" placeholder="全部科室" clearable style="width: 140px">
            <el-option v-for="dept in projectDepartmentOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="filterForm.type" placeholder="全部类型" clearable style="width: 140px">
            <el-option v-for="item in projectTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <div class="action-bar">
      <div class="action-left">
        <el-button v-if="canCreateEntry" type="primary" :icon="Plus" @click="handleAdd">新建项目</el-button>
        <el-button type="success" :icon="DataAnalysis" @click="handleOpenAnalysis">统计分析</el-button>
        <el-button :icon="Download" @click="handleExport">导出</el-button>
      </div>
      <div class="action-right">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button value="card">
            <el-icon><Grid /></el-icon>
          </el-radio-button>
          <el-radio-button value="list">
            <el-icon><List /></el-icon>
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <el-row :gutter="16" class="statistics-row">
      <el-col :xs="12" :sm="8" :md="4">
        <div class="statistics-card total">
          <div class="statistics-value">{{ projectStats.total }}</div>
          <div class="statistics-label">项目总数</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="statistics-card applying">
          <div class="statistics-value">{{ projectStats.applying + projectStats.pending + projectStats.ethics_pending }}</div>
          <div class="statistics-label">申报中</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="statistics-card processing">
          <div class="statistics-value">{{ projectStats.processing + projectStats.midterm + projectStats.finishing }}</div>
          <div class="statistics-label">进行中</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="statistics-card completed">
          <div class="statistics-value">{{ projectStats.completed }}</div>
          <div class="statistics-label">已结题</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="statistics-card archived">
          <div class="statistics-value">{{ projectStats.archived }}</div>
          <div class="statistics-label">已归档</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4">
        <div class="statistics-card terminated">
          <div class="statistics-value">{{ projectStats.terminated }}</div>
          <div class="statistics-label">已终止</div>
        </div>
      </el-col>
    </el-row>

    <!-- 项目卡片列表 -->
    <div v-if="viewMode === 'card'" class="project-cards">
      <el-row :gutter="20">
        <el-col v-for="project in projectList" :key="project.id" :xs="24" :sm="12" :lg="8" :xl="6">
          <el-card class="project-card" shadow="hover">
            <div class="card-header">
              <el-tag :type="getStatusType(project.status)" size="small" effect="dark">
                {{ getStatusText(project.status, project.statusLabel) }}
              </el-tag>
              <el-tag :type="getTypeTagType(project.type)" size="small">
                {{ getTypeText(project.type) }}
              </el-tag>
            </div>
            <h3 class="project-title">{{ project.name }}</h3>
            <div class="project-info">
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>{{ project.leader }}</span>
              </div>
              <div class="info-item">
                <el-icon><OfficeBuilding /></el-icon>
                <span>{{ project.department }}</span>
              </div>
              <div class="info-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ project.startDate }} ~ {{ project.endDate }}</span>
              </div>
              <div class="info-item">
                <el-icon><Money /></el-icon>
                <span>{{ project.budget }}万元</span>
              </div>
            </div>
            <div class="project-progress">
              <div class="progress-header">
                <span>项目进度</span>
                <span>{{ project.progress }}%</span>
              </div>
              <el-progress
                :percentage="project.progress"
                :stroke-width="6"
                :show-text="false"
                :color="getProgressColor(project.progress)"
              />
            </div>
            <div class="card-footer">
              <el-button type="primary" link size="small" @click="handleView(project)">
                查看详情
              </el-button>
              <el-dropdown v-if="hasProjectActions(project)" trigger="click" @command="(cmd) => handleCommand(cmd, project)">
                <el-button type="primary" link size="small" @click.stop>
                  更多操作
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <template v-if="project.status === 'terminated'">
                      <el-dropdown-item v-if="canDeleteProjectRow(project)" command="delete">
                        <span style="color: #f56c6c">删除项目</span>
                      </el-dropdown-item>
                    </template>
                    <template v-else-if="project.status === 'completed'">
                      <el-dropdown-item
                        v-if="isResearcher ? canRegisterAchievementRow(project) : canArchiveProjectRow(project)"
                        :command="isResearcher ? 'achievementRegister' : 'archive'"
                      >
                        {{ isResearcher ? '成果登记' : '项目归档' }}
                      </el-dropdown-item>
                    </template>
                    <template v-else-if="project.status === 'draft'">
                      <el-dropdown-item v-if="canEditProjectRow(project)" command="edit">编辑</el-dropdown-item>
                    </template>
                    <template v-else>
                      <el-dropdown-item v-if="canEditProjectRow(project)" command="edit">{{ project.status === 'processing' ? '申请修改' : '编辑' }}</el-dropdown-item>
                      <template v-if="FUND_ALLOWED_PROJECT_STATUS.has(project.status)">
                        <el-dropdown-item v-if="canSubmitReportEntry" command="report">进展报告</el-dropdown-item>
                        <el-dropdown-item v-if="canSubmitLifecycleEntry" command="midterm">中期检查</el-dropdown-item>
                        <el-dropdown-item v-if="canSubmitLifecycleEntry" command="finish">结题申请</el-dropdown-item>
                      </template>
                      <el-dropdown-item
                        v-if="canDeleteProjectRow(project)"
                        command="delete"
                        divided
                      >
                        <span style="color: #f56c6c">删除项目</span>
                      </el-dropdown-item>
                    </template>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 项目表格列表 -->
    <el-card v-else class="table-card">
      <el-table :data="projectList" stripe style="width: 100%">
        <el-table-column prop="name" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="100" />
        <el-table-column prop="department" label="所属科室" width="100" />
        <el-table-column prop="type" label="项目类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status, row.statusLabel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="budget" label="预算(万)" width="100" />
        <el-table-column prop="progress" label="进度" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="row.progress"
              :stroke-width="6"
              :color="getProgressColor(row.progress)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button v-if="canEditProjectRow(row)" type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[12, 24, 36, 48]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog
      v-model="analysisDialogVisible"
      title="项目统计分析"
      width="960px"
      destroy-on-close
    >
      <el-row :gutter="16">
        <el-col :xs="24" :md="12">
          <ChartCard :option="statusPieOption" :height="320" />
        </el-col>
        <el-col :xs="24" :md="12">
          <ChartCard :option="lifecycleBarOption" :height="320" />
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Download, Grid, List, DataAnalysis,
  User, OfficeBuilding, Calendar, Money, ArrowDown
} from '@element-plus/icons-vue'
import ChartCard from '@/components/charts/ChartCard.vue'
import {
  getProjectList,
  getProjectStatistics,
  deleteProject,
  archiveProject,
  getProjectTypes,
  exportProjectList
} from '@/api/project'
import * as XLSX from 'xlsx'
import { useUserStore } from '@/store/user'
import { useDictStore } from '@/store/dict'
import { DEFAULT_PROJECT_TYPE_OPTIONS, ensureOptionList } from '@/utils/businessDict'
import { getProjectStatusDisplayText, isProjectReviewPending, FUND_ALLOWED_PROJECT_STATUS } from '@/utils/ethicsGate'
import { filterProjectApplicantDepartments } from '@/utils/projectDepartment'
import { usePermissionStore } from '@/store/permission'

const router = useRouter()
const userStore = useUserStore()
const permStore = usePermissionStore()
const normalizedUserRole = computed(() => String(userStore.userRole || '').trim().toLowerCase())
const isResearcher = computed(() => normalizedUserRole.value === 'researcher')
const dictStore = useDictStore()
const projectDepartmentOptions = computed(() => filterProjectApplicantDepartments(dictStore.deptList))
const projectTypeOptions = ref([])
const viewMode = ref('card')
const isReviewOnlyManager = computed(() => normalizedUserRole.value === 'research_manager')
const canCreateEntry = computed(() => !isReviewOnlyManager.value && permStore.canCreateProject)
const canSubmitLifecycleEntry = computed(() => permStore.canSubmitProjectLifecycle)
const canSubmitReportEntry = computed(() => permStore.canSubmitProjectReport)
const canAccessFundEntry = computed(() => permStore.canAccessFundPage(normalizedUserRole.value, 'overview'))

const filterForm = reactive({
  keyword: '',
  status: '',
  department: '',
  type: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 12,
  total: 0
})

const projectList = ref([])
const loading = ref(false)
const analysisDialogVisible = ref(false)
const projectStats = reactive({
  total: 0,
  draft: 0,
  applying: 0,
  pending: 0,
  ethics_pending: 0,
  processing: 0,
  midterm: 0,
  finishing: 0,
  suspended: 0,
  completed: 0,
  terminated: 0,
  archived: 0
})

const statusPieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 10 },
  series: [
    {
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '40%'],
      data: [
        { name: '申报中', value: projectStats.applying + projectStats.pending + projectStats.ethics_pending },
        { name: '进行中', value: projectStats.processing + projectStats.midterm + projectStats.finishing },
        { name: '已结题', value: projectStats.completed },
        { name: '已归档', value: projectStats.archived },
        { name: '已终止', value: projectStats.terminated }
      ]
    }
  ]
}))

const lifecycleBarOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  xAxis: {
    type: 'category',
    data: ['申报', '执行', '结题', '归档']
  },
  yAxis: { type: 'value' },
  series: [
    {
      name: '项目数量',
      type: 'bar',
      data: [
        projectStats.applying + projectStats.pending + projectStats.ethics_pending,
        projectStats.processing + projectStats.midterm + projectStats.finishing + projectStats.suspended,
        projectStats.completed + projectStats.terminated,
        projectStats.archived
      ],
      itemStyle: { color: '#2c80ff' },
      barWidth: 34
    }
  ]
}))

// 获取项目列表
const fetchProjects = async () => {
  loading.value = true
  try {
    const response = await getProjectList({
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...filterForm
    })

    if (response.code === 200) {
      projectList.value = response.data.list
      pagination.total = response.data.total
      pagination.page = response.data.page
      pagination.pageSize = response.data.pageSize
    }
  } catch (error) {
    console.error('获取项目列表失败:', error)
    ElMessage.error('获取项目列表失败')
  } finally {
    loading.value = false
  }
}

const fetchProjectStats = async () => {
  try {
    const response = await getProjectStatistics({
      keyword: filterForm.keyword,
      status: filterForm.status,
      department: filterForm.department,
      type: filterForm.type
    })
    if (response.code === 200 && response.data) {
      Object.assign(projectStats, response.data)
    }
  } catch (error) {
    console.error('获取项目统计失败:', error)
  }
}

const refreshCurrentData = async () => {
  await Promise.all([fetchProjects(), fetchProjectStats()])
}

const loadProjectTypeOptions = async () => {
  try {
    const response = await getProjectTypes()
    projectTypeOptions.value = ensureOptionList(response?.data, DEFAULT_PROJECT_TYPE_OPTIONS)
  } catch (error) {
    projectTypeOptions.value = ensureOptionList([], DEFAULT_PROJECT_TYPE_OPTIONS)
    console.error('加载项目类型失败:', error)
  }
}

// 页面加载时获取数据
onMounted(async () => {
  await Promise.all([
    refreshCurrentData(),
    dictStore.loadDeptList(true),
    loadProjectTypeOptions()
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
    archived: 'info',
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

const getProgressColor = (progress) => {
  if (progress >= 80) return '#67c23a'
  if (progress >= 50) return '#2c80ff'
  if (progress >= 30) return '#e6a23c'
  return '#909399'
}

const handleSearch = () => {
  pagination.page = 1
  refreshCurrentData()
}

const handleReset = () => {
  Object.assign(filterForm, { keyword: '', status: '', department: '', type: '' })
  pagination.page = 1
  refreshCurrentData()
}

const handleAdd = () => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/apply`)
}

const getLevelText = (level) => {
  const map = {
    national: '国家级',
    provincial: '省级',
    municipal: '市级',
    hospital: '院级'
  }
  return map[level] || level || ''
}

const handleExport = async () => {
  try {
    const params = {
      keyword: filterForm.keyword || undefined,
      status: filterForm.status || undefined,
      department: filterForm.department || undefined,
      type: filterForm.type || undefined
    }
    const res = await exportProjectList(params)
    const rows = (res.data || []).map(row => ({
      '项目编号': row.code,
      '项目名称': row.name,
      '项目类型': getTypeText(row.type),
      '项目级别': getLevelText(row.level),
      '项目来源': row.source || '',
      '所属科室': row.department,
      '项目负责人': row.leader,
      '联系电话': row.phone || '',
      '电子邮箱': row.email || '',
      '立项时间': row.startDate || '',
      '项目周期': row.startDate && row.endDate ? `${row.startDate} ~ ${row.endDate}` : '',
      '总预算(万元)': row.budget,
      '项目状态': getProjectStatusDisplayText(row.status, row.statusLabel),
      '进度': row.progress != null ? `${row.progress}%` : ''
    }))
    const ws = XLSX.utils.json_to_sheet(rows)
    ws['!cols'] = [
      { wch: 16 }, { wch: 24 }, { wch: 12 }, { wch: 12 },
      { wch: 16 }, { wch: 14 }, { wch: 12 }, { wch: 16 },
      { wch: 24 }, { wch: 14 }, { wch: 22 }, { wch: 14 },
      { wch: 14 }, { wch: 10 }
    ]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '项目列表')
    XLSX.writeFile(wb, `项目列表_${new Date().toISOString().slice(0, 10)}.xlsx`)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

const handleOpenAnalysis = async () => {
  await fetchProjectStats()
  analysisDialogVisible.value = true
}

const handleView = (project) => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/detail/${project.id}`)
}

const handleEdit = (project) => {
  const basePath = userStore.homeRoute
  if (project.status === 'processing') {
    router.push(`${basePath}/project/change/${project.id}`)
    return
  }
  router.push(`${basePath}/project/apply?id=${project.id}`)
}

const handleReport = (project) => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/report-review?projectId=${project.id}`)
}

const handleCommand = (command, project) => {
  if (isReviewOnlyManager.value) {
    ElMessage.warning('当前角色仅可查看项目')
    return
  }

  if (command === 'archive' && !canArchiveProjectRow(project)) {
    ElMessage.warning('当前角色无权归档项目')
    return
  }

  if (command === 'achievementRegister' && !canRegisterAchievementRow(project)) {
    ElMessage.warning('当前角色无权登记成果')
    return
  }

  const basePath = userStore.homeRoute
  const actions = {
    edit: () => handleEdit(project),
    report: () => handleReport(project),
    fund: () => router.push(`${basePath}/fund/overview`),
    midterm: () => router.push(`${basePath}/project/midterm/${project.id}`),
    finish: () => router.push(`${basePath}/project/finish/${project.id}`),
    achievementRegister: () => handleAchievementRegister(project),
    archive: () => handleArchive(project),
    delete: () => handleDelete(project)
  }
  actions[command]?.()
}

const handleAchievementRegister = (project) => {
  if (!canRegisterAchievementRow(project)) {
    ElMessage.warning('当前角色无权登记成果')
    return
  }

  const basePath = userStore.homeRoute
  router.push({
    path: `${basePath}/achievement/register`,
    query: {
      projectId: project.id,
      projectName: project.name || project.projectName || '',
      projectCode: project.code || project.projectCode || '',
      department: project.department || '',
      leader: project.leader || ''
    }
  })
}

const handleArchive = async (project) => {
  if (!canArchiveProjectRow(project)) {
    ElMessage.warning('当前角色无权归档项目')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确认归档项目"${project.name}"？`,
      '提示',
      {
        confirmButtonText: '确认归档',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const response = await archiveProject(project.id)
    if (response.code === 200) {
      ElMessage.success('项目归档成功')
      refreshCurrentData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('项目归档失败')
    }
  }
}

const handleDelete = async (project) => {
  try {
    await ElMessageBox.confirm(
      `确认删除项目"${project.name}"？删除后不可恢复。`,
      '警告',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    const response = await deleteProject(project.id)
    if (response.code === 200) {
      ElMessage.success('项目删除成功')
      refreshCurrentData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.page = 1
  refreshCurrentData()
}

const handlePageChange = (page) => {
  pagination.page = page
  refreshCurrentData()
}

const canEditProjectRow = (project) => (
  permStore.canCreateProject && ['draft', 'processing'].includes(project?.status)
)

const canDeleteProjectRow = (project) => (
  permStore.canManageProject && project?.status === 'terminated'
)

const canArchiveProjectRow = (project) => (
  permStore.canArchiveProject && project?.status === 'completed'
)

const canRegisterAchievementRow = (project) => (
  permStore.canCreateAchievement && project?.status === 'completed'
)

const hasProjectActions = (project) => {
  if (isReviewOnlyManager.value) {
    return false
  }
  if (project?.status === 'draft') {
    return canEditProjectRow(project)
  }
  if (project?.status === 'completed') {
    return isResearcher.value
      ? canRegisterAchievementRow(project)
      : canArchiveProjectRow(project)
  }
  if (project?.status === 'terminated') {
    return canDeleteProjectRow(project)
  }

  return canEditProjectRow(project)
    || (FUND_ALLOWED_PROJECT_STATUS.has(project?.status) && (
      canSubmitReportEntry.value || canAccessFundEntry.value || canSubmitLifecycleEntry.value
    ))
    || canDeleteProjectRow(project)
}
</script>

<style scoped>
.project-list-container {
  padding: 0;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-form .el-form-item {
  margin-bottom: 0;
  margin-right: 16px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.action-left {
  display: flex;
  gap: 12px;
}

.statistics-row {
  margin-bottom: 16px;
}

.statistics-card {
  background: #fff;
  border-radius: 12px;
  padding: 14px 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-left: 4px solid #2c80ff;
}

.statistics-card.applying {
  border-left-color: #e6a23c;
}

.statistics-card.processing {
  border-left-color: #2c80ff;
}

.statistics-card.completed {
  border-left-color: #67c23a;
}

.statistics-card.archived {
  border-left-color: #909399;
}

.statistics-card.terminated {
  border-left-color: #f56c6c;
}

.statistics-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.1;
  color: #1a3a5f;
}

.statistics-label {
  margin-top: 6px;
  font-size: 12px;
  color: #606266;
}

.project-cards {
  margin-bottom: 20px;
}

.project-cards .el-col {
  margin-bottom: 20px;
}

.project-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
  height: 100%;
}

.project-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.project-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a3a5f;
  margin-bottom: 16px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 42px;
}

.project-info {
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .el-icon {
  color: #909399;
  font-size: 14px;
}

.project-progress {
  margin-bottom: 16px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.table-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
}

@media (max-width: 768px) {
  .filter-form {
    flex-direction: column;
  }

  .filter-form .el-form-item {
    width: 100%;
    margin-right: 0;
  }

  .filter-form .el-input,
  .filter-form .el-select {
    width: 100% !important;
  }

  .action-bar {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .action-left {
    width: 100%;
  }

  .action-left .el-button {
    flex: 1;
  }

  .statistics-row .el-col {
    margin-bottom: 12px;
  }
}
</style>
