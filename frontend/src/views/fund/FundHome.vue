<template>
  <div class="fund-home-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>经费管理</h2>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item>首页</el-breadcrumb-item>
        <el-breadcrumb-item>经费管理</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 快捷入口 -->
    <el-row :gutter="16" class="quick-actions">
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="navigateTo('overview')">
          <div class="action-content">
            <div class="action-icon" style="background: #ecf5ff; color: #409eff">
              <el-icon :size="32"><DataAnalysis /></el-icon>
            </div>
            <div class="action-info">
              <div class="action-title">经费概览</div>
              <div class="action-desc">查看经费整体情况</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="navigateTo('budget')">
          <div class="action-content">
            <div class="action-icon" style="background: #f0f9ff; color: #67c23a">
              <el-icon :size="32"><Wallet /></el-icon>
            </div>
            <div class="action-info">
              <div class="action-title">预算管理</div>
              <div class="action-desc">编制和管理项目预算</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="navigateTo('arrival')">
          <div class="action-content">
            <div class="action-icon" style="background: #fdf6ec; color: #e6a23c">
              <el-icon :size="32"><Money /></el-icon>
            </div>
            <div class="action-info">
              <div class="action-title">到账登记</div>
              <div class="action-desc">登记经费到账情况</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="navigateTo('reimbursement')">
          <div class="action-content">
            <div class="action-icon" style="background: #fef0f0; color: #f56c6c">
              <el-icon :size="32"><Coin /></el-icon>
            </div>
            <div class="action-info">
              <div class="action-title">支出报销</div>
              <div class="action-desc">申请和审核报销</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="quick-actions">
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="navigateTo('warning')">
          <div class="action-content">
            <div class="action-icon" style="background: #fef0f0; color: #f56c6c">
              <el-icon :size="32"><Warning /></el-icon>
            </div>
            <div class="action-info">
              <div class="action-title">预算预警</div>
              <div class="action-desc">查看预算控制预警</div>
              <el-badge v-if="warningCount > 0" :value="warningCount" class="warning-badge" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="action-card" @click="navigateTo('statistics')">
          <div class="action-content">
            <div class="action-icon" style="background: #f4f4f5; color: #909399">
              <el-icon :size="32"><TrendCharts /></el-icon>
            </div>
            <div class="action-info">
              <div class="action-title">经费统计</div>
              <div class="action-desc">统计分析经费数据</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 概览统计 -->
    <el-row :gutter="16" class="overview-section">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #ecf5ff; color: #409eff">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatMoney(overview.totalBudget) }}</div>
              <div class="stat-label">预算总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f0f9ff; color: #67c23a">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatMoney(overview.totalArrival) }}</div>
              <div class="stat-label">到账总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fdf6ec; color: #e6a23c">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatMoney(overview.totalExpense) }}</div>
              <div class="stat-label">支出总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f4f4f5; color: #909399">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatMoney(overview.totalBalance) }}</div>
              <div class="stat-label">余额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待办事项 -->
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" class="todo-card">
          <template #header>
            <div class="card-header">
              <span>待办事项</span>
              <el-link type="primary" @click="navigateTo('reimbursement')">查看全部</el-link>
            </div>
          </template>
          <el-empty v-if="todoList.length === 0" description="暂无待办事项" :image-size="100" />
          <div v-else class="todo-list">
            <div
              v-for="item in todoList"
              :key="item.id"
              class="todo-item"
              @click="handleTodoClick(item)"
            >
              <div class="todo-icon">
                <el-icon :color="getTodoIconColor(item.bizType || item.type)">
                  <component :is="getTodoIcon(item.bizType || item.type)" />
                </el-icon>
              </div>
              <div class="todo-content">
                <div class="todo-title">{{ item.title }}</div>
                <div class="todo-desc">{{ item.description }}</div>
              </div>
              <div class="todo-time">{{ item.time }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never" class="notice-card">
          <template #header>
            <div class="card-header">
              <span>预警通知</span>
              <el-link type="primary" @click="navigateTo('warning')">查看全部</el-link>
            </div>
          </template>
          <el-empty v-if="warningList.length === 0" description="暂无预警" :image-size="100" />
          <div v-else class="warning-list">
            <div
              v-for="item in warningList"
              :key="item.id"
              class="warning-item"
              @click="handleWarningClick(item)"
            >
              <div class="warning-icon">
                <el-icon :color="getWarningColor(item.level)">
                  <Warning />
                </el-icon>
              </div>
              <div class="warning-content">
                <div class="warning-title">{{ item.projectName }}</div>
                <div class="warning-desc">{{ item.message }}</div>
              </div>
              <el-tag :type="getWarningTagType(item.level)" size="small">
                {{ getWarningLevelText(item.level) }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近报销 -->
    <el-card shadow="never" class="recent-card">
      <template #header>
        <div class="card-header">
          <span>最近报销</span>
          <el-link type="primary" @click="navigateTo('reimbursement')">查看全部</el-link>
        </div>
      </template>
      <el-table :data="recentReimbursements" stripe style="width: 100%">
        <el-table-column prop="code" label="报销编号" width="150" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="amount" label="报销金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyDate" label="申请日期" width="110" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewReimbursement(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useFundStore } from '@/store/fund'
import { useUserStore } from '@/store/user'
import { getProjectFundStatistics } from '@/api/fund'
import {
  DataAnalysis,
  Wallet,
  Money,
  Coin,
  Warning,
  TrendCharts,
  Document,
  Clock
} from '@element-plus/icons-vue'

const router = useRouter()
const fundStore = useFundStore()
const userStore = useUserStore()

// 数据
const warningCount = ref(0)

// 概览数据
const overview = reactive({
  totalBudget: 0,
  totalArrival: 0,
  totalExpense: 0,
  totalBalance: 0
})

// 待办列表
const todoList = ref([])

// 预警列表
const warningList = ref([])

// 最近报销
const recentReimbursements = ref([])

// 方法
const fetchOverview = async () => {
  try {
    // 优先从经费概览API获取
    const response = await fundStore.fetchOverview()
    if (response.code === 200 && response.data) {
      Object.assign(overview, response.data)
      return
    }
  } catch (error) {
    console.error('获取经费概览失败，尝试从项目数据汇总:', error)
  }

  // 降级：从项目列表汇总经费数据
  try {
    const projectRes = await getProjectFundStatistics()
    if (projectRes.code === 200) {
      const projects = Array.isArray(projectRes.data) ? projectRes.data : (projectRes.data?.list || projectRes.data || [])
      let totalBudget = 0, totalArrival = 0, totalExpense = 0
      projects.forEach(p => {
        totalBudget += Number(p.approvedBudget || p.budget || 0)
        totalArrival += Number(p.received || 0)
        totalExpense += Number(p.spent || 0)
      })
      overview.totalBudget = totalBudget
      overview.totalArrival = totalArrival
      overview.totalExpense = totalExpense
      overview.totalBalance = totalBudget - totalExpense
    }
  } catch (err) {
    console.error('从项目数据汇总经费失败:', err)
  }
}

const fetchTodoList = async () => {
  try {
    // 模拟数据
    todoList.value = [
      {
        id: 1,
        type: 'reimbursement',
        title: '报销申请待审核',
        description: '张医生提交的报销申请待审核',
        time: '2小时前'
      },
      {
        id: 2,
        type: 'budget',
        title: '预算调整待审批',
        description: '项目A的预算调整申请待审批',
        time: '5小时前'
      },
      {
        id: 3,
        type: 'arrival',
        title: '到账登记待确认',
        description: '项目B的经费到账待确认',
        time: '1天前'
      }
    ]
  } catch (error) {
    console.error('获取待办列表失败:', error)
  }
}

const fetchWarningList = async () => {
  try {
    const response = await fundStore.fetchWarningList({ pageSize: 5 })
    if (response.code === 200) {
      warningList.value = response.data.list || []
      warningCount.value = response.data.statistics?.pending || 0
    }
  } catch (error) {
    console.error('获取预警列表失败:', error)
  }
}

const fetchRecentReimbursements = async () => {
  try {
    const response = await fundStore.fetchReimbursementList({ pageSize: 5 })
    if (response.code === 200) {
      recentReimbursements.value = response.data.list || []
    }
  } catch (error) {
    console.error('获取最近报销失败:', error)
  }
}

const navigateTo = (page) => {
  const role = userStore.userInfo?.role || 'researcher'
  const rolePrefix = role === 'admin' ? 'admin' :
                     role === 'research_manager' ? 'research-manager' :
                     role === 'finance_staff' ? 'finance' :
                     role === 'department_head' ? 'department' : 'researcher'

  const routeMap = {
    overview: `/${rolePrefix}/fund/overview`,
    budget: `/${rolePrefix}/fund/budget`,
    'budget-review': `/${rolePrefix}/fund/budget-review`,
    arrival: `/${rolePrefix}/fund/arrival`,
    reimbursement: role === 'researcher' ? `/${rolePrefix}/fund/reimbursement-apply` : `/${rolePrefix}/fund/reimbursement-approval`,
    warning: `/${rolePrefix}/fund/warning`,
    statistics: `/${rolePrefix}/fund/statistics`
  }

  if (routeMap[page]) {
    router.push(routeMap[page])
  } else {
    ElMessage.warning('页面不存在')
  }
}

const handleTodoClick = (item) => {
  // 根据待办类型跳转到对应页面
  const bizType = item?.bizType || item?.type
  const budgetId = Number(item?.bizId || 0)
  if (bizType === 'budget_review' || bizType === 'budget_adjustment_review') {
    const role = userStore.userInfo?.role || 'researcher'
    const rolePrefix = role === 'admin' ? 'admin' :
                       role === 'research_manager' ? 'research-manager' :
                       role === 'finance_staff' ? 'finance' :
                       role === 'department_head' ? 'department' : 'researcher'
    if (role === 'finance_staff') {
      const target = { path: `/${rolePrefix}/fund/budget-review` }
      if (budgetId) target.query = { id: String(budgetId) }
      router.push(target)
      return
    }
    navigateTo('budget')
    return
  }

  const typeRouteMap = {
    reimbursement: 'reimbursement',
    reimbursement_review: 'reimbursement',
    budget: 'budget',
    arrival: 'arrival'
  }

  if (typeRouteMap[bizType] || item?.type === 'fund') {
    navigateTo(typeRouteMap[bizType] || 'reimbursement')
  } else {
    ElMessage.info(`处理待办: ${item.title}`)
  }
}

const handleWarningClick = (item) => {
  navigateTo('warning')
}

const handleViewReimbursement = (row) => {
  // 跳转到报销详情页面
  const role = userStore.userInfo?.role || 'researcher'
  const rolePrefix = role === 'admin' ? 'admin' :
                     role === 'research_manager' ? 'research-manager' :
                     role === 'finance_staff' ? 'finance' :
                     role === 'department_head' ? 'department' : 'researcher'

  if (role === 'researcher') {
    router.push(`/${rolePrefix}/fund/reimbursement-apply`)
  } else {
    router.push(`/${rolePrefix}/fund/reimbursement-approval`)
  }
}

const getTodoIcon = (type) => {
  const iconMap = {
    reimbursement: Document,
    reimbursement_review: Document,
    budget: Wallet,
    budget_review: Wallet,
    budget_adjustment_review: Wallet,
    arrival: Money
  }
  return iconMap[type] || Document
}

const getTodoIconColor = (type) => {
  const colorMap = {
    reimbursement: '#409eff',
    reimbursement_review: '#409eff',
    budget: '#67c23a',
    budget_review: '#67c23a',
    budget_adjustment_review: '#e6a23c',
    arrival: '#e6a23c'
  }
  return colorMap[type] || '#909399'
}

const getWarningColor = (level) => {
  const colorMap = {
    critical: '#f56c6c',
    warning: '#e6a23c',
    info: '#909399'
  }
  return colorMap[level] || '#909399'
}

const getWarningTagType = (level) => {
  const typeMap = {
    critical: 'danger',
    warning: 'warning',
    info: 'info'
  }
  return typeMap[level] || 'info'
}

const getWarningLevelText = (level) => {
  const textMap = {
    critical: '严重',
    warning: '警告',
    info: '提示'
  }
  return textMap[level] || level
}

const getStatusType = (status) => {
  const typeMap = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    paid: 'success'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    draft: '草稿',
    pending: '待审核',
    approved: '已通过',
    rejected: '已驳回',
    paid: '已支付'
  }
  return textMap[status] || status
}

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 生命周期
onMounted(() => {
  fetchOverview()
  fetchTodoList()
  fetchWarningList()
  fetchRecentReimbursements()
})
</script>

<style scoped>
.fund-home-container {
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

.quick-actions {
  margin-bottom: 16px;
}

.action-card {
  cursor: pointer;
  transition: all 0.3s;
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.action-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.action-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.action-info {
  flex: 1;
  position: relative;
}

.action-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 12px;
  color: #909399;
}

.warning-badge {
  position: absolute;
  top: -5px;
  right: 0;
}

.overview-section {
  margin-bottom: 16px;
}

.stat-card {
  margin-bottom: 16px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-right: 12px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.todo-card,
.notice-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.todo-list,
.warning-list {
  max-height: 300px;
  overflow-y: auto;
}

.todo-item,
.warning-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.3s;
}

.todo-item:hover,
.warning-item:hover {
  background-color: #f5f7fa;
}

.todo-item:last-child,
.warning-item:last-child {
  border-bottom: none;
}

.todo-icon,
.warning-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-right: 12px;
}

.todo-content,
.warning-content {
  flex: 1;
}

.todo-title,
.warning-title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
}

.todo-desc,
.warning-desc {
  font-size: 12px;
  color: #909399;
}

.todo-time {
  font-size: 12px;
  color: #c0c4cc;
}

.recent-card {
  margin-bottom: 20px;
}

.amount-text {
  color: #e6a23c;
  font-weight: 500;
}
</style>
