<template>
  <div class="reimbursement-apply">
    <!-- 搜索筛选 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="报销单号">
          <el-input
            v-model="searchForm.code"
            placeholder="请输入报销单号"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入项目名称"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="支出类别">
          <el-select v-model="searchForm.category" placeholder="全部类别" clearable style="width: 130px">
            <el-option
              v-for="item in categoryOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="草稿" value="draft" />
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
          <span>我的报销申请</span>
          <el-button v-if="canSubmitFundEntry" type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增报销
          </el-button>
        </div>
      </template>

      <el-table
        :data="reimbursementList"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="code" label="报销单号" width="140" />
        <el-table-column prop="projectName" label="所属项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="category" label="支出类别" width="110">
          <template #default="{ row }">
            {{ getCategoryLabel(row.category) }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="报销金额(万元)" width="130" align="right">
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
        <el-table-column prop="approver" label="审批人" width="100" />
        <el-table-column prop="approveTime" label="审批时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status === 'draft' && canSubmitFundEntry"
              type="primary"
              link
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'draft' && canSubmitFundEntry"
              type="success"
              link
              size="small"
              @click="handleSubmit(row)"
            >
              提交
            </el-button>
            <el-button
              v-if="row.status === 'rejected' && canSubmitFundEntry"
              type="warning"
              link
              size="small"
              @click="handleResubmit(row)"
            >
              重新提交
            </el-button>
            <el-button
              v-if="row.status === 'draft' && canSubmitFundEntry"
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              删除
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="reimbursementForm"
        :rules="formRules"
        :disabled="dialogMode === 'view'"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属项目" prop="projectId">
              <el-select
                v-model="reimbursementForm.projectId"
                placeholder="请选择项目"
                filterable
                style="width: 100%"
                @change="handleProjectChange"
              >
                <el-option
                  v-for="item in projectOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="支出类别" prop="category">
              <el-select v-model="reimbursementForm.category" placeholder="请选择" style="width: 100%">
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 预算信息提示 -->
        <el-alert
          v-if="budgetInfo.show"
          :title="budgetInfo.title"
          :type="budgetInfo.type"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        >
          <template #default>
            <div>预算总额: {{ formatAmount(budgetInfo.total) }} 万元</div>
            <div>已使用: {{ formatAmount(budgetInfo.used) }} 万元</div>
            <div>剩余可用: {{ formatAmount(budgetInfo.available) }} 万元</div>
          </template>
        </el-alert>

        <el-divider content-position="left">报销明细</el-divider>

        <el-table :data="reimbursementForm.items" border style="width: 100%; margin-bottom: 20px">
          <el-table-column prop="description" label="费用说明" min-width="180">
            <template #default="{ row }">
              <el-input
                v-if="dialogMode !== 'view' && canSubmitFundEntry"
                v-model="row.description"
                placeholder="请输入费用说明"
              />
              <span v-else>{{ row.description }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额(万元)" width="140">
            <template #default="{ row }">
              <el-input-number
                v-if="dialogMode !== 'view' && canSubmitFundEntry"
                v-model="row.amount"
                :min="0"
                :precision="2"
                :controls="false"
                style="width: 100%"
              />
              <span v-else>{{ formatAmount(row.amount) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="invoiceNo" label="发票号" width="150">
            <template #default="{ row }">
              <el-input
                v-if="dialogMode !== 'view' && canSubmitFundEntry"
                v-model="row.invoiceNo"
                placeholder="发票号码"
              />
              <span v-else>{{ row.invoiceNo || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="invoiceDate" label="发票日期" width="150">
            <template #default="{ row }">
              <el-date-picker
                v-if="dialogMode !== 'view' && canSubmitFundEntry"
                v-model="row.invoiceDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
              <span v-else>{{ row.invoiceDate || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70" align="center" v-if="dialogMode !== 'view' && canSubmitFundEntry">
            <template #default="{ $index }">
              <el-button type="danger" link @click="removeItem($index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-button
          v-if="dialogMode !== 'view' && canSubmitFundEntry"
          type="primary"
          plain
          @click="addItem"
          style="margin-bottom: 20px"
        >
          <el-icon><Plus /></el-icon> 添加明细
        </el-button>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="报销总额">
              <el-input :value="formatAmount(totalAmount) + ' 万元'" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="收款账户" prop="bankAccount">
              <el-input v-model="reimbursementForm.bankAccount" placeholder="请输入收款账户" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开户银行" prop="bankName">
              <el-input v-model="reimbursementForm.bankName" placeholder="请输入开户银行" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="报销事由" prop="reason">
          <el-input
            v-model="reimbursementForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请详细说明报销事由"
          />
        </el-form-item>

        <el-form-item label="附件" prop="attachments">
          <el-upload
            v-if="dialogMode !== 'view' && canSubmitFundEntry"
            action="#"
            :auto-upload="false"
            :file-list="reimbursementForm.attachments"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            multiple
            list-type="picture-card"
            accept=".jpg,.jpeg,.png,.pdf"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">上传发票、收据等凭证，支持jpg/png/pdf格式</div>
            </template>
          </el-upload>
          <div v-else class="attachment-list">
            <div v-for="file in reimbursementForm.attachments" :key="file.name" class="attachment-item">
              <el-icon><Document /></el-icon>
              <span>{{ file.name }}</span>
            </div>
          </div>
        </el-form-item>

        <!-- 审批信息（查看模式） -->
        <template v-if="dialogMode === 'view' && reimbursementForm.status !== 'draft'">
          <el-divider content-position="left">审批信息</el-divider>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="审批状态">
              <el-tag :type="getStatusType(reimbursementForm.status)">
                {{ getStatusText(reimbursementForm.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="审批人">
              {{ reimbursementForm.approver || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="审批时间">
              {{ reimbursementForm.approveTime || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="审批意见">
              {{ reimbursementForm.approveRemark || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </template>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <template v-if="dialogMode !== 'view' && canSubmitFundEntry">
            <el-button type="info" @click="handleSaveDraft">保存草稿</el-button>
            <el-button type="primary" @click="handleFormSubmit">提交审批</el-button>
          </template>
        </span>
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
  Plus,
  Delete,
  Document
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import {
  getReimbursementList,
  getReimbursementDetail,
  createReimbursement,
  updateReimbursement,
  deleteReimbursement,
  submitReimbursement,
  getProjectFundStatistics,
  getExpenseCategories
} from '@/api/fund'
import {
  DEFAULT_EXPENSE_CATEGORY_OPTIONS,
  getExpenseCategoryLabel,
  normalizeExpenseCategoryOptions
} from '@/utils/businessDict'

const userStore = useUserStore()
const permStore = usePermissionStore()
const canSubmitFundEntry = computed(() => permStore.canSubmitReimbursement)

// 搜索表单
const searchForm = ref({
  code: '',
  keyword: '',
  category: '',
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

// 对话框
const dialogVisible = ref(false)
const dialogMode = ref('add')
const dialogTitle = computed(() => {
  const titles = { add: '新增报销申请', edit: '编辑报销申请', view: '报销详情' }
  return titles[dialogMode.value]
})

// 表单
const formRef = ref(null)
const reimbursementForm = ref({
  projectId: '',
  category: '',
  items: [],
  bankAccount: '',
  bankName: '',
  reason: '',
  attachments: [],
  status: 'draft',
  approver: '',
  approveTime: '',
  approveRemark: ''
})

const formRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  category: [{ required: true, message: '请选择支出类别', trigger: 'change' }],
  reason: [{ required: true, message: '请输入报销事由', trigger: 'blur' }]
}

// 预算信息
const budgetInfo = ref({
  show: false,
  title: '',
  type: 'info',
  total: 0,
  used: 0,
  available: 0
})

// 选项数据
const categoryOptions = ref(normalizeExpenseCategoryOptions(DEFAULT_EXPENSE_CATEGORY_OPTIONS))

const projectOptions = ref([])

const fetchProjects = async () => {
  try {
    const response = await getProjectFundStatistics()
    if (response.code === 200) {
      const list = Array.isArray(response.data) ? response.data : (response.data?.list || response.data || [])
      projectOptions.value = list
        .filter(p => p && p.id && p.status !== 'archived' && p.status !== 'terminated')
        .map(p => ({ id: String(p.id), name: p.name || p.projectName || '未命名项目' }))
    }
  } catch (error) {
    console.error('获取项目列表失败:', error)
  }
}

// 报销列表
const reimbursementList = ref([
  {
    id: '1',
    code: 'BX202401001',
    projectId: '1',
    projectName: '心血管疾病早期诊断标志物研究',
    category: 'equipment',
    amount: 15800,
    applyTime: '2024-01-15 14:30',
    status: 'pending',
    approver: '',
    approveTime: ''
  },
  {
    id: '2',
    code: 'BX202401002',
    projectId: '2',
    projectName: '肿瘤免疫治疗新靶点研究',
    category: 'material',
    amount: 8500,
    applyTime: '2024-01-15 11:20',
    status: 'approved',
    approver: '科研管理员',
    approveTime: '2024-01-16 09:30'
  },
  {
    id: '3',
    code: 'BX202401003',
    projectId: '3',
    projectName: '神经退行性疾病机制研究',
    category: 'travel',
    amount: 3200,
    applyTime: '2024-01-14 16:45',
    status: 'paid',
    approver: '科研管理员',
    approveTime: '2024-01-15 10:00'
  },
  {
    id: '4',
    code: 'BX202401004',
    projectId: '4',
    projectName: '骨质疏松症防治研究',
    category: 'test',
    amount: 12000,
    applyTime: '2024-01-14 10:00',
    status: 'rejected',
    approver: '科研管理员',
    approveTime: '2024-01-15 14:20'
  },
  {
    id: '5',
    code: 'BX202401005',
    projectId: '1',
    projectName: '心血管疾病早期诊断标志物研究',
    category: 'conference',
    amount: 5000,
    applyTime: '2024-01-13 09:00',
    status: 'draft',
    approver: '',
    approveTime: ''
  }
])

// 计算属性
const totalAmount = computed(() => {
  return reimbursementForm.value.items.reduce((sum, item) => sum + (item.amount || 0), 0)
})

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
    draft: 'info',
    pending: 'warning',
    reviewing: 'warning',
    approved: 'success',
    rejected: 'danger',
    paid: 'success'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    draft: '草稿',
    pending: '待审核',
    reviewing: '复审中',
    approved: '已通过',
    rejected: '已驳回',
    paid: '已支付'
  }
  return texts[status] || '未知'
}

// 搜索
const handleSearch = () => {
  pagination.value.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.value = {
    code: '',
    keyword: '',
    category: '',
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
      keyword: searchForm.value.keyword,
      category: searchForm.value.category,
      status: searchForm.value.status,
      startDate: searchForm.value.dateRange?.[0] || '',
      endDate: searchForm.value.dateRange?.[1] || '',
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    if (response.code === 200) {
      reimbursementList.value = response.data.list || []
      pagination.value.total = response.data.total || 0
    }
  } catch (error) {
    console.error('获取报销列表失败:', error)
    pagination.value.total = reimbursementList.value.length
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

// 新增
const handleAdd = () => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权新增报销')
    return
  }
  dialogMode.value = 'add'
  reimbursementForm.value = {
    projectId: '',
    category: '',
    items: [{ description: '', amount: null, invoiceNo: '', invoiceDate: '' }],
    bankAccount: '',
    bankName: '',
    reason: '',
    attachments: [],
    status: 'draft'
  }
  budgetInfo.value.show = false
  dialogVisible.value = true
}

// 查看
const handleView = (row) => {
  dialogMode.value = 'view'
  reimbursementForm.value = {
    ...row,
    items: [
      { description: '实验试剂采购', amount: row.amount * 0.6, invoiceNo: 'FP20240115001', invoiceDate: '2024-01-10' },
      { description: '耗材采购', amount: row.amount * 0.4, invoiceNo: 'FP20240115002', invoiceDate: '2024-01-12' }
    ],
    attachments: []
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  if (!canSubmitFundEntry.value || row?.status !== 'draft') {
    ElMessage.warning('当前角色无权编辑报销')
    return
  }
  dialogMode.value = 'edit'
  reimbursementForm.value = {
    ...row,
    items: [{ description: '费用说明', amount: row.amount, invoiceNo: '', invoiceDate: '' }],
    attachments: []
  }
  dialogVisible.value = true
}

// 提交
const handleSubmit = (row) => {
  if (!canSubmitFundEntry.value || row?.status !== 'draft') {
    ElMessage.warning('当前角色无权提交报销')
    return
  }
  ElMessageBox.confirm('确定要提交该报销申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      const response = await submitReimbursement(row.id)
      if (response.code === 200) {
        ElMessage.success('提交成功')
        loadData()
      }
    } catch (error) {
      console.error('提交失败:', error)
      ElMessage.error('提交失败')
    }
  }).catch(() => {})
}

// 重新提交
const handleResubmit = (row) => {
  if (!canSubmitFundEntry.value || row?.status !== 'rejected') {
    ElMessage.warning('当前角色无权重新提交报销')
    return
  }
  dialogMode.value = 'edit'
  reimbursementForm.value = {
    ...row,
    items: [{ description: '费用说明', amount: row.amount, invoiceNo: '', invoiceDate: '' }],
    attachments: []
  }
  dialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  if (!canSubmitFundEntry.value || row?.status !== 'draft') {
    ElMessage.warning('当前角色无权删除报销')
    return
  }
  ElMessageBox.confirm('确定要删除该报销申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await deleteReimbursement(row.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 项目变更
const handleProjectChange = (projectId) => {
  // 加载项目预算信息
  if (projectId && reimbursementForm.value.category) {
    loadBudgetInfo(projectId, reimbursementForm.value.category)
  }
}

// 加载预算信息
const loadBudgetInfo = (projectId, category) => {
  // 模拟预算数据
  budgetInfo.value = {
    show: true,
    title: `${getCategoryLabel(category)}预算使用情况`,
    type: 'info',
    total: 500000,
    used: 350000,
    available: 150000
  }
}

// 添加明细
const addItem = () => {
  reimbursementForm.value.items.push({
    description: '',
    amount: null,
    invoiceNo: '',
    invoiceDate: ''
  })
}

// 删除明细
const removeItem = (index) => {
  if (reimbursementForm.value.items.length > 1) {
    reimbursementForm.value.items.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一项明细')
  }
}

// 文件处理
const handleFileChange = (file, fileList) => {
  reimbursementForm.value.attachments = fileList
}

const handleFileRemove = (file, fileList) => {
  reimbursementForm.value.attachments = fileList
}

// 保存草稿
const handleSaveDraft = async () => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权保存报销')
    return
  }
  try {
    const data = {
      ...reimbursementForm.value,
      amount: totalAmount.value,
      status: 'draft'
    }
    if (reimbursementForm.value.id) {
      await updateReimbursement(reimbursementForm.value.id, data)
    } else {
      await createReimbursement(data)
    }
    ElMessage.success('草稿保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存草稿失败:', error)
    ElMessage.error('保存失败')
  }
}

// 提交表单
const handleFormSubmit = async () => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权提交报销')
    return
  }
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (reimbursementForm.value.items.length === 0) {
        ElMessage.warning('请添加报销明细')
        return
      }
      if (totalAmount.value <= 0) {
        ElMessage.warning('报销金额必须大于0')
        return
      }

      try {
        const data = {
          ...reimbursementForm.value,
          amount: totalAmount.value
        }
        if (dialogMode.value === 'add') {
          const response = await createReimbursement(data)
          if (response.code === 200 && response.data?.id) {
            await submitReimbursement(response.data.id)
          }
        } else {
          await updateReimbursement(reimbursementForm.value.id, data)
          await submitReimbursement(reimbursementForm.value.id)
        }
        ElMessage.success('提交成功，等待审批')
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      }
    }
  })
}

onMounted(() => {
  fetchProjects()
  loadExpenseCategoryOptions()
  loadData()
})
</script>

<style scoped>
.reimbursement-apply {
  padding: 20px;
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

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.money {
  font-weight: 600;
  color: #409EFF;
}

.attachment-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  color: #409EFF;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
