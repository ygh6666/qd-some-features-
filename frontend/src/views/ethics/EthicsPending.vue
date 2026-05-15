<template>
  <div class="ethics-pending-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">待审申请</h2>
      <p class="page-desc">查看和处理伦理审查申请材料</p>
    </div>

    <!-- 搜索筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="项目名称">
          <el-input v-model="filterForm.projectName" placeholder="请输入项目名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="申请人">
          <el-input v-model="filterForm.applicant" placeholder="请输入申请人" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="审查类型">
          <el-select v-model="filterForm.reviewType" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="初审" value="initial" />
            <el-option label="复审" value="review" />
            <el-option label="年度审查" value="annual" />
            <el-option label="修正案审查" value="amendment" />
          </el-select>
        </el-form-item>
        <el-form-item label="研究类型">
          <el-select v-model="filterForm.researchType" placeholder="全部类型" clearable style="width: 140px">
            <el-option label="涉及人的研究" value="human" />
            <el-option label="动物实验" value="animal" />
            <el-option label="临床试验" value="clinical" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请日期">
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
      <el-col :span="6">
        <div class="stat-item pending">
          <div class="stat-icon"><el-icon><Clock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pending }}</div>
            <div class="stat-label">待预审</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item reviewing">
          <div class="stat-icon"><el-icon><View /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.reviewing }}</div>
            <div class="stat-label">审查中</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item waiting">
          <div class="stat-icon"><el-icon><Timer /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.waiting }}</div>
            <div class="stat-label">待上会</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item urgent">
          <div class="stat-icon"><el-icon><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.urgent }}</div>
            <div class="stat-label">加急申请</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 申请列表 -->
    <el-card class="table-card">
      <el-table :data="applicationList" stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="applicationNo" label="申请编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="department" label="所属科室" width="100" />
        <el-table-column prop="reviewType" label="审查类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getReviewTypeTag(row.reviewType)" size="small">
              {{ getReviewTypeText(row.reviewType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="researchType" label="研究类型" width="110">
          <template #default="{ row }">
            {{ getResearchTypeText(row.researchType) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small" effect="dark">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isUrgent" label="加急" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.isUrgent" type="danger" size="small">加急</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="applyDate" label="申请日期" width="110" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="handleView(row)">查看</el-button>
            <el-button type="success" link size="small" @click.stop="handlePrecheck(row)" v-if="canPrecheck && row.status === 'pending'">预审</el-button>
            <el-button type="warning" link size="small" @click.stop="handleAssign(row)" v-if="canAssign && row.status === 'prechecked'">分配</el-button>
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
    <el-dialog v-model="detailDialogVisible" title="申请详情" width="800px" top="5vh" destroy-on-close>
      <el-descriptions :column="2" border v-if="currentApplication">
        <el-descriptions-item label="申请编号">{{ currentApplication.applicationNo }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ currentApplication.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="项目名称" :span="2">{{ currentApplication.projectName }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentApplication.applicant }}</el-descriptions-item>
        <el-descriptions-item label="所属科室">{{ currentApplication.department }}</el-descriptions-item>
        <el-descriptions-item label="审查类型">{{ getReviewTypeText(currentApplication.reviewType) }}</el-descriptions-item>
        <el-descriptions-item label="研究类型">{{ getResearchTypeText(currentApplication.researchType) }}</el-descriptions-item>
        <el-descriptions-item label="研究对象" :span="2">{{ currentApplication.subjects || '-' }}</el-descriptions-item>
        <el-descriptions-item label="研究目的" :span="2">{{ currentApplication.purpose || '-' }}</el-descriptions-item>
        <el-descriptions-item label="研究方法" :span="2">{{ currentApplication.method || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="attachment-section" v-if="currentApplication && currentApplication.attachments && currentApplication.attachments.length">
        <h4>附件材料</h4>
        <el-table :data="currentApplication.attachments" size="small">
          <el-table-column prop="name" label="文件名称" />
          <el-table-column prop="type" label="文件类型" width="120" />
          <el-table-column prop="uploadTime" label="上传时间" width="160" />
          <el-table-column label="操作" width="100">
            <template #default>
              <el-button type="primary" link size="small">下载</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="handlePrecheck(currentApplication)" v-if="canPrecheck && currentApplication?.status === 'pending'">
          进行预审
        </el-button>
      </template>
    </el-dialog>

    <!-- 预审对话框 -->
    <el-dialog v-model="precheckDialogVisible" title="形式预审" width="900px" top="5vh" destroy-on-close>
      <div class="precheck-content" v-if="currentApplication">
        <div class="section">
          <h4 class="section-title">基本信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="申请编号">{{ currentApplication.applicationNo }}</el-descriptions-item>
            <el-descriptions-item label="申请日期">{{ currentApplication.applyDate }}</el-descriptions-item>
            <el-descriptions-item label="项目名称" :span="2">{{ currentApplication.projectName }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ currentApplication.applicant }}</el-descriptions-item>
            <el-descriptions-item label="所属科室">{{ currentApplication.department }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="section">
          <h4 class="section-title">材料清单核查</h4>
          <el-table :data="materialChecklist" size="small" border>
            <el-table-column prop="name" label="材料名称" min-width="200" />
            <el-table-column prop="required" label="是否必需" width="100">
              <template #default="{ row }">
                <el-tag :type="row.required ? 'danger' : 'info'" size="small">
                  {{ row.required ? '必需' : '可选' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="submitted" label="是否提交" width="100">
              <template #default="{ row }">
                <el-checkbox v-model="row.submitted" />
              </template>
            </el-table-column>
            <el-table-column prop="qualified" label="是否合格" width="100">
              <template #default="{ row }">
                <el-checkbox v-model="row.qualified" :disabled="!row.submitted" />
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.remark" size="small" placeholder="备注" />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="section">
          <h4 class="section-title">预审意见</h4>
          <el-form :model="precheckForm" label-width="120px">
            <el-form-item label="预审结果">
              <el-radio-group v-model="precheckForm.result">
                <el-radio value="passed">预审通过，可进入正式审查</el-radio>
                <el-radio value="supplement">需补充材料</el-radio>
                <el-radio value="rejected">预审不通过</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="预审意见">
              <el-input v-model="precheckForm.opinion" type="textarea" :rows="4" placeholder="请输入预审意见" />
            </el-form-item>
            <el-form-item label="需补充材料" v-if="precheckForm.result === 'supplement'">
              <el-input v-model="precheckForm.supplementList" type="textarea" :rows="3" placeholder="请列出需要补充的材料清单" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 审查方式选择（预审通过时显示） -->
        <div class="section" v-if="precheckForm.result === 'passed'">
          <h4 class="section-title">审查方式确定</h4>
          <el-alert
            title="请根据项目风险等级选择审查方式"
            description="会议审查适用于风险较高或首次审查的项目，需项目负责人到会汇报并回答委员提问；简易审查适用于由委员单独进行伦理评审，适用于低风险或非实质性修改项目。"
            type="info"
            :closable="false"
            show-icon
            style="margin-bottom: 16px"
          />
          <el-form :model="precheckForm" label-width="120px">
            <el-form-item label="项目风险等级">
              <el-radio-group v-model="precheckForm.riskLevel" @change="handleRiskLevelChange">
                <el-radio value="high">
                  <span class="risk-label">高风险</span>
                  <span class="risk-desc">涉及侵入性操作、药物试验、弱势群体等</span>
                </el-radio>
                <el-radio value="medium">
                  <span class="risk-label">中等风险</span>
                  <span class="risk-desc">涉及生物样本采集、问卷含敏感信息等</span>
                </el-radio>
                <el-radio value="low">
                  <span class="risk-label">低风险（不大于最小风险）</span>
                  <span class="risk-desc">匿名问卷调查、回顾性数据分析等</span>
                </el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="是否首次审查">
              <el-radio-group v-model="precheckForm.isFirstReview" @change="handleFirstReviewChange">
                <el-radio :value="true">是（首次提交伦理审查）</el-radio>
                <el-radio :value="false">否（已批准方案的修正/年度跟踪）</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="审查方式">
              <el-radio-group v-model="precheckForm.reviewMethod">
                <el-radio value="meeting">
                  <div class="method-option">
                    <span class="method-label">会议审查</span>
                    <el-tag type="warning" size="small" v-if="recommendMeeting">推荐</el-tag>
                  </div>
                  <div class="method-desc">由伦理委员会全体会议审查，项目负责人需到会汇报并回答委员提问</div>
                </el-radio>
                <el-radio value="expedited">
                  <div class="method-option">
                    <span class="method-label">简易审查</span>
                    <el-tag type="success" size="small" v-if="!recommendMeeting">推荐</el-tag>
                  </div>
                  <div class="method-desc">由一至两名委员主审，流程快捷，适用于低风险或非实质性修改项目</div>
                </el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="方式选择说明">
              <el-input v-model="precheckForm.methodReason" type="textarea" :rows="2" placeholder="请简要说明选择该审查方式的理由" />
            </el-form-item>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="precheckDialogVisible = false">取消</el-button>
        <el-button v-if="canPrecheck" type="primary" @click="handleSubmitPrecheck">提交预审结果</el-button>
      </template>
    </el-dialog>

    <!-- 任务分配对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配审查任务" width="700px" destroy-on-close>
      <div class="assign-info" v-if="currentApplication">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="申请编号">{{ currentApplication.applicationNo }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ currentApplication.applicant }}</el-descriptions-item>
          <el-descriptions-item label="项目名称" :span="2">{{ currentApplication.projectName }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-if="currentApplication" style="margin: 12px 0 16px 0; display: flex; align-items: center; gap: 8px;">
        <span>审查方式：</span>
        <el-tag :type="currentApplication.reviewMethod === 'meeting' ? 'warning' : 'success'" size="small">
          {{ currentApplication.reviewMethod === 'meeting' ? '会议审查' : '简易审查' }}
        </el-tag>
      </div>
      <div class="assign-form">
        <el-form :model="assignForm" label-width="120px">
          <el-form-item label="主审委员" v-if="assignForm.reviewMethod === 'meeting'">
            <el-select v-model="assignForm.primaryReviewer" placeholder="请选择主审委员" style="width: 100%">
              <el-option v-for="r in reviewerOptions" :key="r.id" :label="`${r.name} (${r.title})`" :value="r.name" />
            </el-select>
          </el-form-item>
          <el-form-item label="参审委员" v-if="assignForm.reviewMethod === 'meeting'">
            <el-select v-model="assignForm.secondaryReviewers" multiple placeholder="请选择参审委员" style="width: 100%">
              <el-option v-for="r in reviewerOptions" :key="r.id" :label="`${r.name} (${r.title})`" :value="r.name" :disabled="r.name === assignForm.primaryReviewer" />
            </el-select>
          </el-form-item>
          <el-form-item label="审查委员" v-if="assignForm.reviewMethod === 'expedited'">
            <el-select v-model="assignForm.expeditedReviewer" placeholder="请选择审查委员" style="width: 100%">
              <el-option v-for="r in reviewerOptions" :key="r.id" :label="`${r.name} (${r.title})`" :value="r.name" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="assignForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button v-if="canAssign" type="primary" @click="handleSubmitAssign">确认分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Clock, View, Timer, Warning } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { useEthicsStore } from '@/store/ethics'
import { useUserStore, ROLES, ETHICS_SUB_ROLES } from '@/store/user'
import { submitPrecheck, assignReviewTask, getCommitteeMembers } from '@/api/ethics'

const ethicsStore = useEthicsStore()
const userStore = useUserStore()
const route = useRoute()
const detailDialogVisible = ref(false)
const precheckDialogVisible = ref(false)
const assignDialogVisible = ref(false)
const currentApplication = ref(null)
const loading = ref(false)

const filterForm = reactive({
  projectName: '',
  applicant: '',
  reviewType: '',
  researchType: '',
  dateRange: []
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const stats = reactive({ pending: 0, reviewing: 0, waiting: 0, urgent: 0 })

const applicationList = ref([])

const canManageReview = computed(() => {
  if (userStore.userRole !== ROLES.ETHICS_COMMITTEE) {
    return false
  }
  const subRole = userStore.ethicsSubRole
  if (!subRole) {
    return true
  }
  return [
    ETHICS_SUB_ROLES.SECRETARY,
    ETHICS_SUB_ROLES.CHAIRMAN,
    ETHICS_SUB_ROLES.VICE_CHAIRMAN
  ].includes(subRole)
})

const canPrecheck = computed(() => canManageReview.value)
const canAssign = computed(() => canManageReview.value)

const precheckForm = reactive({ result: 'passed', opinion: '', supplementList: '', riskLevel: '', isFirstReview: true, reviewMethod: 'meeting', methodReason: '' })

// 根据风险等级和是否首次审查推荐审查方式
const recommendMeeting = computed(() => {
  if (precheckForm.riskLevel === 'high' || precheckForm.riskLevel === 'medium') return true
  if (precheckForm.isFirstReview && precheckForm.riskLevel !== 'low') return true
  return false
})

const handleRiskLevelChange = (val) => {
  if (val === 'high' || val === 'medium') {
    precheckForm.reviewMethod = 'meeting'
  } else if (val === 'low' && !precheckForm.isFirstReview) {
    precheckForm.reviewMethod = 'expedited'
  }
}

const handleFirstReviewChange = (val) => {
  if (val && precheckForm.riskLevel !== 'low') {
    precheckForm.reviewMethod = 'meeting'
  } else if (!val && precheckForm.riskLevel === 'low') {
    precheckForm.reviewMethod = 'expedited'
  }
}

const assignForm = reactive({
  reviewMethod: 'meeting',
  primaryReviewer: '',
  secondaryReviewers: [],
  expeditedReviewer: '',
  remark: ''
})

const materialChecklist = ref([
  { name: '伦理审查申请表', required: true, submitted: false, qualified: false, remark: '' },
  { name: '研究方案', required: true, submitted: false, qualified: false, remark: '' },
  { name: '知情同意书', required: true, submitted: false, qualified: false, remark: '' },
  { name: '研究者资质证明', required: true, submitted: false, qualified: false, remark: '' },
  { name: '受试者招募材料', required: false, submitted: false, qualified: false, remark: '' },
  { name: '病例报告表', required: false, submitted: false, qualified: false, remark: '' },
  { name: '研究者手册', required: false, submitted: false, qualified: false, remark: '' },
  { name: '利益冲突声明', required: true, submitted: false, qualified: false, remark: '' }
])

// 从后端加载委员列表
const reviewerOptions = ref([])
const loadReviewerOptions = async () => {
  try {
    const res = await getCommitteeMembers({ status: 'active', pageSize: 100 })
    const data = res.data || res
    reviewerOptions.value = (data.list || []).map(m => ({
      id: m.id,
      name: m.name,
      title: m.title || m.specialty
    }))
  } catch (error) {
    console.error('加载委员列表失败:', error)
    reviewerOptions.value = []
  }
}

const loadApplicationList = async () => {
  try {
    loading.value = true
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      projectName: filterForm.projectName,
      applicant: filterForm.applicant,
      reviewType: filterForm.reviewType,
      researchType: filterForm.researchType,
      startDate: filterForm.dateRange?.[0],
      endDate: filterForm.dateRange?.[1]
    }
    await ethicsStore.fetchApplicationList(params)
    applicationList.value = ethicsStore.applicationList
    pagination.total = ethicsStore.applicationTotal
    updateStats()
  } catch (error) {
    ElMessage.error('加载数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

const updateStats = () => {
  stats.pending = applicationList.value.filter(app => app.status === 'pending').length
  stats.reviewing = applicationList.value.filter(app => app.status === 'reviewing').length
  stats.waiting = applicationList.value.filter(app => app.status === 'waiting').length
  stats.urgent = applicationList.value.filter(app => app.isUrgent).length
}

const getReviewTypeTag = (type) => {
  const map = { initial: '', review: 'warning', annual: 'info', amendment: 'success' }
  return map[type] || 'info'
}
const getReviewTypeText = (type) => {
  const map = { initial: '初审', review: '复审', annual: '年度审查', amendment: '修正案审查' }
  return map[type] || type
}
const getResearchTypeText = (type) => {
  const map = { human: '涉及人的研究', animal: '动物实验', clinical: '临床试验' }
  return map[type] || type
}
const getStatusTag = (status) => {
  const map = { pending: 'info', prechecked: 'warning', reviewing: '', waiting: 'success' }
  return map[status] || 'info'
}
const getStatusText = (status) => {
  const map = { pending: '待预审', prechecked: '已预审', reviewing: '审查中', waiting: '待上会' }
  return map[status] || status
}

const handleSearch = () => {
  pagination.page = 1
  loadApplicationList()
}
const handleReset = () => {
  Object.assign(filterForm, { projectName: '', applicant: '', reviewType: '', researchType: '', dateRange: [] })
  pagination.page = 1
  loadApplicationList()
}

const handleView = (row) => {
  currentApplication.value = row
  detailDialogVisible.value = true
}

const handlePrecheck = (row) => {
  if (!canPrecheck.value) {
    ElMessage.warning('当前角色无权限执行预审')
    return
  }
  currentApplication.value = row
  detailDialogVisible.value = false
  Object.assign(precheckForm, { result: 'passed', opinion: '', supplementList: '', riskLevel: '', isFirstReview: true, reviewMethod: 'meeting', methodReason: '' })
  precheckDialogVisible.value = true
}

const handleAssign = (row) => {
  if (!canAssign.value) {
    ElMessage.warning('当前角色无权限执行分配')
    return
  }
  currentApplication.value = row
  Object.assign(assignForm, { reviewMethod: row.reviewMethod || 'meeting', primaryReviewer: '', secondaryReviewers: [], expeditedReviewer: '', remark: '' })
  assignDialogVisible.value = true
}

const handleSubmitPrecheck = async () => {
  if (!canPrecheck.value) {
    ElMessage.warning('当前角色无权限执行预审')
    return
  }
  if (!precheckForm.result) {
    ElMessage.warning('请选择预审结果')
    return
  }
  if (precheckForm.result === 'passed' && !precheckForm.riskLevel) {
    ElMessage.warning('请选择项目风险等级')
    return
  }

  try {
    // 构建预审检查项数据
    const checkItems = materialChecklist.value.map(item => ({
      name: item.name,
      required: item.required,
      submitted: item.submitted,
      qualified: item.qualified,
      remark: item.remark
    }))

    // 构建补充材料清单
    const supplementItems = materialChecklist.value
      .filter(item => item.required && !item.submitted)
      .map(item => item.name)

    await submitPrecheck(currentApplication.value.id, {
      result: precheckForm.result,
      comment: precheckForm.opinion,
      checkItems: JSON.stringify(checkItems),
      supplementList: precheckForm.result === 'supplement'
        ? precheckForm.supplementList
        : supplementItems.join('、'),
      riskLevel: precheckForm.riskLevel,
      reviewMethod: precheckForm.reviewMethod,
      methodReason: precheckForm.methodReason,
      isFirstReview: precheckForm.isFirstReview
    })

    ElMessage.success('预审结果已提交')
    precheckDialogVisible.value = false
    loadApplicationList()
  } catch (error) {
    ElMessage.error('提交预审失败：' + (error.message || '未知错误'))
  }
}

const handleSubmitAssign = async () => {
  if (!canAssign.value) {
    ElMessage.warning('当前角色无权限执行分配')
    return
  }
  if (assignForm.reviewMethod === 'meeting') {
    if (!assignForm.primaryReviewer) {
      ElMessage.warning('请选择主审委员')
      return
    }
  } else {
    if (!assignForm.expeditedReviewer) {
      ElMessage.warning('请选择审查委员')
      return
    }
  }

  try {
    const reviewerIds = []
    const reviewerNames = []
    const roleTypes = []

    if (assignForm.reviewMethod === 'meeting') {
      const primary = reviewerOptions.value.find(r => r.name === assignForm.primaryReviewer)
      if (primary) {
        reviewerIds.push(primary.id)
        reviewerNames.push(primary.name)
        roleTypes.push('primary')
      }
      assignForm.secondaryReviewers.forEach(name => {
        const reviewer = reviewerOptions.value.find(r => r.name === name)
        if (reviewer) {
          reviewerIds.push(reviewer.id)
          reviewerNames.push(reviewer.name)
          roleTypes.push('secondary')
        }
      })
    } else {
      const expedited = reviewerOptions.value.find(r => r.name === assignForm.expeditedReviewer)
      if (expedited) {
        reviewerIds.push(expedited.id)
        reviewerNames.push(expedited.name)
        roleTypes.push('expedited')
      }
    }

    await assignReviewTask(currentApplication.value.id, {
      reviewerIds,
      reviewerNames,
      roleTypes,
      reviewMethod: assignForm.reviewMethod,
      remark: assignForm.remark
    })

    ElMessage.success('任务分配成功')
    assignDialogVisible.value = false
    loadApplicationList()
  } catch (error) {
    ElMessage.error('分配失败：' + (error.message || '未知错误'))
  }
}

const openByRouteQuery = () => {
  const rawId = route.query?.applicationId
  if (!rawId) {
    return
  }
  const targetId = Number(rawId)
  if (!Number.isFinite(targetId)) {
    return
  }
  const target = applicationList.value.find(item => Number(item.id) === targetId)
  if (!target) {
    return
  }
  if (target.status === 'pending') {
    handlePrecheck(target)
    return
  }
  if (target.status === 'prechecked') {
    handleAssign(target)
  }
}

onMounted(async () => {
  await Promise.all([loadApplicationList(), loadReviewerOptions()])
  openByRouteQuery()
})

watch(() => route.query?.applicationId, () => {
  openByRouteQuery()
})
</script>

<style scoped>
.ethics-pending-container { padding: 0; }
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
  display: flex; align-items: center; gap: 16px; padding: 20px;
  border-radius: 12px; background: #fff; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.stat-icon {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; font-size: 24px; color: #fff;
}
.stat-item.pending .stat-icon { background: linear-gradient(135deg, #909399 0%, #606266 100%); }
.stat-item.reviewing .stat-icon { background: linear-gradient(135deg, #409eff 0%, #2c80ff 100%); }
.stat-item.waiting .stat-icon { background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%); }
.stat-item.urgent .stat-icon { background: linear-gradient(135deg, #f56c6c 0%, #c45656 100%); }
.stat-value { font-size: 28px; font-weight: 600; color: #1a3a5f; }
.stat-label { font-size: 14px; color: #909399; }

.table-card {
  border-radius: 12px; border: none; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.pagination-container { display: flex; justify-content: flex-end; padding: 16px 0 0 0; }

.attachment-section { margin-top: 20px; padding-top: 20px; border-top: 1px solid #ebeef5; }
.attachment-section h4 { margin: 0 0 12px 0; font-size: 14px; color: #303133; }

.precheck-content { max-height: 60vh; overflow-y: auto; }
.section { margin-bottom: 24px; }
.section:last-child { margin-bottom: 0; }
.section-title {
  font-size: 15px; font-weight: 600; color: #1a3a5f;
  margin: 0 0 12px 0; padding-left: 10px; border-left: 3px solid #2c80ff;
}
.assign-info { margin-bottom: 20px; }
.assign-form { margin-top: 20px; }

/* 风险等级与审查方式样式 */
.risk-label { font-weight: 500; color: #303133; }
.risk-desc { display: block; font-size: 12px; color: #909399; margin-top: 2px; }

.method-option {
  display: flex;
  align-items: center;
  gap: 8px;
}
.method-label { font-weight: 500; color: #303133; }
.method-desc { font-size: 12px; color: #909399; margin-top: 2px; margin-left: 24px; }

.precheck-content :deep(.el-radio) {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
  height: auto;
  line-height: 1.5;
}
</style>

