<template>
  <div class="reimbursement-approval">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card pending" shadow="hover" @click="filterByStatus('pending')">
          <div class="stat-item">
            <el-icon class="stat-icon"><Clock /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pending }}</div>
              <div class="stat-label">待审批</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card approved" shadow="hover" @click="filterByStatus('approved')">
          <div class="stat-item">
            <el-icon class="stat-icon"><CircleCheck /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.approved }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card rejected" shadow="hover" @click="filterByStatus('rejected')">
          <div class="stat-item">
            <el-icon class="stat-icon"><CircleClose /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.rejected }}</div>
              <div class="stat-label">已驳回</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card total" shadow="hover" @click="filterByStatus('')">
          <div class="stat-item">
            <el-icon class="stat-icon"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">总申请数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索筛选 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="报销单号">
          <el-input
            v-model="searchForm.code"
            placeholder="请输入报销单号"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="申请人">
          <el-input
            v-model="searchForm.applicant"
            placeholder="请输入申请人"
            clearable
            style="width: 120px"
          />
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="searchForm.department" placeholder="全部科室" clearable style="width: 130px">
            <el-option
              v-for="item in departmentOptions"
              :key="item.id || item.value || item.code || item.name"
              :label="item.label || item.name || item.code || ''"
              :value="item.value || item.name || item.code || ''"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="待审批" value="pending" />
            <el-option label="复审中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="已支付" value="paid" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>报销审批列表</span>
          <div class="header-actions">
            <el-button
              v-if="canReviewFundEntry"
              type="primary"
              :disabled="selectedRows.length === 0"
              @click="handleBatchApprove"
            >
              <el-icon><Check /></el-icon> 批量通过
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="approvalList"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" :selectable="canSelect" />
        <el-table-column prop="code" label="报销单号" width="140" />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="department" label="科室" width="110" />
        <el-table-column prop="projectName" label="所属项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="category" label="支出类别" width="100">
          <template #default="{ row }">
            {{ getCategoryLabel(row.category) }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额(万元)" width="120" align="right">
          <template #default="{ row }">
            <span class="money">{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <template v-if="canApproveRow(row)">
              <el-button type="success" link size="small" @click="handleApprove(row)">
                通过
              </el-button>
              <el-button type="danger" link size="small" @click="handleReject(row)">
                驳回
              </el-button>
            </template>
            <el-button v-else-if="canPayRow(row)" type="warning" link size="small" @click="handlePay(row)">
              支付确认
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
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

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="报销详情"
      width="850px"
      :close-on-click-modal="false"
    >
      <el-descriptions :column="3" border>
        <el-descriptions-item label="报销单号">{{ currentRow.code }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentRow.applicant }}</el-descriptions-item>
        <el-descriptions-item label="所属科室">{{ currentRow.department }}</el-descriptions-item>
        <el-descriptions-item label="所属项目" :span="3">{{ currentRow.projectName }}</el-descriptions-item>
        <el-descriptions-item label="支出类别">{{ getCategoryLabel(currentRow.category) }}</el-descriptions-item>
        <el-descriptions-item label="报销金额">
          <span class="money">{{ formatAmount(currentRow.amount) }} 万元</span>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentRow.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="报销事由" :span="3">{{ currentRow.reason || '无' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">报销明细</el-divider>
      <el-table :data="currentRow.items || []" border style="width: 100%">
        <el-table-column prop="description" label="费用说明" min-width="180" />
        <el-table-column prop="amount" label="金额(万元)" width="120" align="right">
          <template #default="{ row }">
            {{ formatAmount(row.amount) }}
          </template>
        </el-table-column>
        <el-table-column prop="invoiceNo" label="发票号" width="150" />
        <el-table-column prop="invoiceDate" label="发票日期" width="120" />
      </el-table>

      <el-divider content-position="left">附件凭证</el-divider>
      <div class="attachment-preview" v-if="currentRow.attachments && currentRow.attachments.length > 0">
        <div v-for="(file, index) in currentRow.attachments" :key="index" class="attachment-item">
          <el-image
            v-if="isImage(file.name)"
            :src="file.url"
            :preview-src-list="[file.url]"
            fit="cover"
            style="width: 100px; height: 100px"
          />
          <div v-else class="file-item">
            <el-icon><Document /></el-icon>
            <span>{{ file.name }}</span>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无附件" :image-size="60" />

      <!-- 预算使用情况 -->
      <el-divider content-position="left">预算使用情况</el-divider>
      <el-descriptions :column="4" border>
        <el-descriptions-item label="预算总额">{{ formatAmount(budgetInfo.total) }} 万元</el-descriptions-item>
        <el-descriptions-item label="已使用">{{ formatAmount(budgetInfo.used) }} 万元</el-descriptions-item>
        <el-descriptions-item label="本次报销">{{ formatAmount(currentRow.amount) }} 万元</el-descriptions-item>
        <el-descriptions-item label="剩余可用">
          <span :class="{ 'text-danger': budgetInfo.available < currentRow.amount }">
            {{ formatAmount(budgetInfo.available) }} 万元
          </span>
        </el-descriptions-item>
      </el-descriptions>

      <el-alert
        v-if="budgetInfo.available < currentRow.amount"
        title="预算不足警告"
        type="warning"
        description="本次报销金额超出剩余预算，请谨慎审批"
        show-icon
        :closable="false"
        style="margin-top: 15px"
      />

      <template #footer v-if="canApproveRow(currentRow) || canPayRow(currentRow)">
        <el-button @click="detailDialogVisible = false">取消</el-button>
        <template v-if="canApproveRow(currentRow)">
          <el-button type="danger" @click="handleRejectFromDetail">驳回</el-button>
          <el-button type="primary" @click="handleApproveFromDetail">通过</el-button>
        </template>
        <el-button v-else type="warning" @click="handlePayFromDetail">支付确认</el-button>
      </template>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approveDialogVisible"
      :title="approveDialogTitle"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="approveFormRef" :model="approveForm" :rules="approveRules" label-width="100px">
        <el-form-item label="审批结果">
          <el-tag :type="approveForm.result === 'approved' ? 'success' : 'danger'" size="large">
            {{ approveForm.result === 'approved' ? '通过' : '驳回' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="审批意见" prop="remark" :required="approveForm.result === 'rejected'">
          <el-input
            v-model="approveForm.remark"
            type="textarea"
            :rows="4"
            :placeholder="approveForm.result === 'rejected' ? '请输入驳回原因（必填）' : '请输入审批意见（选填）'"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApprove">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Check,
  Download,
  Clock,
  CircleCheck,
  CircleClose,
  Document
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import { useDictStore } from '@/store/dict'
import {
  getReimbursementList,
  getReimbursementDetail,
  reviewReimbursement,
  batchReviewReimbursements,
  exportFundReport,
  getExpenseCategories
} from '@/api/fund'
import {
  DEFAULT_EXPENSE_CATEGORY_OPTIONS,
  getExpenseCategoryLabel,
  normalizeExpenseCategoryOptions
} from '@/utils/businessDict'

const dictStore = useDictStore()
const userStore = useUserStore()
const permStore = usePermissionStore()
const canApproveReimbursement = computed(() => permStore.fundReimbursementReview)
const canReviewFundEntry = canApproveReimbursement
const isDepartmentReviewer = computed(() => userStore.userRole === 'department_head')
const isFinanceReviewer = computed(() => userStore.userRole === 'finance_staff')

// 统计数据
const statistics = ref({
  pending: 8,
  approved: 45,
  rejected: 5,
  total: 58
})

// 搜索表单
const searchForm = ref({
  code: '',
  applicant: '',
  department: '',
  status: '',
  dateRange: []
})

// 分页
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

// 加载状态
const loading = ref(false)

// 选中项
const selectedRows = ref([])

// 详情对话框
const detailDialogVisible = ref(false)
const currentRow = ref({})

// 预算信息
const budgetInfo = ref({
  total: 500000,
  used: 350000,
  available: 150000
})

// 审批对话框
const approveDialogVisible = ref(false)
const approveDialogTitle = computed(() => {
  return approveForm.value.result === 'approved' ? '确认通过' : '确认驳回'
})
const approveFormRef = ref(null)
const approveForm = ref({
  ids: [],
  result: 'approved',
  remark: ''
})

const approveRules = computed(() => ({
  remark: approveForm.value.result === 'rejected'
    ? [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
    : []
}))

// 选项数据
const departmentOptions = computed(() => dictStore.deptList)

const categoryOptions = ref(normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS))

// 审批列表
const approvalList = ref([
  {
    id: '1',
    code: 'BX202401001',
    applicant: '张三',
    department: '心内科',
    projectName: '心血管疾病早期诊断标志物研究',
    category: 'equipment',
    amount: 15800,
    applyTime: '2024-01-15 14:30',
    status: 'pending',
    reason: '购买实验所需的心电监测设备配件',
    items: [
      { description: '心电监测模块', amount: 10000, invoiceNo: 'FP20240115001', invoiceDate: '2024-01-10' },
      { description: '数据采集卡', amount: 5800, invoiceNo: 'FP20240115002', invoiceDate: '2024-01-12' }
    ],
    attachments: []
  },
  {
    id: '2',
    code: 'BX202401006',
    applicant: '李四',
    department: '肿瘤科',
    projectName: '肿瘤免疫治疗新靶点研究',
    category: 'material',
    amount: 23500,
    applyTime: '2024-01-15 16:20',
    status: 'pending',
    reason: '采购细胞培养相关试剂和耗材'
  },
  {
    id: '3',
    code: 'BX202401007',
    applicant: '王五',
    department: '神经内科',
    projectName: '神经退行性疾病机制研究',
    category: 'test',
    amount: 8900,
    applyTime: '2024-01-15 10:15',
    status: 'pending',
    reason: '样本检测费用'
  },
  {
    id: '4',
    code: 'BX202401002',
    applicant: '李四',
    department: '肿瘤科',
    projectName: '肿瘤免疫治疗新靶点研究',
    category: 'material',
    amount: 8500,
    applyTime: '2024-01-14 11:20',
    status: 'approved',
    reason: '实验试剂采购'
  },
  {
    id: '5',
    code: 'BX202401003',
    applicant: '王五',
    department: '神经内科',
    projectName: '神经退行性疾病机制研究',
    category: 'travel',
    amount: 3200,
    applyTime: '2024-01-13 16:45',
    status: 'approved',
    reason: '参加学术会议差旅费'
  },
  {
    id: '6',
    code: 'BX202401004',
    applicant: '赵六',
    department: '骨科',
    projectName: '骨质疏松症防治研究',
    category: 'test',
    amount: 12000,
    applyTime: '2024-01-12 10:00',
    status: 'rejected',
    reason: '骨密度检测费用'
  }
])

// 方法
const formatAmount = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2 })
}

const getCategoryLabel = (value) => getExpenseCategoryLabel(value, categoryOptions.value)

const loadExpenseCategoryOptions = async () => {
  try {
    const response = await getExpenseCategories()
    categoryOptions.value = normalizeExpenseCategoryOptions(response?.data)
  } catch (error) {
    categoryOptions.value = normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS)
    console.error('获取经费支出分类失败:', error)
  }
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    reviewing: 'warning',
    approved: 'success',
    rejected: 'danger',
    paid: 'success'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  if (status === 'reviewing') return '复审中'
  const texts = {
    pending: '待审批',
    approved: '已通过',
    rejected: '已驳回',
    paid: '已支付'
  }
  return texts[status] || '未知'
}

const isImage = (filename) => {
  const ext = filename.split('.').pop().toLowerCase()
  return ['jpg', 'jpeg', 'png', 'gif', 'bmp'].includes(ext)
}

const canApproveRow = (row) => {
  if (!canApproveReimbursement.value || !row) {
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
  return Boolean(canApproveReimbursement.value && isFinanceReviewer.value && row?.status === 'approved')
}

const canSelect = (row) => {
  return canApproveRow(row)
}

// 按状态筛选
const filterByStatus = (status) => {
  searchForm.value.status = status
  handleSearch()
}

// 搜索
const handleSearch = () => {
  pagination.value.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.value = {
    code: '',
    applicant: '',
    department: '',
    status: '',
    dateRange: []
  }
  handleSearch()
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const response = await getReimbursementList({
      code: searchForm.value.code,
      keyword: searchForm.value.applicant,
      department: searchForm.value.department,
      status: searchForm.value.status,
      startDate: searchForm.value.dateRange?.[0] || '',
      endDate: searchForm.value.dateRange?.[1] || '',
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    if (response.code === 200) {
      approvalList.value = response.data.list || []
      pagination.value.total = response.data.total || 0
      if (response.data.statistics) {
        statistics.value = response.data.statistics
      }
    }
  } catch (error) {
    console.error('获取报销审批列表失败:', error)
    pagination.value.total = approvalList.value.length
  } finally {
    loading.value = false
  }
}

// 分页
const handleSizeChange = (size) => {
  pagination.value.pageSize = size
  loadData()
}

const handlePageChange = (page) => {
  pagination.value.page = page
  loadData()
}

// 选择
const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

// 查看详情
const handleView = async (row) => {
  try {
    const response = await getReimbursementDetail(row.id)
    currentRow.value = response?.data ? { ...row, ...response.data } : { ...row }
  } catch (error) {
    console.error('获取报销详情失败:', error)
    currentRow.value = { ...row }
  }
  if (!currentRow.value.items) {
    currentRow.value.items = [
      { description: '费用明细1', amount: row.amount * 0.6, invoiceNo: 'FP001', invoiceDate: '2024-01-10' },
      { description: '费用明细2', amount: row.amount * 0.4, invoiceNo: 'FP002', invoiceDate: '2024-01-12' }
    ]
  }
  detailDialogVisible.value = true
}

// 通过
const handleApprove = (row) => {
  if (!canApproveRow(row)) {
    ElMessage.warning('当前角色无权审批报销')
    return
  }
  approveForm.value = {
    ids: [row.id],
    result: 'approved',
    remark: ''
  }
  approveDialogVisible.value = true
}

// 驳回
const handleReject = (row) => {
  if (!canApproveRow(row)) {
    ElMessage.warning('当前角色无权审批报销')
    return
  }
  approveForm.value = {
    ids: [row.id],
    result: 'rejected',
    remark: ''
  }
  approveDialogVisible.value = true
}

// 从详情页通过
const handleApproveFromDetail = () => {
  detailDialogVisible.value = false
  handleApprove(currentRow.value)
}

// 从详情页驳回
const handleRejectFromDetail = () => {
  detailDialogVisible.value = false
  handleReject(currentRow.value)
}

const handlePay = (row) => {
  if (!canPayRow(row)) {
    ElMessage.warning('当前角色无权确认支付')
    return
  }

  ElMessageBox.confirm(
    `确认将报销单 ${row.code || ''} 标记为已支付？`,
    '支付确认',
    {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await reviewReimbursement(row.id, {
        result: 'paid',
        comment: 'payment confirmed'
      })
      ElMessage.success('支付确认成功')
      if (detailDialogVisible.value && currentRow.value?.id === row.id) {
        detailDialogVisible.value = false
      }
      loadData()
    } catch (error) {
      console.error('支付确认失败:', error)
      ElMessage.error('支付确认失败')
    }
  }).catch(() => {})
}

const handlePayFromDetail = () => {
  detailDialogVisible.value = false
  handlePay(currentRow.value)
}

// 批量通过
const handleBatchApprove = () => {
  if (!canApproveReimbursement.value) {
    ElMessage.warning('当前角色无权批量审批报销')
    return
  }
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要审批的记录')
    return
  }

  ElMessageBox.confirm(
    `确定要批量通过选中的 ${selectedRows.value.length} 条报销申请吗？`,
    '批量审批',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      const response = await batchReviewReimbursements({
        ids,
        result: 'approved',
        comment: '批量审批通过'
      })
      if (response.code === 200) {
        selectedRows.value = []
        ElMessage.success('批量审批成功')
        loadData()
      }
    } catch (error) {
      console.error('批量审批失败:', error)
      ElMessage.error('批量审批失败')
    }
  }).catch(() => {})
}

// 提交审批
const submitApprove = async () => {
  if (!canApproveReimbursement.value) {
    ElMessage.warning('当前角色无权审批报销')
    return
  }
  if (approveForm.value.result === 'rejected' && !approveForm.value.remark) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    for (const id of approveForm.value.ids) {
      await reviewReimbursement(id, {
        result: approveForm.value.result,
        comment: approveForm.value.remark
      })
    }
    ElMessage.success(approveForm.value.result === 'approved' ? '审批通过' : '已驳回')
    approveDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批操作失败')
  }
}

// 导出
const handleExport = async () => {
  try {
    ElMessage.info('正在导出...')
    await exportFundReport({})
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

onMounted(() => {
  dictStore.loadDeptList()
  loadExpenseCategoryOptions()
  loadData()
})
</script>

<style scoped>
.reimbursement-approval {
  padding: 20px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-3px);
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  font-size: 40px;
  margin-right: 15px;
}

.stat-card.pending .stat-icon {
  color: #E6A23C;
}

.stat-card.approved .stat-icon {
  color: #67C23A;
}

.stat-card.rejected .stat-icon {
  color: #F56C6C;
}

.stat-card.total .stat-icon {
  color: #409EFF;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.search-card {
  margin-bottom: 20px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.table-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.money {
  font-weight: 600;
  color: #409EFF;
}

.text-danger {
  color: #F56C6C;
  font-weight: 600;
}

.attachment-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.attachment-item {
  border: 1px solid #EBEEF5;
  border-radius: 4px;
  overflow: hidden;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 15px 20px;
  color: #409EFF;
}

.file-item .el-icon {
  font-size: 24px;
}
</style>
