<template>
  <div class="dashboard-todo">
    <!-- 页面标题和操作栏 -->
    <el-card class="header-card" shadow="never">
      <div class="header-content">
        <div class="title-section">
          <h2 class="page-title">待办事项</h2>
          <el-tag :type="getStatType(statistics.total)" size="large">
            共 {{ statistics.total }} 项待办
          </el-tag>
        </div>
        <div class="action-section">
          <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
          <el-button type="primary" :icon="Checked" @click="handleBatchComplete">
            批量完成
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card high-priority" @click="handleFilterByPriority('high')">
          <div class="stat-icon">
            <el-icon><Warning /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.high }}</div>
            <div class="stat-label">高优先级</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card medium-priority" @click="handleFilterByPriority('medium')">
          <div class="stat-icon">
            <el-icon><InfoFilled /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.medium }}</div>
            <div class="stat-label">中优先级</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card low-priority" @click="handleFilterByPriority('low')">
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.low }}</div>
            <div class="stat-label">低优先级</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card overdue" @click="handleFilterByStatus('overdue')">
          <div class="stat-icon">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.overdue }}</div>
            <div class="stat-label">已逾期</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选和搜索 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="类型">
          <el-select v-model="filters.type" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="全部类型" value="" />
            <el-option label="项目审核" value="review" />
            <el-option label="经费报销" value="fund" />
            <el-option label="项目变更" value="change" />
            <el-option label="成果审核" value="achievement" />
            <el-option label="伦理审查" value="ethics" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="filters.priority" placeholder="全部优先级" clearable style="width: 150px">
            <el-option label="全部优先级" value="" />
            <el-option label="高" value="high" />
            <el-option label="中" value="medium" />
            <el-option label="低" value="low" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="全部状态" value="" />
            <el-option label="待处理" value="pending" />
            <el-option label="处理中" value="processing" />
            <el-option label="已逾期" value="overdue" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索待办事项"
            :prefix-icon="Search"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 待办列表 -->
    <el-card class="list-card" shadow="never">
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="todoList"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="优先级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)" size="small">
              {{ getPriorityLabel(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)" effect="plain" size="small">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="待办事项" min-width="300">
          <template #default="{ row }">
            <div class="todo-title" @click="handleViewDetail(row)">
              <el-icon v-if="row.status === 'overdue'" color="#f56c6c" style="margin-right: 8px">
                <Clock />
              </el-icon>
              <span class="title-text">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="来源" width="120">
          <template #default="{ row }">
            <div class="source-info">
              <el-icon><User /></el-icon>
              <span>{{ row.source }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="截止时间" width="180">
          <template #default="{ row }">
            <div :class="['deadline', { 'overdue': row.status === 'overdue' }]">
              <el-icon><Calendar /></el-icon>
              <span>{{ row.deadline }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="180">
          <template #default="{ row }">
            {{ row.time }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="View" @click="handleViewDetail(row)">
              查看
            </el-button>
            <el-button type="success" link :icon="Checked" @click="handleProcess(row)">
              处理
            </el-button>
            <el-button type="danger" link :icon="Delete" @click="handleIgnore(row)">
              忽略
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 待办详情弹窗 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="待办详情"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-descriptions v-if="currentTodo" :column="2" border>
        <el-descriptions-item label="待办标题" :span="2">
          {{ currentTodo.title }}
        </el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeColor(currentTodo.type)" size="small">
            {{ getTypeLabel(currentTodo.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="getPriorityType(currentTodo.priority)" size="small">
            {{ getPriorityLabel(currentTodo.priority) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentTodo.status)" size="small">
            {{ getStatusLabel(currentTodo.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="来源">
          {{ currentTodo.source }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">
          {{ currentTodo.time }}
        </el-descriptions-item>
        <el-descriptions-item label="截止时间">
          <span :class="{ 'text-danger': currentTodo.status === 'overdue' }">
            {{ currentTodo.deadline }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="详细说明" :span="2">
          {{ currentTodo.description || '暂无详细说明' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="danger" @click="handleIgnoreFromDetail">忽略</el-button>
        <el-button type="primary" @click="handleProcessFromDetail">去处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh, Checked, Warning, InfoFilled, CircleCheck, Clock,
  Search, View, Delete, User, Calendar
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import {
  getTodoList,
  getTodoStatistics,
  processTodo,
  ignoreTodo,
  batchCompleteTodos
} from '@/api/dashboard'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const selectedTodos = ref([])
const tableRef = ref(null)
const detailDialogVisible = ref(false)
const currentTodo = ref(null)

// 筛选条件
const filters = reactive({
  type: '',
  priority: '',
  status: '',
  keyword: ''
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 统计数据
const statistics = reactive({
  total: 0,
  high: 0,
  medium: 0,
  low: 0,
  overdue: 0
})

// 待办列表
const todoList = ref([])

// 获取待办列表
const fetchTodoList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...filters
    }
    const res = await getTodoList(params)
    if (res.data) {
      todoList.value = res.data.list || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取待办列表失败:', error)
    // 使用默认数据
    todoList.value = getDefaultTodoList()
    pagination.total = todoList.value.length
  } finally {
    loading.value = false
  }
}

// 获取待办统计
const fetchTodoStatistics = async () => {
  try {
    const res = await getTodoStatistics()
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (error) {
    console.error('获取待办统计失败:', error)
    // 使用默认数据
    Object.assign(statistics, {
      total: 10,
      high: 4,
      medium: 4,
      low: 2,
      overdue: 2
    })
  }
}

// 默认待办数据
const getDefaultTodoList = () => [
  { id: 1, title: '审核"心血管疾病早期预警研究"立项申请', type: 'review', source: '张三', time: '2024-01-15 10:30', deadline: '2024-01-18 18:00', priority: 'high', status: 'pending', description: '该项目申请国家自然科学基金，需要审核项目可行性和预算合理性' },
  { id: 2, title: '处理"神经退行性疾病研究"经费报销申请', type: 'fund', source: '李四', time: '2024-01-15 09:20', deadline: '2024-01-20 18:00', priority: 'medium', status: 'pending', description: '设备采购费用报销，金额12.5万元' },
  { id: 3, title: '审批"肿瘤免疫治疗"项目变更申请', type: 'change', source: '王五', time: '2024-01-14 16:45', deadline: '2024-01-17 18:00', priority: 'high', status: 'processing', description: '项目负责人变更申请，原负责人调离' },
  { id: 4, title: '查看"儿童哮喘防治"中期检查报告', type: 'review', source: '赵六', time: '2024-01-14 14:20', deadline: '2024-01-22 18:00', priority: 'medium', status: 'pending', description: '项目中期检查报告已提交，需要审核进度和成果' },
  { id: 5, title: '审核论文成果"基于深度学习的医学影像诊断"登记申请', type: 'achievement', source: '钱七', time: '2024-01-13 11:30', deadline: '2024-01-25 18:00', priority: 'low', status: 'pending', description: 'SCI论文成果登记，影响因子8.5' },
  { id: 6, title: '审查"新型抗癌药物临床试验"伦理申请', type: 'ethics', source: '孙八', time: '2024-01-12 15:40', deadline: '2024-01-16 18:00', priority: 'high', status: 'overdue', description: '涉及人体临床试验，需要伦理委员会审查' },
  { id: 7, title: '处理"糖尿病并发症研究"设备采购报销', type: 'fund', source: '周九', time: '2024-01-12 10:15', deadline: '2024-01-19 18:00', priority: 'medium', status: 'pending', description: '实验设备采购报销，金额8.2万元' },
  { id: 8, title: '审核"老年痴呆症早期干预"项目结题报告', type: 'review', source: '吴十', time: '2024-01-11 09:30', deadline: '2024-01-14 18:00', priority: 'high', status: 'overdue', description: '项目结题报告审核，需要验收成果' },
  { id: 9, title: '审批"心脏病康复治疗"项目经费预算调整', type: 'change', source: '郑十一', time: '2024-01-10 16:20', deadline: '2024-01-21 18:00', priority: 'medium', status: 'pending', description: '经费预算调整申请，设备费转材料费5万元' },
  { id: 10, title: '审核专利成果"智能医疗监护系统"登记', type: 'achievement', source: '王十二', time: '2024-01-10 14:50', deadline: '2024-01-23 18:00', priority: 'low', status: 'pending', description: '发明专利成果登记，已获授权' }
]

// 获取优先级类型
const getPriorityType = (priority) => {
  const types = { high: 'danger', medium: 'warning', low: 'info' }
  return types[priority] || 'info'
}

// 获取优先级标签
const getPriorityLabel = (priority) => {
  const labels = { high: '高', medium: '中', low: '低' }
  return labels[priority] || '未知'
}

// 获取类型颜色
const getTypeColor = (type) => {
  const colors = { review: 'primary', fund: 'success', change: 'warning', achievement: 'danger', ethics: 'info' }
  return colors[type] || ''
}

// 获取类型标签
const getTypeLabel = (type) => {
  const labels = { review: '项目审核', fund: '经费报销', change: '项目变更', achievement: '成果审核', ethics: '伦理审查' }
  return labels[type] || '其他'
}

// 获取状态类型
const getStatusType = (status) => {
  const types = { pending: 'warning', processing: 'primary', overdue: 'danger', completed: 'success' }
  return types[status] || 'info'
}

// 获取状态标签
const getStatusLabel = (status) => {
  const labels = { pending: '待处理', processing: '处理中', overdue: '已逾期', completed: '已完成' }
  return labels[status] || '未知'
}

// 获取统计类型
const getStatType = (total) => {
  if (total > 20) return 'danger'
  if (total > 10) return 'warning'
  return 'success'
}

// 按优先级筛选
const handleFilterByPriority = (priority) => {
  filters.priority = priority
  filters.status = ''
  pagination.page = 1
  fetchTodoList()
}

// 按状态筛选
const handleFilterByStatus = (status) => {
  filters.status = status
  filters.priority = ''
  pagination.page = 1
  fetchTodoList()
}

// 刷新
const handleRefresh = async () => {
  await Promise.all([fetchTodoList(), fetchTodoStatistics()])
  ElMessage.success('刷新成功')
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchTodoList()
}

// 重置
const handleReset = () => {
  filters.type = ''
  filters.priority = ''
  filters.status = ''
  filters.keyword = ''
  pagination.page = 1
  fetchTodoList()
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedTodos.value = selection
}

// 批量完成
const handleBatchComplete = async () => {
  if (selectedTodos.value.length === 0) {
    ElMessage.warning('请先选择要完成的待办事项')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要完成选中的 ${selectedTodos.value.length} 项待办吗？`,
      '批量完成',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    const ids = selectedTodos.value.map(item => item.id)
    await batchCompleteTodos(ids)
    ElMessage.success('批量完成成功')
    selectedTodos.value = []
    tableRef.value?.clearSelection()
    await Promise.all([fetchTodoList(), fetchTodoStatistics()])
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量完成失败:', error)
    }
  }
}

// 查看详情
const handleViewDetail = (row) => {
  currentTodo.value = row
  detailDialogVisible.value = true
}

// 处理
const getTodoBizType = (row) => row?.bizType || row?.type || ''

const openFundTodo = (row) => {
  const bizType = getTodoBizType(row)
  const budgetId = Number(row?.bizId || 0)
  if (bizType === 'budget_review' || bizType === 'budget_adjustment_review') {
    if (userStore.userRole === 'finance_staff') {
      const target = { path: `${userStore.homeRoute}/fund/budget-review` }
      if (budgetId) target.query = { id: String(budgetId) }
      router.push(target)
      return
    }
    router.push(`${userStore.homeRoute}/fund/budget`)
    return
  }
  router.push(`${userStore.homeRoute}/fund/reimbursement-approval`)
}

const handleProcess = (row) => {
  const basePath = userStore.homeRoute
  switch (row.type) {
    case 'review':
      router.push(`${basePath}/project/review`)
      break
    case 'fund':
      openFundTodo(row)
      break
    case 'change':
      router.push(`${basePath}/project/list`)
      break
    case 'achievement':
      router.push(`${basePath}/achievement/list`)
      break
    case 'ethics':
      router.push(`${basePath}/ethics/review`)
      break
    default:
      ElMessage.success(`开始处理: ${row.title}`)
  }
}

// 从详情弹窗处理
const handleProcessFromDetail = () => {
  detailDialogVisible.value = false
  if (currentTodo.value) {
    handleProcess(currentTodo.value)
  }
}

// 忽略
const handleIgnore = async (row) => {
  try {
    await ElMessageBox.confirm('确定要忽略这个待办事项吗？', '忽略待办', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await ignoreTodo(row.id)
    ElMessage.success('已忽略')
    await Promise.all([fetchTodoList(), fetchTodoStatistics()])
  } catch (error) {
    if (error !== 'cancel') {
      console.error('忽略失败:', error)
    }
  }
}

// 从详情弹窗忽略
const handleIgnoreFromDetail = async () => {
  if (currentTodo.value) {
    detailDialogVisible.value = false
    await handleIgnore(currentTodo.value)
  }
}

// 分页变化
const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchTodoList()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchTodoList()
}

onMounted(async () => {
  await Promise.all([fetchTodoList(), fetchTodoStatistics()])
})
</script>

<style scoped>
.dashboard-todo {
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
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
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

.high-priority .stat-icon { background: rgba(245, 108, 108, 0.1); color: #f56c6c; }
.medium-priority .stat-icon { background: rgba(230, 162, 60, 0.1); color: #e6a23c; }
.low-priority .stat-icon { background: rgba(103, 194, 58, 0.1); color: #67c23a; }
.overdue .stat-icon { background: rgba(144, 147, 153, 0.1); color: #909399; }

.stat-content { flex: 1; }

.stat-value {
  font-size: 28px;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 4px;
}

.high-priority .stat-value { color: #f56c6c; }
.medium-priority .stat-value { color: #e6a23c; }
.low-priority .stat-value { color: #67c23a; }
.overdue .stat-value { color: #909399; }

.stat-label { font-size: 14px; color: #909399; }

.filter-card { margin-bottom: 20px; }
.filter-form { margin: 0; }
.filter-form :deep(.el-form-item) { margin-bottom: 0; }

.list-card { margin-bottom: 20px; }

.todo-title {
  display: flex;
  align-items: center;
  font-weight: 500;
  cursor: pointer;
}

.todo-title .title-text {
  color: #303133;
  transition: color 0.3s;
}

.todo-title:hover .title-text {
  color: #409eff;
}

.source-info {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.deadline {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.deadline.overdue {
  color: #f56c6c;
  font-weight: 500;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.text-danger {
  color: #f56c6c;
  font-weight: 500;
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

  .stat-row .el-col { margin-bottom: 16px; }

  .filter-form {
    display: flex;
    flex-direction: column;
  }

  .filter-form :deep(.el-form-item) {
    margin-bottom: 12px;
    width: 100%;
  }

  .filter-form :deep(.el-select),
  .filter-form :deep(.el-input) {
    width: 100% !important;
  }
}
</style>
