<template>
  <div class="ethics-list-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="申请人">
          <el-input v-model="searchForm.applicant" placeholder="请输入申请人" clearable />
        </el-form-item>
        <el-form-item label="审查类型">
          <el-select v-model="searchForm.reviewType" placeholder="请选择类型" clearable>
            <el-option label="初始审查" value="initial" />
            <el-option label="年度跟踪审查" value="annual" />
            <el-option label="修正案审查" value="amendment" />
          </el-select>
        </el-form-item>
        <el-form-item label="审查状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" value="pending" />
            <el-option label="预审通过" value="prechecked" />
            <el-option label="伦理评审中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="需修改" value="revision" />
            <el-option label="未通过" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span class="title">伦理审查列表</span>
          <span class="sub-title">项目立项后自动关联生成伦理审查记录</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @row-click="handleRowClick" style="cursor: pointer">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="applicationNo" label="申请编号" width="140" />
        <el-table-column prop="projectName" label="关联项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="applicant" label="项目负责人" width="100" />
        <el-table-column prop="department" label="所属科室" width="120" show-overflow-tooltip />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="reviewType" label="审查类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.reviewType === 'initial'" type="primary" size="small">初始审查</el-tag>
            <el-tag v-else-if="row.reviewType === 'annual'" type="success" size="small">年度跟踪审查</el-tag>
            <el-tag v-else-if="row.reviewType === 'amendment'" type="warning" size="small">修正案审查</el-tag>
            <el-tag v-else type="info" size="small">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="审查状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small">
              {{ getStatusText(row.status, row.statusLabel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="canReviewRow(row) && row.status === 'pending'"
              link
              type="success"
              @click.stop="handleReview(row)"
            >
              审核
            </el-button>
            <el-button
              v-else-if="canReviewRow(row) && row.status === 'prechecked'"
              link
              type="warning"
              @click.stop="handleReview(row)"
            >
              分配
            </el-button>
            <el-button link type="primary" :icon="View" @click.stop="handleView(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        class="pagination"
      />
    </el-card>

    <!-- 审查详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="伦理审查详情" width="900px" top="5vh" destroy-on-close>
      <div class="detail-content" v-if="currentRow">
        <!-- 基本信息 -->
        <div class="section">
          <h4 class="section-title">基本信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="申请编号">{{ currentRow.applicationNo }}</el-descriptions-item>
            <el-descriptions-item label="申请日期">{{ currentRow.applyDate }}</el-descriptions-item>
            <el-descriptions-item label="关联项目" :span="2">{{ currentRow.projectName }}</el-descriptions-item>
            <el-descriptions-item label="项目负责人">{{ currentRow.applicant }}</el-descriptions-item>
            <el-descriptions-item label="所属科室">{{ currentRow.department }}</el-descriptions-item>
            <el-descriptions-item label="审查类型">
              <el-tag v-if="currentRow.reviewType === 'initial'" type="primary" size="small">初始审查</el-tag>
              <el-tag v-else-if="currentRow.reviewType === 'annual'" type="success" size="small">年度跟踪审查</el-tag>
              <el-tag v-else-if="currentRow.reviewType === 'amendment'" type="warning" size="small">修正案审查</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="审查状态">
              <el-tag :type="getStatusTag(currentRow.status)" size="small">
                {{ getStatusText(currentRow.status, currentRow.statusLabel) }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 研究信息 -->
        <div class="section">
          <h4 class="section-title">研究信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="研究类型">{{ currentRow.researchType || '-' }}</el-descriptions-item>
            <el-descriptions-item label="研究对象">{{ currentRow.subjects || '-' }}</el-descriptions-item>
            <el-descriptions-item label="研究目的" :span="2">{{ currentRow.purpose || '-' }}</el-descriptions-item>
            <el-descriptions-item label="研究方法" :span="2">{{ currentRow.method || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 附件材料 -->
        <div class="section" v-if="currentRow.attachments && currentRow.attachments.length">
          <h4 class="section-title">附件材料</h4>
          <el-table :data="currentRow.attachments" size="small" border>
            <el-table-column prop="name" label="文件名称" min-width="200" />
            <el-table-column prop="type" label="文件类型" width="120" />
            <el-table-column prop="uploadTime" label="上传时间" width="160" />
            <el-table-column label="操作" width="100">
              <template #default>
                <el-button type="primary" link size="small">下载</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 审查流程 -->
        <div class="section">
          <h4 class="section-title">审查流程</h4>
          <el-timeline>
            <el-timeline-item
              v-for="(step, index) in getReviewTimeline(currentRow)"
              :key="index"
              :timestamp="step.time"
              :type="step.type"
              placement="top"
            >
              <div class="timeline-content">
                <span class="timeline-title">{{ step.title }}</span>
                <span class="timeline-desc">{{ step.desc }}</span>
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
      <template #footer>
        <el-button
          v-if="currentRow && canReviewRow(currentRow) && currentRow.status === 'pending'"
          type="success"
          @click="handleReview(currentRow)"
        >
          审核
        </el-button>
        <el-button
          v-else-if="currentRow && canReviewRow(currentRow) && currentRow.status === 'prechecked'"
          type="warning"
          @click="handleReview(currentRow)"
        >
          分配
        </el-button>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, View } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useEthicsStore } from '@/store/ethics'
import { useUserStore, ROLES, ETHICS_SUB_ROLES } from '@/store/user'

const ethicsStore = useEthicsStore()
const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detailDialogVisible = ref(false)
const currentRow = ref(null)

const searchForm = reactive({
  projectName: '',
  applicant: '',
  reviewType: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const tableData = ref([])
const normalizeStatus = (status) => String(status || '').trim().toLowerCase()
const STATUS_TEXT_MAP = {
  draft: '草稿',
  pending: '待审核',
  prechecked: '预审通过',
  reviewing: '伦理评审中',
  waiting: '待决议',
  approved: '已通过',
  rejected: '未通过',
  revision: '需修改'
}
const STATUS_TAG_MAP = {
  draft: 'info',
  pending: 'info',
  prechecked: 'warning',
  reviewing: 'warning',
  waiting: 'warning',
  approved: 'success',
  rejected: 'danger',
  revision: 'warning'
}
const canManageEthicsReview = computed(() => {
  if (userStore.userRole !== ROLES.ETHICS_COMMITTEE) {
    return false
  }
  const subRole = String(userStore.ethicsSubRole || '').toLowerCase()
  return [
    ETHICS_SUB_ROLES.SECRETARY,
    ETHICS_SUB_ROLES.CHAIRMAN,
    'secretary',
    'chairman'
  ].includes(subRole)
})
const isPendingFilterPage = computed(() => (
  route.path.includes('/ethics/pending') || route.path.includes('/review/pending')
))

const canReviewRow = (row) => {
  if (!canManageEthicsReview.value || !row) {
    return false
  }
  return ['pending', 'prechecked'].includes(normalizeStatus(row.status))
}

const getStatusTag = (status) => {
  return STATUS_TAG_MAP[normalizeStatus(status)] || 'info'
}

const getStatusText = (status, statusLabel = '') => {
  const normalizedLabel = String(statusLabel || '').trim()
  if (normalizedLabel) {
    return normalizedLabel
  }
  return STATUS_TEXT_MAP[normalizeStatus(status)] || status || '-'
}

const syncRoutePreset = () => {
  if (isPendingFilterPage.value) {
    searchForm.status = 'pending'
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.size,
      projectName: searchForm.projectName,
      applicant: searchForm.applicant,
      reviewType: searchForm.reviewType,
      status: isPendingFilterPage.value ? 'pending' : searchForm.status
    }

    await ethicsStore.fetchApplicationList(params)
    tableData.value = ethicsStore.applicationList
    pagination.total = ethicsStore.applicationTotal
  } catch (error) {
    console.error('API加载失败:', error)
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.projectName = ''
  searchForm.applicant = ''
  searchForm.reviewType = ''
  searchForm.status = isPendingFilterPage.value ? 'pending' : ''
  handleSearch()
}

const handleRowClick = (row) => {
  currentRow.value = row
  detailDialogVisible.value = true
}

const handleView = (row) => {
  currentRow.value = row
  detailDialogVisible.value = true
}

const handleReview = (row) => {
  if (!canReviewRow(row)) {
    ElMessage.warning('当前角色无权限执行该操作')
    return
  }
  detailDialogVisible.value = false
  const targetPath = normalizeStatus(row.status) === 'prechecked'
    ? `${userStore.homeRoute}/review/assign`
    : `${userStore.homeRoute}/review/pending`
  const query = row?.id ? { applicationId: String(row.id) } : undefined
  router.push({ path: targetPath, query }).catch(() => {})
}

const getReviewTimeline = (row) => {
  const timeline = [
    { title: '项目立项', desc: '项目立项后自动生成伦理审查申请', time: row.applyDate || '-', type: 'primary' }
  ]
  const status = normalizeStatus(row.status)
  if (['prechecked', 'reviewing', 'waiting', 'approved', 'rejected'].includes(status)) {
    timeline.push({ title: '形式预审', desc: '伦理秘书进行材料形式审核', time: row.precheckDate || '-', type: 'primary' })
  }
  if (['reviewing', 'waiting', 'approved', 'rejected'].includes(status)) {
    timeline.push({ title: '伦理评审', desc: '伦理委员会委员进行伦理评审', time: row.reviewDate || '-', type: 'warning' })
  }
  if (status === 'approved') {
    timeline.push({ title: '审查通过', desc: '伦理审查通过，已生成伦理批件', time: row.approvedDate || '-', type: 'success' })
  }
  if (status === 'rejected') {
    timeline.push({ title: '审查未通过', desc: '伦理审查未通过', time: row.rejectedDate || '-', type: 'danger' })
  }
  if (status === 'revision') {
    timeline.push({ title: '需修改', desc: '需修改后重新提交', time: row.revisionDate || '-', type: 'warning' })
  }
  if (status === 'pending') {
    timeline.push({ title: '等待审核', desc: '等待伦理秘书进行形式预审', time: '-', type: 'info' })
  }
  return timeline
}

const handleSizeChange = () => {
  loadData()
}

const handlePageChange = () => {
  loadData()
}

onMounted(() => {
  syncRoutePreset()
  loadData()
})

watch(() => route.path, () => {
  pagination.page = 1
  syncRoutePreset()
  loadData()
})
</script>

<style scoped>
.ethics-list-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.search-form {
  margin-bottom: 0;
}

.table-card {
  min-height: 600px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-header .sub-title {
  font-size: 13px;
  color: #909399;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 详情弹窗样式 */
.detail-content {
  max-height: 65vh;
  overflow-y: auto;
}

.section {
  margin-bottom: 24px;
}

.section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a3a5f;
  margin: 0 0 12px 0;
  padding-left: 10px;
  border-left: 3px solid #2c80ff;
}

.timeline-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.timeline-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.timeline-desc {
  font-size: 13px;
  color: #909399;
}
</style>
