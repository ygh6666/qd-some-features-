<template>
  <div class="report-review-container">
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 160px">
            <el-option label="待审核" value="pending" />
            <el-option label="审核中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="标题/提交人" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="title">进展报告审核</span>
          <el-tag v-if="projectId" type="info">当前项目ID：{{ projectId }}</el-tag>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectCode" label="项目编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="title" label="报告标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="submitter" label="提交人" width="100" />
        <el-table-column prop="reportDate" label="提交日期" width="120" />
        <el-table-column prop="progress" label="进度" width="90">
          <template #default="{ row }">{{ row.progress }}%</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">查看</el-button>
            <el-button
              v-if="canReview(row.status)"
              type="success"
              link
              @click="openReview(row, 'approved')"
            >
              通过
            </el-button>
            <el-button
              v-if="canReview(row.status)"
              type="danger"
              link
              @click="openReview(row, 'rejected')"
            >
              驳回
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="进展报告详情" width="760px" destroy-on-close>
      <el-descriptions v-if="currentRow" :column="2" border>
        <el-descriptions-item label="项目编号">{{ currentRow.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentRow.projectName }}</el-descriptions-item>
        <el-descriptions-item label="报告标题" :span="2">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentRow.submitter }}</el-descriptions-item>
        <el-descriptions-item label="报告日期">{{ currentRow.reportDate }}</el-descriptions-item>
        <el-descriptions-item label="进度">{{ currentRow.progress }}%</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(currentRow.status) }}</el-descriptions-item>
        <el-descriptions-item label="阶段概述" :span="2">{{ currentRow.summary || '-' }}</el-descriptions-item>
        <el-descriptions-item label="主要工作" :span="2">{{ currentRow.currentWork || '-' }}</el-descriptions-item>
        <el-descriptions-item label="存在问题" :span="2">{{ currentRow.problem || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下一步计划" :span="2">{{ currentRow.nextPlan || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="reviewVisible"
      :title="reviewAction === 'approved' ? '审核通过' : '审核驳回'"
      width="560px"
      destroy-on-close
    >
      <el-form :model="reviewForm" label-width="90px">
        <el-form-item label="审核意见" required>
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="请输入审核意见"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button
          :type="reviewAction === 'approved' ? 'success' : 'danger'"
          @click="submitReview"
        >
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getProjectReportReviewList, reviewProjectReport } from '@/api/project'
import { usePermissionStore } from '@/store/permission'

const route = useRoute()
const loading = ref(false)
const permStore = usePermissionStore()
const detailVisible = ref(false)
const reviewVisible = ref(false)
const currentRow = ref(null)
const tableData = ref([])
const reviewAction = ref('approved')

const reviewForm = reactive({
  comment: ''
})

const searchForm = reactive({
  projectName: '',
  status: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const projectId = computed(() => String(route.query.projectId || ''))

const canReview = (status) => permStore.canReviewProjectLifecycle && ['pending', 'reviewing'].includes(status)

const getStatusType = (status) => {
  const map = {
    draft: 'info',
    pending: 'warning',
    reviewing: 'primary',
    approved: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    draft: '草稿',
    pending: '待审核',
    reviewing: '审核中',
    approved: '已通过',
    rejected: '已驳回'
  }
  return map[status] || status || '-'
}

const clampProgress = (value) => {
  const num = Number(String(value ?? 0).replace('%', ''))
  if (!Number.isFinite(num)) return 0
  return Math.max(0, Math.min(100, num))
}

const normalizeRow = (row, index) => ({
  id: row.id || row.reportId || index + 1,
  projectCode: row.projectCode || row.code || '-',
  projectName: row.projectName || row.name || '-',
  title: row.title || row.reportTitle || '未命名报告',
  submitter: row.submitter || row.author || row.applicant || '-',
  reportDate: row.reportDate || row.submitDate || row.createdAt || '-',
  progress: clampProgress(row.progress ?? row.progressPercent),
  status: row.status || row.reviewStatus || 'pending',
  summary: row.summary || row.description || '',
  currentWork: row.currentWork || row.content || '',
  problem: row.problem || row.risk || '',
  nextPlan: row.nextPlan || row.plan || ''
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getProjectReportReviewList({
      page: pagination.page,
      pageSize: pagination.size,
      projectId: projectId.value || undefined,
      projectName: searchForm.projectName || undefined,
      status: searchForm.status || undefined,
      keyword: searchForm.keyword || undefined
    })

    if (res.code === 200) {
      const rawList = res.data?.list || res.data?.records || []
      tableData.value = rawList.map((item, index) => normalizeRow(item, index))
      pagination.total = Number(res.data?.total || tableData.value.length)
      return
    }
    throw new Error('接口返回非200')
  } catch (error) {
    tableData.value = []
    pagination.total = 0
    ElMessage.error('获取进展报告审核列表失败')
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
  searchForm.status = ''
  searchForm.keyword = ''
  pagination.page = 1
  loadData()
}

const openDetail = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

const openReview = (row, action) => {
  currentRow.value = row
  reviewAction.value = action
  reviewForm.comment = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  if (!currentRow.value?.id) {
    ElMessage.warning('缺少报告ID，无法提交审核')
    return
  }
  if (!reviewForm.comment.trim()) {
    ElMessage.warning('请输入审核意见')
    return
  }

  try {
    const res = await reviewProjectReport(currentRow.value.id, {
      result: reviewAction.value,
      comment: reviewForm.comment
    })

    if (res.code === 200) {
      ElMessage.success(reviewAction.value === 'approved' ? '审核通过成功' : '驳回成功')
      reviewVisible.value = false
      loadData()
      return
    }
    throw new Error('接口返回非200')
  } catch (error) {
    ElMessage.error('审核提交失败')
  }
}

watch(
  () => route.query.projectId,
  () => {
    pagination.page = 1
    loadData()
  }
)

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.report-review-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 16px;
}

.search-form {
  margin-bottom: -18px;
}

.table-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .report-review-container {
    padding: 12px;
  }
}
</style>
