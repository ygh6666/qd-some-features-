<template>
  <div class="ethics-decision-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">审查决议</h2>
      <p class="page-desc">管理伦理审查决议，生成审查结论（仅显示预审时标记为"需要审查决议"的项目）</p>
    </div>

    <!-- 搜索筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="项目名称">
          <el-input v-model="filterForm.projectName" placeholder="请输入项目名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="申请编号">
          <el-input v-model="filterForm.applicationNo" placeholder="请输入申请编号" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="决议状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待决议" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="修改后通过" value="conditional" />
            <el-option label="修改后重审" value="resubmit" />
            <el-option label="不通过" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item label="审查日期">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4">
        <div class="stat-item total">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">总审查数</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item pending">
          <div class="stat-value">{{ stats.pending }}</div>
          <div class="stat-label">待决议</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item approved">
          <div class="stat-value">{{ stats.approved }}</div>
          <div class="stat-label">已通过</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item conditional">
          <div class="stat-value">{{ stats.conditional }}</div>
          <div class="stat-label">修改后通过</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item resubmit">
          <div class="stat-value">{{ stats.resubmit }}</div>
          <div class="stat-label">修改后重审</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item rejected">
          <div class="stat-value">{{ stats.rejected }}</div>
          <div class="stat-label">不通过</div>
        </div>
      </el-col>
    </el-row>

    <!-- 决议列表 -->
    <el-card class="table-card">
      <el-table :data="decisionList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="applicationNo" label="申请编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="reviewMethod" label="审查方式" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reviewMethod === 'meeting' ? 'warning' : 'success'" size="small">
              {{ row.reviewMethod === 'meeting' ? '会议审查' : '快速审查' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewDate" label="审查日期" width="110" />
        <el-table-column prop="status" label="决议状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small" effect="dark">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="validUntil" label="有效期至" width="110" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button
              v-if="canOperateDecision && row.status === 'pending'"
              type="success"
              link
              size="small"
              @click="handleMakeDecision(row)"
            >
              做出决议
            </el-button>
            <el-button
              v-if="canOperateDecision && row.status === 'approved'"
              type="warning"
              link
              size="small"
              @click="handleGenerateCert(row)"
            >
              生成批件
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="审查决议详情" width="900px" top="5vh">
      <div v-if="currentDecision">
        <!-- 项目信息 -->
        <div class="section">
          <h4 class="section-title">项目信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="申请编号">{{ currentDecision.applicationNo }}</el-descriptions-item>
            <el-descriptions-item label="审查方式">
              {{ currentDecision.reviewMethod === 'meeting' ? '会议审查' : '快速审查' }}
            </el-descriptions-item>
            <el-descriptions-item label="项目名称" :span="2">{{ currentDecision.projectName }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ currentDecision.applicant }}</el-descriptions-item>
            <el-descriptions-item label="所属科室">{{ currentDecision.department }}</el-descriptions-item>
            <el-descriptions-item label="研究类型">{{ currentDecision.researchType }}</el-descriptions-item>
            <el-descriptions-item label="审查日期">{{ currentDecision.reviewDate }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 审查意见汇总 -->
        <div class="section">
          <h4 class="section-title">审查意见汇总</h4>
          <el-table :data="currentDecision.opinions" size="small" border>
            <el-table-column prop="reviewer" label="审查委员" width="100" />
            <el-table-column prop="role" label="角色" width="80">
              <template #default="{ row }">
                <el-tag :type="row.role === 'primary' ? 'danger' : ''" size="small">
                  {{ row.role === 'primary' ? '主审' : '参审' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="suggestion" label="审查建议" width="120">
              <template #default="{ row }">
                <el-tag :type="getSuggestionTag(row.suggestion)" size="small">
                  {{ getSuggestionText(row.suggestion) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="opinion" label="审查意见" min-width="250" show-overflow-tooltip />
            <el-table-column prop="submitTime" label="提交时间" width="160" />
          </el-table>
        </div>

        <!-- 最终决议 -->
        <div class="section" v-if="currentDecision.status !== 'pending'">
          <h4 class="section-title">最终决议</h4>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="决议结果">
              <el-tag :type="getStatusTag(currentDecision.status)" effect="dark">
                {{ getStatusText(currentDecision.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="决议意见">{{ currentDecision.finalOpinion }}</el-descriptions-item>
            <el-descriptions-item label="有效期至" v-if="currentDecision.status === 'approved'">
              {{ currentDecision.validUntil }}
            </el-descriptions-item>
            <el-descriptions-item label="决议时间">{{ currentDecision.decisionTime }}</el-descriptions-item>
            <el-descriptions-item label="决议人">{{ currentDecision.decisionBy }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 做出决议对话框 -->
    <el-dialog v-model="decisionDialogVisible" title="做出审查决议" width="700px">
      <el-form :model="decisionForm" :rules="decisionRules" ref="decisionFormRef" label-width="100px">
        <el-form-item label="决议结果" prop="result">
          <el-radio-group v-model="decisionForm.result">
            <el-radio value="approved">同意开展研究</el-radio>
            <el-radio value="conditional">修改后同意</el-radio>
            <el-radio value="resubmit">修改后重审</el-radio>
            <el-radio value="rejected">不同意开展研究</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="有效期" prop="validUntil" v-if="decisionForm.result === 'approved'">
          <el-date-picker v-model="decisionForm.validUntil" type="date" placeholder="选择有效期截止日期" style="width: 100%" />
        </el-form-item>

        <el-form-item label="修改要求" prop="modifications" v-if="decisionForm.result === 'conditional' || decisionForm.result === 'resubmit'">
          <el-input v-model="decisionForm.modifications" type="textarea" :rows="3" placeholder="请输入具体修改要求" />
        </el-form-item>

        <el-form-item label="不通过原因" prop="rejectReason" v-if="decisionForm.result === 'rejected'">
          <el-input v-model="decisionForm.rejectReason" type="textarea" :rows="3" placeholder="请输入不通过的具体原因" />
        </el-form-item>

        <el-form-item label="决议意见" prop="opinion">
          <el-input v-model="decisionForm.opinion" type="textarea" :rows="4" placeholder="请输入最终决议意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="decisionDialogVisible = false">取消</el-button>
        <el-button v-if="canOperateDecision" type="primary" @click="handleSubmitDecision">确认决议</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getDecisionList, getDecisionDetail, makeDecision, getReviewOpinionsSummary, generateCertificate } from '@/api/ethics'
import { useUserStore, ROLES } from '@/store/user'

const detailDialogVisible = ref(false)
const decisionDialogVisible = ref(false)
const currentDecision = ref(null)
const decisionFormRef = ref(null)
const loading = ref(false)
const userStore = useUserStore()
const canOperateDecision = computed(() => {
  if (userStore.hasRole('admin') || userStore.hasRole('research_manager')) {
    return true
  }
  if (userStore.userRole !== ROLES.ETHICS_COMMITTEE) {
    return false
  }
  const subRole = String(userStore.ethicsSubRole || '').toLowerCase()
  return subRole === 'ethics_chairman'
    || subRole === 'ethics_vice_chairman'
    || subRole === 'chairman'
    || subRole === 'vice_chairman'
})

const filterForm = reactive({
  projectName: '',
  applicationNo: '',
  status: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const stats = reactive({
  total: 0,
  pending: 0,
  approved: 0,
  conditional: 0,
  resubmit: 0,
  rejected: 0
})

const decisionForm = reactive({
  result: 'approved',
  validUntil: '',
  modifications: '',
  rejectReason: '',
  opinion: ''
})

const decisionRules = {
  result: [{ required: true, message: '请选择决议结果', trigger: 'change' }],
  opinion: [{ required: true, message: '请输入决议意见', trigger: 'blur' }]
}

// 决议列表 - 从后端API获取
const decisionList = ref([])

// 从后端加载决议列表
const loadDecisionList = async () => {
  loading.value = true
  try {
    const params = {
      keyword: filterForm.projectName || filterForm.applicationNo,
      result: filterForm.status,
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    const res = await getDecisionList(params)
    const data = res.data || res
    decisionList.value = data.list || []
    pagination.total = data.total || 0
    updateStats()
  } catch (error) {
    console.error('加载决议列表失败:', error)
    decisionList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

const getStatusTag = (status) => {
  const map = { pending: 'info', approved: 'success', conditional: 'warning', resubmit: '', rejected: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { pending: '待决议', approved: '已通过', conditional: '修改后通过', resubmit: '修改后重审', rejected: '不通过' }
  return map[status] || status
}

const getSuggestionTag = (suggestion) => {
  const map = { approve: 'success', conditional: 'warning', resubmit: '', reject: 'danger' }
  return map[suggestion] || 'info'
}

const getSuggestionText = (suggestion) => {
  const map = { approve: '同意开展', conditional: '修改后同意', resubmit: '修改后重审', reject: '不同意' }
  return map[suggestion] || suggestion
}

const handleSearch = () => {
  pagination.page = 1
  loadDecisionList()
}
const handleReset = () => {
  Object.assign(filterForm, { projectName: '', applicationNo: '', status: '', dateRange: [] })
  pagination.page = 1
  loadDecisionList()
}

const handleView = async (row) => {
  try {
    // 从后端获取决议详情（含审查意见汇总）
    const res = await getDecisionDetail(row.id)
    currentDecision.value = res.data || row
    // 加载审查意见
    try {
      const opinionsRes = await getReviewOpinionsSummary(row.applicationId || row.id)
      if (currentDecision.value) {
        currentDecision.value.opinions = opinionsRes.data || []
      }
    } catch (e) {
      console.error('加载审查意见失败:', e)
    }
    detailDialogVisible.value = true
  } catch (error) {
    // 降级使用列表数据
    currentDecision.value = row
    detailDialogVisible.value = true
  }
}

const handleMakeDecision = (row) => {
  if (!canOperateDecision.value) {
    ElMessage.warning('当前角色无权做出审查决议')
    return
  }
  currentDecision.value = row
  Object.assign(decisionForm, { result: 'approved', validUntil: '', modifications: '', rejectReason: '', opinion: '' })
  decisionDialogVisible.value = true
}

const handleSubmitDecision = async () => {
  if (!canOperateDecision.value) {
    ElMessage.warning('当前角色无权做出审查决议')
    return
  }
  ElMessageBox.confirm('确认提交审查决议？', '提交确认', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await makeDecision(currentDecision.value.id, {
        result: decisionForm.result,
        comment: decisionForm.opinion,
        conditions: decisionForm.result === 'conditional' || decisionForm.result === 'resubmit'
          ? decisionForm.modifications : '',
        rejectReason: decisionForm.result === 'rejected' ? decisionForm.rejectReason : '',
        validUntil: decisionForm.result === 'approved' ? decisionForm.validUntil : null
      })
      ElMessage.success('决议已提交')
      decisionDialogVisible.value = false
      loadDecisionList()
    } catch (error) {
      ElMessage.error('提交决议失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const handleGenerateCert = async (row) => {
  if (!canOperateDecision.value) {
    ElMessage.warning('当前角色无权生成批件')
    return
  }
  try {
    await generateCertificate(row.id, {
      validUntil: row.validUntil
    })
    ElMessage.success(`批件已生成：${row.applicationNo}`)
    loadDecisionList()
  } catch (error) {
    ElMessage.error('生成批件失败：' + (error.message || '未知错误'))
  }
}

const updateStats = () => {
  const list = decisionList.value
  stats.total = list.length
  stats.pending = list.filter(d => d.status === 'pending').length
  stats.approved = list.filter(d => d.status === 'approved').length
  stats.conditional = list.filter(d => d.status === 'conditional').length
  stats.resubmit = list.filter(d => d.status === 'resubmit').length
  stats.rejected = list.filter(d => d.status === 'rejected').length
}

onMounted(() => {
  loadDecisionList()
})
</script>

<style scoped>
.ethics-decision-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.filter-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
.filter-form .el-form-item { margin-bottom: 0; margin-right: 16px; }

.stat-row { margin-bottom: 16px; }

.stat-item {
  text-align: center;
  padding: 20px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stat-value { font-size: 28px; font-weight: 600; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }

.stat-item.total .stat-value { color: #1a3a5f; }
.stat-item.pending .stat-value { color: #909399; }
.stat-item.approved .stat-value { color: #67c23a; }
.stat-item.conditional .stat-value { color: #e6a23c; }
.stat-item.resubmit .stat-value { color: #409eff; }
.stat-item.rejected .stat-value { color: #f56c6c; }

.table-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 0 0;
}

.section { margin-bottom: 24px; }
.section:last-child { margin-bottom: 0; }
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a3a5f;
  margin: 0 0 12px 0;
  padding-left: 10px;
  border-left: 3px solid #2c80ff;
}
</style>
