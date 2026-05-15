<template>
  <div class="reimbursement-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>支出报销管理</h2>
      <el-button v-if="canSubmitFundEntry" type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建报销申请
      </el-button>
    </div>

    <!-- 搜索筛选区 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="项目名称/申请人"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="项目">
          <el-select
            v-model="searchForm.projectId"
            placeholder="请选择项目"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="project in projectList"
              :key="project.id"
              :label="project.name"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="草稿" value="draft" />
            <el-option label="待审核" value="pending" />
            <el-option label="复审中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="已支付" value="paid" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleExport" :loading="exporting">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #ecf5ff; color: #409eff">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">报销总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fef0f0; color: #f56c6c">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pending }}</div>
              <div class="stat-label">待审核</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f0f9ff; color: #67c23a">
              <el-icon><Select /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.approved }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fdf6ec; color: #e6a23c">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatMoney(statistics.totalAmount) }}</div>
              <div class="stat-label">报销总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 报销列表 -->
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="reimbursementList"
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="code" label="报销编号" width="150" />
        <el-table-column prop="projectName" label="所属项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="department" label="科室" width="120" />
        <el-table-column prop="category" label="支出类别" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ getCategoryLabel(row.categoryLabel || row.category) }}</el-tag>
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status === 'draft' && canSubmitFundEntry"
              link
              type="primary"
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'draft' && canSubmitFundEntry"
              link
              type="success"
              size="small"
              @click="handleSubmit(row)"
            >
              提交
            </el-button>
            <el-button
              v-if="canApproveRow(row)"
              link
              type="warning"
              size="small"
              @click="handleReview(row)"
            >
              审核
            </el-button>
            <el-button
              v-else-if="canPayRow(row)"
              link
              type="warning"
              size="small"
              @click="handlePay(row)"
            >              支付确认
            </el-button>
            <el-button
              v-if="row.status === 'draft' && canSubmitFundEntry"
              link
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              删除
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

    <!-- 新建/编辑报销对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="900px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属项目" prop="projectId">
              <el-select
                v-model="formData.projectId"
                placeholder="请选择项目"
                filterable
                style="width: 100%"
                @change="handleProjectChange"
              >
                <el-option
                  v-for="project in projectList"
                  :key="project.id"
                  :label="project.name"
                  :value="project.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支出类别" prop="category">
              <el-select
                v-model="formData.category"
                placeholder="请选择支出类别"
                style="width: 100%"
              >
                <el-option
                  v-for="cat in expenseCategories"
                  :key="cat.value"
                  :label="cat.label"
                  :value="cat.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报销金额" prop="amount">
              <el-input-number
                v-model="formData.amount"
                :min="0"
                :precision="2"
                :controls="false"
                style="width: 100%"
                placeholder="请输入报销金额"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支出日期" prop="expenseDate">
              <el-date-picker
                v-model="formData.expenseDate"
                type="date"
                placeholder="请选择支出日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="报销事由" prop="reason">
          <el-input
            v-model="formData.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入报销事由"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="附件上传">
          <el-upload
            v-model:file-list="formData.attachments"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemoveFile"
            :before-upload="beforeUpload"
            multiple
            :limit="5"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              上传附件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传PDF、图片等文件，单个文件不超过10MB，最多5个文件
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <!-- 预算信息提示 -->
        <el-alert
          v-if="budgetInfo.show"
          :title="`项目预算余额：¥${formatMoney(budgetInfo.balance)} | 本次报销：¥${formatMoney(formData.amount)} | 报销后余额：¥${formatMoney(budgetInfo.afterBalance)}`"
          :type="budgetInfo.afterBalance < 0 ? 'error' : 'info'"
          :closable="false"
          style="margin-bottom: 20px"
        />
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="报销详情"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="报销编号">
          {{ currentDetail.code }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="所属项目">
          {{ currentDetail.projectName }}
        </el-descriptions-item>
        <el-descriptions-item label="申请人">
          {{ currentDetail.applicant }}
        </el-descriptions-item>
        <el-descriptions-item label="科室">
          {{ currentDetail.department }}
        </el-descriptions-item>
        <el-descriptions-item label="支出类别">
          {{ getCategoryLabel(currentDetail.categoryLabel || currentDetail.category) }}
        </el-descriptions-item>
        <el-descriptions-item label="报销金额">
          <span class="amount-text">¥{{ formatMoney(currentDetail.amount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="支出日期">
          {{ currentDetail.expenseDate }}
        </el-descriptions-item>
        <el-descriptions-item label="申请日期">
          {{ currentDetail.applyDate }}
        </el-descriptions-item>
        <el-descriptions-item label="审核日期" v-if="currentDetail.reviewDate">
          {{ currentDetail.reviewDate }}
        </el-descriptions-item>
        <el-descriptions-item label="报销事由" :span="2">
          {{ currentDetail.reason }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2" v-if="currentDetail.remark">
          {{ currentDetail.remark }}
        </el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2" v-if="currentDetail.reviewComment">
          {{ currentDetail.reviewComment }}
        </el-descriptions-item>
        <el-descriptions-item label="附件" :span="2" v-if="currentDetail.attachments && currentDetail.attachments.length">
          <div v-for="file in currentDetail.attachments" :key="file.id" class="attachment-item">
            <el-link type="primary" :href="file.url" target="_blank">
              {{ file.name }}
            </el-link>
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog
      v-model="reviewVisible"
      title="报销审核"
      width="600px"
    >
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.result">
            <el-radio value="approved">通过</el-radio>
            <el-radio value="rejected">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入审核意见"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReviewSubmit" :loading="reviewing">
          提交审核
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useFundStore } from '@/store/fund'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import {
  deleteReimbursement,
  updateReimbursement,
  getProjectFundStatistics,
  getExpenseCategories,
  exportReimbursement
} from '@/api/fund'
import {
  DEFAULT_EXPENSE_CATEGORY_OPTIONS,
  getExpenseCategoryLabel,
  normalizeExpenseCategory,
  normalizeExpenseCategoryOptions
} from '@/utils/businessDict'
import {
  Plus,
  Search,
  Refresh,
  Document,
  Clock,
  Select,
  Money,
  Upload,
  Download
} from '@element-plus/icons-vue'

const fundStore = useFundStore()
const userStore = useUserStore()
const permStore = usePermissionStore()
const canSubmitFundEntry = computed(() => permStore.canSubmitReimbursement)
const canReviewFundEntry = computed(() => permStore.canReviewFund)
const isDepartmentReviewer = computed(() => userStore.userRole === 'department_head')
const isFinanceReviewer = computed(() => userStore.userRole === 'finance_staff')

// 数据
const loading = ref(false)
const saving = ref(false)
const reviewing = ref(false)
const exporting = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const reviewVisible = ref(false)
const formRef = ref(null)

// 搜索表单
const searchForm = reactive({
  keyword: '',
  projectId: '',
  status: '',
  dateRange: []
})

// 统计数据
const statistics = reactive({
  total: 0,
  pending: 0,
  approved: 0,
  totalAmount: 0
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 报销列表
const reimbursementList = ref([])

// 项目列表
const projectList = ref([])

// 支出类别
const expenseCategories = ref(normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS))

// 表单数据
const formData = reactive({
  id: null,
  projectId: '',
  category: '',
  amount: 0,
  expenseDate: '',
  reason: '',
  attachments: [],
  remark: ''
})

// 预算信息
const budgetInfo = reactive({
  show: false,
  balance: 0,
  afterBalance: 0
})

// 当前详情
const currentDetail = ref({})

// 审核表单
const reviewForm = reactive({
  result: 'approved',
  comment: ''
})

// 表单验证规则
const formRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  category: [{ required: true, message: '请选择支出类别', trigger: 'change' }],
  amount: [{ required: true, message: '请输入报销金额', trigger: 'blur' }],
  expenseDate: [{ required: true, message: '请选择支出日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入报销事由', trigger: 'blur' }]
}

// 计算属性
const dialogTitle = computed(() => {
  return formData.id ? '编辑报销申请' : '新建报销申请'
})

const uploadUrl = computed(() => {
  return '/api/fund/reimbursement/attachment/upload'
})

const uploadHeaders = computed(() => {
  const latestToken = localStorage.getItem('token') || userStore.token
  return {
    Authorization: latestToken ? `Bearer ${latestToken}` : ''
  }
})

const normalizeProjectOption = (project = {}) => {
  const id = project.id != null ? String(project.id) : ''
  const code = project.code || project.projectCode || ''
  const name = project.name || project.projectName || '未命名项目'
  const budget = Number(project.budget || 0)
  const expense = Number(project.expense || 0)
  const balance = Number(project.balance != null ? project.balance : budget - expense)

  return {
    id,
    code,
    name,
    label: code ? `${code} - ${name}` : name,
    budget,
    expense,
    balance,
    status: project.status || ''
  }
}

const selectedProject = computed(() => {
  const projectId = String(formData.projectId || '')
  if (!projectId) {
    return null
  }
  return projectList.value.find(project => String(project.id) === projectId) || null
})

const syncBudgetInfo = () => {
  const project = selectedProject.value
  if (!project) {
    budgetInfo.show = false
    budgetInfo.balance = 0
    budgetInfo.afterBalance = 0
    return
  }

  const amount = Number(formData.amount || 0)
  budgetInfo.show = true
  budgetInfo.balance = Number(project.balance || 0)
  budgetInfo.afterBalance = budgetInfo.balance - amount
}

watch(
  () => [formData.projectId, formData.amount, projectList.value],
  () => {
    syncBudgetInfo()
  },
  { immediate: true, deep: true }
)

const canApproveRow = (row) => {
  if (!canReviewFundEntry.value || !row) {
    return false
  }
  if (isDepartmentReviewer.value) {
    return row.status === 'pending'
  }
  if (isFinanceReviewer.value) {
    return ['pending', 'reviewing'].includes(row.status)
  }
  return false
}

const canPayRow = (row) => {
  return Boolean(canReviewFundEntry.value && isFinanceReviewer.value && row?.status === 'approved')
}

// 方法
const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await fundStore.fetchReimbursementList(params)
    if (response.code === 200) {
      reimbursementList.value = response.data.list || []
      pagination.total = response.data.total || 0

      // 更新统计数据
      statistics.total = response.data.statistics?.total || 0
      statistics.pending = response.data.statistics?.pending || 0
      statistics.approved = response.data.statistics?.approved || 0
      statistics.totalAmount = response.data.statistics?.totalAmount || 0
    }
  } catch (error) {
    ElMessage.error('获取报销列表失败')
  } finally {
    loading.value = false
  }
}

const fetchProjects = async () => {
  try {
    const response = await getProjectFundStatistics()
    if (response.code === 200) {
      const list = Array.isArray(response.data) ? response.data : (response.data?.list || response.data || [])
      projectList.value = list
        .filter(p => p && p.id && p.status !== 'archived' && p.status !== 'terminated')
        .map(normalizeProjectOption)
    }
  } catch (error) {
    console.error('获取项目列表失败:', error)
  }
}

const loadExpenseCategoryOptions = async () => {
  try {
    const response = await getExpenseCategories()
    expenseCategories.value = normalizeExpenseCategoryOptions(response?.data)
  } catch (error) {
    expenseCategories.value = normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS)
    console.error('获取经费支出分类失败:', error)
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchList()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.projectId = ''
  searchForm.status = ''
  searchForm.dateRange = []
  handleSearch()
}

const handleExport = async () => {
  exporting.value = true
  try {
    const params = {}
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.projectId) params.projectId = searchForm.projectId
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      const formatDate = (d) => {
        const date = new Date(d)
        const y = date.getFullYear()
        const m = String(date.getMonth() + 1).padStart(2, '0')
        const day = String(date.getDate()).padStart(2, '0')
        return `${y}-${m}-${day}`
      }
      params.startDate = formatDate(searchForm.dateRange[0])
      params.endDate = formatDate(searchForm.dateRange[1])
    }
    const response = await exportReimbursement(params)
    const blob = new Blob([response], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'reimbursement.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  } finally {
    exporting.value = false
  }
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchList()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchList()
}

const handleCreate = () => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权新建报销')
    return
  }
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权编辑报销')
    return
  }
  Object.assign(formData, {
    id: row.id,
    projectId: row.projectId != null ? String(row.projectId) : '',
    category: normalizeExpenseCategory(row.category, row.category || ''),
    amount: row.amount,
    expenseDate: row.expenseDate,
    reason: row.reason,
    attachments: row.attachments || [],
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

const handleSubmit = async (row) => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权提交报销')
    return
  }
  try {
    await ElMessageBox.confirm('确认提交该报销申请吗？', '提示', {
      type: 'warning'
    })

    await fundStore.submitReimbursementApply(row.id)
    ElMessage.success('提交成功')
    fetchList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败')
    }
  }
}

const handleReview = (row) => {
  if (!canApproveRow(row)) {
    ElMessage.warning('当前角色无权审核报销')
    return
  }
  currentDetail.value = { ...row }
  reviewForm.result = 'approved'
  reviewForm.comment = ''
  reviewVisible.value = true
}

const handlePay = async (row) => {
  if (!canPayRow(row)) {
    ElMessage.warning('当前角色无权确认支付')
    return
  }
  try {
    await ElMessageBox.confirm('确认将该报销标记为已支付吗？', '支付确认', {
      type: 'warning'
    })
    await fundStore.reviewReimbursementApply(row.id, {
      result: 'paid',
      comment: 'payment confirmed'
    })
    ElMessage.success('支付确认成功')
    fetchList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('支付确认失败')
    }
  }
}

const handleDelete = async (row) => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权删除报销')
    return
  }
  try {
    await ElMessageBox.confirm('确认删除该报销申请吗？', '提示', {
      type: 'warning'
    })

    try {
      const response = await deleteReimbursement(row.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        fetchList()
      }
    } catch (err) {
      ElMessage.error('删除失败')
    }
  } catch (error) {
    // 用户取消
  }
}

const handleSave = async () => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权保存报销')
    return
  }
  try {
    await formRef.value.validate()

    saving.value = true
    if (formData.id) {
      await updateReimbursement(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await fundStore.addReimbursement(formData)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    fetchList()
  } catch (error) {
    if (error !== false) {
      console.error('保存失败:', error)
      ElMessage.error('保存失败')
    }
  } finally {
    saving.value = false
  }
}

const handleReviewSubmit = async () => {
  if (!canReviewFundEntry.value) {
    ElMessage.warning('当前角色无权审核报销')
    return
  }
  if (!reviewForm.comment && reviewForm.result === 'rejected') {
    ElMessage.warning('驳回时必须填写审核意见')
    return
  }

  try {
    reviewing.value = true
    await fundStore.reviewReimbursementApply(currentDetail.value.id, reviewForm)
    ElMessage.success('审核成功')
    reviewVisible.value = false
    fetchList()
  } catch (error) {
    ElMessage.error('审核失败')
  } finally {
    reviewing.value = false
  }
}

const handleProjectChange = (projectId) => {
  formData.projectId = projectId != null ? String(projectId) : ''
  syncBudgetInfo()
}

const handleUploadSuccess = (response, file, fileList) => {
  if (response.code === 200) {
    ElMessage.success('上传成功')
  }
}

const handleRemoveFile = (file, fileList) => {
  // 处理文件删除
}

const beforeUpload = (file) => {
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isLt10M) {
    ElMessage.error('文件大小不能超过10MB')
  }
  return isLt10M
}

const resetForm = () => {
  formData.id = null
  formData.projectId = ''
  formData.category = ''
  formData.amount = 0
  formData.expenseDate = ''
  formData.reason = ''
  formData.attachments = []
  formData.remark = ''
  budgetInfo.show = false
  budgetInfo.balance = 0
  budgetInfo.afterBalance = 0
}

const getStatusType = (status) => {
  const typeMap = {
    draft: 'info',
    pending: 'warning',
    reviewing: 'warning',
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
    reviewing: '复审中',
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

const getCategoryLabel = (value) => getExpenseCategoryLabel(value, expenseCategories.value)

// 生命周期
onMounted(() => {
  fetchList()
  fetchProjects()
  loadExpenseCategoryOptions()
})
</script>

<style scoped>
.reimbursement-container {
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

.search-card {
  margin-bottom: 16px;
}

.search-form {
  margin-bottom: -18px;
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

.table-card {
  margin-bottom: 20px;
}

.amount-text {
  color: #e6a23c;
  font-weight: 500;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.attachment-item {
  margin-bottom: 8px;
}

.attachment-item:last-child {
  margin-bottom: 0;
}
</style>
