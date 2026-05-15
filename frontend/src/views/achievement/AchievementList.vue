<template>
  <div class="achievement-list-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h2>成果管理</h2>
        <p class="subtitle">统一管理论文、专利、著作、获奖及成果转化</p>
      </div>
      <div class="header-right">
        <el-button v-if="canCreateEntry" type="primary" :icon="Plus" @click="handleAdd">登记成果</el-button>
        <el-button :icon="Download" @click="handleExport">导出数据</el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="16">
        <el-col :span="4">
          <div
            class="stat-card"
            :class="{ 'stat-card--active': activeStatType === '' }"
            @click="handleStatCardClick('')"
          >
            <div class="stat-icon" style="background: rgba(64, 158, 255, 0.1);">
              <el-icon :size="24" color="#409EFF"><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ achievementStore.totalCount }}</div>
              <div class="stat-label">成果总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="4">
          <div
            class="stat-card"
            :class="{ 'stat-card--active': activeStatType === 'paper' }"
            @click="handleStatCardClick('paper')"
          >
            <div class="stat-icon" style="background: rgba(103, 194, 58, 0.1);">
              <el-icon :size="24" color="#67C23A"><Reading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ achievementStore.paperCount }}</div>
              <div class="stat-label">论文</div>
            </div>
          </div>
        </el-col>
        <el-col :span="4">
          <div
            class="stat-card"
            :class="{ 'stat-card--active': activeStatType === 'patent' }"
            @click="handleStatCardClick('patent')"
          >
            <div class="stat-icon" style="background: rgba(230, 162, 60, 0.1);">
              <el-icon :size="24" color="#E6A23C"><Medal /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ achievementStore.patentCount }}</div>
              <div class="stat-label">专利</div>
            </div>
          </div>
        </el-col>
        <el-col :span="4">
          <div
            class="stat-card"
            :class="{ 'stat-card--active': activeStatType === 'book' }"
            @click="handleStatCardClick('book')"
          >
            <div class="stat-icon" style="background: rgba(245, 108, 108, 0.1);">
              <el-icon :size="24" color="#F56C6C"><Notebook /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ achievementStore.bookCount }}</div>
              <div class="stat-label">著作</div>
            </div>
          </div>
        </el-col>
        <el-col :span="4">
          <div
            class="stat-card"
            :class="{ 'stat-card--active': activeStatType === 'award' }"
            @click="handleStatCardClick('award')"
          >
            <div class="stat-icon" style="background: rgba(144, 147, 153, 0.1);">
              <el-icon :size="24" color="#909399"><Trophy /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ achievementStore.awardCount }}</div>
              <div class="stat-label">获奖</div>
            </div>
          </div>
        </el-col>
        <el-col :span="4">
          <div
            class="stat-card"
            :class="{ 'stat-card--active': activeStatType === 'transformation' }"
            @click="handleStatCardClick('transformation')"
          >
            <div class="stat-icon" style="background: rgba(103, 58, 183, 0.1);">
              <el-icon :size="24" color="#673AB7"><TrendCharts /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ achievementStore.transformationCount }}</div>
              <div class="stat-label">成果转化</div>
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
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option label="草稿" value="draft" />
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="已归档" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="filters.department" placeholder="全部科室" clearable @change="handleSearch">
            <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleDateChange"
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

    <!-- 成果列表 -->
    <el-card class="list-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>成果列表</span>
          <div class="header-actions">
            <el-radio-group v-model="viewMode" size="small">
              <el-radio-button value="table">
                <el-icon><List /></el-icon>
              </el-radio-button>
              <el-radio-button value="card">
                <el-icon><Grid /></el-icon>
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <!-- 表格视图 -->
      <el-table
        v-if="viewMode === 'table'"
        v-loading="achievementStore.loading"
        :data="achievementStore.achievementList"
        stripe
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="成果名称" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="第一作者" width="120" />
        <el-table-column prop="department" label="所属科室" width="120" />
        <el-table-column prop="publishDate" label="发表/授权日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="handleEdit(row)" v-if="canEditRow(row)">编辑</el-button>
            <el-button link type="success" size="small" @click="handleSubmit(row)" v-if="canSubmitRow(row)">提交</el-button>
            <el-button link type="warning" size="small" @click="handleReview(row)" v-if="canReviewRow(row)">审核</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)" v-if="canDeleteRow(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 卡片视图 -->
      <div v-else class="card-view">
        <el-row :gutter="16" v-loading="achievementStore.loading">
          <el-col :span="8" v-for="item in achievementStore.achievementList" :key="item.id">
            <div class="achievement-card" @click="handleView(item)">
              <div class="card-header-section">
                <el-tag :type="getTypeTagType(item.type)" size="small">{{ getTypeLabel(item.type) }}</el-tag>
                <el-tag :type="getStatusTagType(item.status)" size="small">{{ getStatusLabel(item.status) }}</el-tag>
              </div>
              <h3 class="card-title">{{ item.title }}</h3>
              <div class="card-info">
                <div class="info-item">
                  <el-icon><User /></el-icon>
                  <span>{{ item.author }}</span>
                </div>
                <div class="info-item">
                  <el-icon><OfficeBuilding /></el-icon>
                  <span>{{ item.department }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ item.publishDate }}</span>
                </div>
              </div>
              <div class="card-actions">
                <el-button link type="primary" size="small" @click.stop="handleEdit(item)" v-if="canEditRow(item)">编辑</el-button>
                <el-button link type="success" size="small" @click.stop="handleSubmit(item)" v-if="canSubmitRow(item)">提交</el-button>
                <el-button link type="warning" size="small" @click.stop="handleReview(item)" v-if="canReviewRow(item)">审核</el-button>
                <el-button link type="danger" size="small" @click.stop="handleDelete(item)" v-if="canDeleteRow(item)">删除</el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="achievementStore.pagination.page"
          v-model:page-size="achievementStore.pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="achievementStore.pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAchievementStore } from '@/store/achievement'
import { useDictStore } from '@/store/dict'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { usePermissionStore } from '@/store/permission'
import { exportAchievementList } from '@/api/achievement'
import {
  Plus,
  Download,
  Search,
  Refresh,
  Document,
  Reading,
  Medal,
  Notebook,
  Trophy,
  TrendCharts,
  List,
  Grid,
  User,
  OfficeBuilding,
  Calendar
} from '@element-plus/icons-vue'

const router = useRouter()
const achievementStore = useAchievementStore()
const dictStore = useDictStore()
const userStore = useUserStore()
const permStore = usePermissionStore()
const deptOptions = computed(() => dictStore.deptList)
const basePath = computed(() => userStore.homeRoute)
const canCreateEntry = computed(() => permStore.canCreateAchievement)

// 视图模式
const viewMode = ref('table')

// 当前选中的统计卡片类型（空字符串表示"成果总数"/全部）
const activeStatType = ref('')

// 筛选条件
const filters = reactive({
  type: '',
  status: '',
  department: '',
  keyword: ''
})

// 日期范围
const dateRange = ref([])

// 页面加载
onMounted(async () => {
  dictStore.loadDeptList()
  await achievementStore.fetchStatistics()
  await achievementStore.fetchAchievementList()
})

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

// 获取类型标签类型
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

// 获取状态标签
const getStatusLabel = (status) => {
  const statusMap = {
    draft: '草稿',
    pending: '待审核',
    approved: '已通过',
    rejected: '已驳回',
    archived: '已归档'
  }
  return statusMap[status] || status
}

// 获取状态标签类型
const getStatusTagType = (status) => {
  const statusMap = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    archived: ''
  }
  return statusMap[status] || ''
}

// 统计卡片点击事件
const handleStatCardClick = async (type) => {
  // 如果点击的是已选中的卡片，则取消选中（回到全部）
  if (activeStatType.value === type && type !== '') {
    activeStatType.value = ''
    filters.type = ''
  } else {
    activeStatType.value = type
    filters.type = type
  }
  // 同步筛选条件到 store 并重新加载列表
  achievementStore.setFilters({ ...filters, type: activeStatType.value === '' ? '' : activeStatType.value })
  achievementStore.setPagination({ page: 1 })
  await achievementStore.fetchAchievementList()
}

// 日期范围变化
const handleDateChange = (value) => {
  if (value) {
    filters.startDate = value[0]
    filters.endDate = value[1]
  } else {
    filters.startDate = ''
    filters.endDate = ''
  }
  handleSearch()
}

// 搜索
const handleSearch = async () => {
  // 搜索时同步卡片选中状态与筛选条件中的类型
  activeStatType.value = filters.type || ''
  achievementStore.setFilters(filters)
  achievementStore.setPagination({ page: 1 })
  await achievementStore.fetchAchievementList()
}

// 重置
const handleReset = async () => {
  Object.assign(filters, {
    type: '',
    status: '',
    department: '',
    keyword: ''
  })
  dateRange.value = []
  activeStatType.value = ''
  achievementStore.resetFilters()
  achievementStore.resetPagination()
  await achievementStore.fetchAchievementList()
}

// 分页大小变化
const handleSizeChange = async () => {
  await achievementStore.fetchAchievementList()
}

// 页码变化
const handlePageChange = async () => {
  await achievementStore.fetchAchievementList()
}

// 新增成果
const handleAdd = () => {
  router.push(`${basePath.value}/achievement/register`)
}

// 查看详情
const handleView = (row) => {
  router.push(`${basePath.value}/achievement/detail/${row.id}`)
}

// 编辑成果
const handleEdit = (row) => {
  router.push(`${basePath.value}/achievement/edit/${row.id}`)
}

// 提交成果
const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确认提交该成果进行审核？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await achievementStore.submitAchievementForReview(row.id)
    ElMessage.success('提交成功')
    await achievementStore.fetchAchievementList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '提交失败')
    }
  }
}

// 审核成果
const handleReview = (row) => {
  router.push(`${basePath.value}/achievement/review/${row.id}`)
}

// 删除成果
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该成果？删除后无法恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await achievementStore.removeAchievement(row.id)
    ElMessage.success('删除成功')
    await achievementStore.fetchAchievementList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 导出数据
const handleExport = async () => {
  try {
    const params = { ...filters }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const blob = await exportAchievementList(params)
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `成果列表_${new Date().toISOString().slice(0, 10)}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败，请重试')
  }
}

const canEditRow = (row) => row?.status === 'draft' && permStore.canManageAchievement
const canSubmitRow = (row) => row?.status === 'draft' && permStore.canManageAchievement
const canReviewRow = (row) => row?.canReview === true
const canDeleteRow = (row) => row?.status === 'draft' && permStore.canManageAchievement
</script>

<style scoped>
.achievement-list-container {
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
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
  user-select: none;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.stat-card:active {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px 0 rgba(0, 0, 0, 0.12);
}

.stat-card--active {
  border-color: #409EFF;
  background: rgba(64, 158, 255, 0.05);
  box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.25);
}

.stat-card--active:hover {
  box-shadow: 0 4px 16px 0 rgba(64, 158, 255, 0.3);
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

.card-view {
  min-height: 400px;
}

.achievement-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.achievement-card:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.card-header-section {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-info {
  margin-bottom: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.info-item .el-icon {
  margin-right: 8px;
  color: #909399;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #ebeef5;
  padding-top: 12px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>

