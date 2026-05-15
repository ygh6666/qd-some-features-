<template>
  <div class="fund-arrival">
    <!-- 搜索筛选 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="项目名称">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入项目名称/编号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="科室">
          <el-select v-model="searchForm.department" placeholder="全部科室" clearable style="width: 150px">
            <el-option
              v-for="item in departmentOptions"
              :key="item.id || item.value || item.code || item.name"
              :label="item.label || item.name || item.code || ''"
              :value="item.value || item.name || item.code || ''"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="到账状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 130px">
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已退回" value="returned" />
          </el-select>
        </el-form-item>
        <el-form-item label="到账时间">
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

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-value total">{{ formatMoney(statistics.totalAmount) }}</div>
            <div class="stat-label">到账总额(万元)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-value confirmed">{{ formatMoney(statistics.confirmedAmount) }}</div>
            <div class="stat-label">已确认(万元)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-value pending">{{ formatMoney(statistics.pendingAmount) }}</div>
            <div class="stat-label">待确认(万元)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-item">
            <div class="stat-value count">{{ statistics.totalCount }}</div>
            <div class="stat-label">到账笔数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>到账记录</span>
          <div class="header-actions">
            <el-button v-if="canSubmitFundEntry" type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon> 新增到账
            </el-button>
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="arrivalList"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="arrivalCode" label="到账编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="department" label="所属科室" width="120" />
        <el-table-column prop="fundSource" label="经费来源" width="130">
          <template #default="{ row }">
            {{ getFundSourceText(row.fundSourceLabel || row.fundSource) }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="到账金额(万)" width="120" align="right">
          <template #default="{ row }">
            <span class="money">{{ formatMoney(row.amount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="arrivalDate" label="到账日期" width="120" />
        <el-table-column prop="voucherNo" label="凭证号" width="130" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="confirmTime" label="确认时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status === 'pending' && canReviewFundEntry"
              type="success"
              link
              size="small"
              @click="handleConfirm(row)"
            >
              确认
            </el-button>
            <el-button
              v-if="row.status === 'pending' && canSubmitFundEntry"
              type="warning"
              link
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'pending' && canSubmitFundEntry"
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
      width="700px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="arrivalForm"
        :rules="formRules"
        :disabled="dialogMode === 'view'"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属项目" prop="projectId">
              <el-select
                v-model="arrivalForm.projectId"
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
            <el-form-item label="经费来源" prop="fundSource">
              <el-select v-model="arrivalForm.fundSource" placeholder="请选择" style="width: 100%">
                <el-option
                  v-for="item in fundSourceOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="到账金额" prop="amount">
              <el-input-number
                v-model="arrivalForm.amount"
                :min="0"
                :precision="2"
                :controls="false"
                placeholder="请输入金额"
                style="width: 100%"
              />
              <span class="unit">万元</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到账日期" prop="arrivalDate">
              <el-date-picker
                v-model="arrivalForm.arrivalDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="凭证号" prop="voucherNo">
              <el-input v-model="arrivalForm.voucherNo" placeholder="请输入财务凭证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="拨款批次" prop="batch">
              <el-select v-model="arrivalForm.batch" placeholder="请选择" style="width: 100%">
                <el-option label="第一批" value="1" />
                <el-option label="第二批" value="2" />
                <el-option label="第三批" value="3" />
                <el-option label="尾款" value="final" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="拨款单位" prop="payerUnit">
          <el-input v-model="arrivalForm.payerUnit" placeholder="请输入拨款单位名称" />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="arrivalForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>

        <el-form-item label="附件">
          <el-upload
            v-if="dialogMode !== 'view'"
            action="#"
            :auto-upload="false"
            :file-list="arrivalForm.attachments"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
          >
            <el-button type="primary" plain>
              <el-icon><Upload /></el-icon> 上传凭证
            </el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传图片、PDF文件，单个文件不超过5MB</div>
            </template>
          </el-upload>
          <div v-else class="attachment-list">
            <div v-for="file in arrivalForm.attachments" :key="file.name" class="attachment-item">
              <el-icon><Document /></el-icon>
              <span>{{ file.name }}</span>
            </div>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button v-if="dialogMode !== 'view' && canSubmitFundEntry" type="primary" @click="handleSubmit">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 确认对话框 -->
    <el-dialog
      v-model="confirmDialogVisible"
      title="确认到账"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form ref="confirmFormRef" :model="confirmForm" :rules="confirmRules" label-width="100px">
        <el-form-item label="到账编号">
          <el-input :value="confirmForm.arrivalCode" disabled />
        </el-form-item>
        <el-form-item label="到账金额">
          <el-input :value="formatMoney(confirmForm.amount) + ' 万元'" disabled />
        </el-form-item>
        <el-form-item label="确认金额" prop="confirmedAmount">
          <el-input-number
            v-model="confirmForm.confirmedAmount"
            :min="0"
            :max="confirmForm.amount"
            :precision="2"
            style="width: 200px"
          />
          <span class="unit">万元</span>
        </el-form-item>
        <el-form-item label="确认说明" prop="confirmRemark">
          <el-input
            v-model="confirmForm.confirmRemark"
            type="textarea"
            :rows="3"
            placeholder="如有差异请说明原因"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitConfirm">确认到账</el-button>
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
  Download,
  Upload,
  Document
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import { useDictStore } from '@/store/dict'
import {
  getArrivalList,
  getArrivalDetail,
  createArrival,
  updateArrival,
  deleteArrival,
  confirmArrival,
  exportFundReport,
  getProjectFundStatistics,
  getFundSources
} from '@/api/fund'
import {
  DEFAULT_FUND_SOURCE_OPTIONS,
  getFundSourceLabel,
  normalizeFundSource,
  normalizeFundSourceOptions
} from '@/utils/businessDict'

const dictStore = useDictStore()
const userStore = useUserStore()
const permStore = usePermissionStore()
const canSubmitFundEntry = computed(() => permStore.canSubmitFund)
const canReviewFundEntry = computed(() => permStore.canReviewFund)

// 搜索表单
const searchForm = ref({
  keyword: '',
  department: '',
  status: '',
  dateRange: []
})

// 统计数据
const statistics = ref({
  totalAmount: 1250.8,
  confirmedAmount: 1180.5,
  pendingAmount: 70.3,
  totalCount: 28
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
  const titles = { add: '新增到账登记', edit: '编辑到账', view: '到账详情' }
  return titles[dialogMode.value]
})

// 确认对话框
const confirmDialogVisible = ref(false)
const confirmFormRef = ref(null)
const confirmForm = ref({
  id: '',
  arrivalCode: '',
  amount: 0,
  confirmedAmount: 0,
  confirmRemark: ''
})

const confirmRules = {
  confirmedAmount: [{ required: true, message: '请输入确认金额', trigger: 'blur' }]
}

// 表单
const formRef = ref(null)
const arrivalForm = ref({
  projectId: '',
  fundSource: '',
  amount: null,
  arrivalDate: '',
  voucherNo: '',
  batch: '',
  payerUnit: '',
  remark: '',
  attachments: []
})

const formRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  fundSource: [{ required: true, message: '请选择经费来源', trigger: 'change' }],
  amount: [{ required: true, message: '请输入到账金额', trigger: 'blur' }],
  arrivalDate: [{ required: true, message: '请选择到账日期', trigger: 'change' }],
  voucherNo: [{ required: true, message: '请输入凭证号', trigger: 'blur' }]
}

// 选项数据
const departmentOptions = computed(() => dictStore.deptList)

const projectOptions = ref([])
const fundSourceOptions = ref(normalizeFundSourceOptions(DEFAULT_FUND_SOURCE_OPTIONS))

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

// 到账列表
const arrivalList = ref([
  {
    id: '1',
    arrivalCode: 'DZ202401001',
    projectName: '心血管疾病早期诊断标志物研究',
    department: '心内科',
    fundSource: '国家自然科学基金',
    amount: 80,
    arrivalDate: '2024-01-10',
    voucherNo: 'PZ20240110001',
    status: 'confirmed',
    confirmTime: '2024-01-11 10:30:00'
  },
  {
    id: '2',
    arrivalCode: 'DZ202401002',
    projectName: '肿瘤免疫治疗新靶点研究',
    department: '肿瘤科',
    fundSource: '省部级科研基金',
    amount: 50,
    arrivalDate: '2024-01-12',
    voucherNo: 'PZ20240112001',
    status: 'confirmed',
    confirmTime: '2024-01-12 15:20:00'
  },
  {
    id: '3',
    arrivalCode: 'DZ202401003',
    projectName: '神经退行性疾病机制研究',
    department: '神经内科',
    fundSource: '市级科研基金',
    amount: 30,
    arrivalDate: '2024-01-15',
    voucherNo: 'PZ20240115001',
    status: 'pending',
    confirmTime: ''
  },
  {
    id: '4',
    arrivalCode: 'DZ202401004',
    projectName: '骨质疏松症防治研究',
    department: '骨科',
    fundSource: '医院自筹',
    amount: 40.3,
    arrivalDate: '2024-01-16',
    voucherNo: 'PZ20240116001',
    status: 'pending',
    confirmTime: ''
  }
])

// 方法
const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const getStatusType = (status) => {
  const types = { pending: 'warning', confirmed: 'success', returned: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待确认', confirmed: '已确认', returned: '已退回' }
  return texts[status] || '未知'
}

// 搜索
const handleSearch = () => {
  pagination.value.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.value = {
    keyword: '',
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
    const params = {
      keyword: searchForm.value.keyword,
      department: searchForm.value.department,
      status: searchForm.value.status,
      startDate: searchForm.value.dateRange?.[0] || '',
      endDate: searchForm.value.dateRange?.[1] || '',
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    }
    const response = await getArrivalList(params)
    if (response.code === 200) {
      arrivalList.value = response.data.list || []
      pagination.value.total = response.data.total || 0
      if (response.data.statistics) {
        statistics.value = response.data.statistics
      }
    }
  } catch (error) {
    console.error('获取到账列表失败:', error)
    pagination.value.total = arrivalList.value.length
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
    ElMessage.warning('当前角色无权新增到账')
    return
  }
  dialogMode.value = 'add'
  arrivalForm.value = {
    projectId: '',
    fundSource: '',
    amount: null,
    arrivalDate: '',
    voucherNo: '',
    batch: '',
    payerUnit: '',
    remark: '',
    attachments: []
  }
  dialogVisible.value = true
}

// 查看
const handleView = (row) => {
  dialogMode.value = 'view'
  arrivalForm.value = {
    ...row,
    fundSource: normalizeFundSource(row?.fundSource, row?.fundSource || ''),
    attachments: []
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权编辑到账')
    return
  }
  dialogMode.value = 'edit'
  arrivalForm.value = {
    ...row,
    fundSource: normalizeFundSource(row?.fundSource, row?.fundSource || ''),
    attachments: []
  }
  dialogVisible.value = true
}

// 确认
const handleConfirm = (row) => {
  if (!canReviewFundEntry.value) {
    ElMessage.warning('当前角色无权确认到账')
    return
  }
  if (row?.status !== 'pending') {
    ElMessage.warning('当前到账记录不可确认')
    return
  }
  confirmForm.value = {
    id: row.id,
    arrivalCode: row.arrivalCode,
    amount: row.amount,
    confirmedAmount: row.amount,
    confirmRemark: ''
  }
  confirmDialogVisible.value = true
}

// 删除
const handleDelete = (row) => {
  if (!canSubmitFundEntry.value || row?.status !== 'pending') {
    ElMessage.warning('当前角色无权删除到账记录')
    return
  }
  ElMessageBox.confirm('确定要删除该到账记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await deleteArrival(row.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      }
    } catch (error) {
      console.error('删除到账记录失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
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

// 项目变更
const handleProjectChange = (projectId) => {
  // 可以根据项目加载相关信息
}

// 文件处理
const handleFileChange = (file, fileList) => {
  arrivalForm.value.attachments = fileList
}

const handleFileRemove = (file, fileList) => {
  arrivalForm.value.attachments = fileList
}

// 提交表单
const handleSubmit = async () => {
  if (!canSubmitFundEntry.value) {
    ElMessage.warning('当前角色无权保存到账')
    return
  }
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogMode.value === 'add') {
          const response = await createArrival(arrivalForm.value)
          if (response.code === 200) {
            ElMessage.success('新增成功')
          }
        } else {
          const response = await updateArrival(arrivalForm.value.id, arrivalForm.value)
          if (response.code === 200) {
            ElMessage.success('保存成功')
          }
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('保存到账记录失败:', error)
        ElMessage.error('保存失败')
      }
    }
  })
}

// 提交确认
const submitConfirm = async () => {
  if (!canReviewFundEntry.value) {
    ElMessage.warning('当前角色无权确认到账')
    return
  }
  if (!confirmFormRef.value) return

  await confirmFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const response = await confirmArrival(confirmForm.value.id, {
          confirmedAmount: confirmForm.value.confirmedAmount,
          confirmRemark: confirmForm.value.confirmRemark
        })
        if (response.code === 200) {
          ElMessage.success('确认成功')
          confirmDialogVisible.value = false
          loadData()
        }
      } catch (error) {
        console.error('确认到账失败:', error)
        ElMessage.error('确认失败')
      }
    }
  })
}

const getFundSourceText = (value) => {
  return getFundSourceLabel(value, fundSourceOptions.value)
}

const loadFundSourceOptions = async () => {
  try {
    const response = await getFundSources()
    fundSourceOptions.value = normalizeFundSourceOptions(response?.data)
  } catch (error) {
    fundSourceOptions.value = normalizeFundSourceOptions(DEFAULT_FUND_SOURCE_OPTIONS)
    console.error('获取经费来源失败:', error)
  }
}

onMounted(() => {
  dictStore.loadDeptList()
  fetchProjects()
  loadFundSourceOptions()
  loadData()
})
</script>

<style scoped>
.fund-arrival {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 10px 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  line-height: 1.2;
}

.stat-value.total {
  color: #409EFF;
}

.stat-value.confirmed {
  color: #67C23A;
}

.stat-value.pending {
  color: #E6A23C;
}

.stat-value.count {
  color: #909399;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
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

.unit {
  margin-left: 8px;
  color: #909399;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409EFF;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
