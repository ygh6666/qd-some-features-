<template>
  <div class="report-submit-container">
    <el-card class="submit-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div>
            <h2 class="title">提交进展报告</h2>
            <p class="desc">用于填写并提交项目阶段性进展，不是报告查看页。</p>
          </div>
          <el-tag :type="hasProjectId ? 'success' : 'danger'">
            {{ hasProjectId ? `项目ID: ${projectId}` : '缺少项目ID' }}
          </el-tag>
        </div>
      </template>

      <el-alert
        v-if="!hasProjectId"
        title="当前页面缺少 projectId 参数，无法提交进展报告。请从项目列表或项目详情的“进展报告/提交进展报告”入口进入。"
        type="warning"
        :closable="false"
        show-icon
        class="mb-16"
      />
      <el-alert
        v-if="submitBlockedReason"
        :title="submitBlockedReason"
        type="warning"
        :closable="false"
        show-icon
        class="mb-16"
      />

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="110px"
        class="submit-form"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="报告标题" prop="title">
              <el-input v-model="formData.title" placeholder="请输入报告标题" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报告日期" prop="reportDate">
              <el-date-picker
                v-model="formData.reportDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择报告日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="当前进度" prop="progress">
          <el-slider v-model="formData.progress" :min="0" :max="100" show-input input-size="small" />
        </el-form-item>

        <el-form-item label="阶段概述" prop="summary">
          <el-input
            v-model="formData.summary"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="请概述本阶段目标达成情况"
          />
        </el-form-item>

        <el-form-item label="主要工作" prop="currentWork">
          <el-input
            v-model="formData.currentWork"
            type="textarea"
            :rows="4"
            maxlength="2000"
            show-word-limit
            placeholder="请填写本阶段已完成的主要工作与成果"
          />
        </el-form-item>

        <el-form-item label="存在问题">
          <el-input
            v-model="formData.problem"
            type="textarea"
            :rows="3"
            maxlength="1000"
            show-word-limit
            placeholder="可选：填写当前风险、问题及原因"
          />
        </el-form-item>

        <el-form-item label="下一步计划" prop="nextPlan">
          <el-input
            v-model="formData.nextPlan"
            type="textarea"
            :rows="3"
            maxlength="1000"
            show-word-limit
            placeholder="请填写下一阶段计划与里程碑"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button @click="handleReset">重置</el-button>
          <el-button type="info" :loading="savingDraft" :disabled="!hasProjectId || !!submitBlockedReason" @click="handleSaveDraft">
            保存草稿
          </el-button>
          <el-button type="primary" :loading="submitting" :disabled="!hasProjectId || !!submitBlockedReason" @click="handleSubmit">
            提交进展报告
          </el-button>
        </div>
      </el-form>
    </el-card>

    <el-card class="history-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span class="history-title">本项目报告记录</span>
          <el-button type="primary" link :disabled="!hasProjectId" @click="loadReportList">刷新</el-button>
        </div>
      </template>

      <el-table v-loading="historyLoading" :data="reportList" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="报告标题" min-width="220" show-overflow-tooltip />
        <el-table-column prop="reportDate" label="报告日期" width="120" />
        <el-table-column prop="progress" label="进度" width="90">
          <template #default="{ row }">
            {{ row.progress }}%
          </template>
        </el-table-column>
        <el-table-column prop="submitter" label="提交人" width="110" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="detailVisible" title="报告详情" width="760px" destroy-on-close>
      <el-descriptions v-if="currentRow" :column="2" border>
        <el-descriptions-item label="报告标题" :span="2">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="报告日期">{{ currentRow.reportDate }}</el-descriptions-item>
        <el-descriptions-item label="进度">{{ currentRow.progress }}%</el-descriptions-item>
        <el-descriptions-item label="提交人">{{ currentRow.submitter }}</el-descriptions-item>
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
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getProjectDetail,
  createProjectReport,
  getProjectReportList,
  submitProjectReport
} from '@/api/project'
import { getProjectStatusText, isProjectExecutionBlocked } from '@/utils/ethicsGate'

const route = useRoute()
const formRef = ref(null)

const savingDraft = ref(false)
const submitting = ref(false)
const historyLoading = ref(false)
const reportList = ref([])
const detailVisible = ref(false)
const currentRow = ref(null)
const projectStatus = ref('')

const projectId = computed(() => String(route.query.projectId || ''))
const hasProjectId = computed(() => !!projectId.value)
const submitBlockedReason = computed(() => {
  if (!hasProjectId.value || !isProjectExecutionBlocked(projectStatus.value)) {
    return ''
  }
  return `当前项目状态为“${getProjectStatusText(projectStatus.value)}”，暂不允许提交进展报告`
})

const getToday = () => {
  const d = new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

const formData = reactive({
  title: '',
  reportDate: getToday(),
  progress: 0,
  summary: '',
  currentWork: '',
  problem: '',
  nextPlan: ''
})

const formRules = {
  title: [{ required: true, message: '请输入报告标题', trigger: 'blur' }],
  reportDate: [{ required: true, message: '请选择报告日期', trigger: 'change' }],
  progress: [{ required: true, message: '请填写当前进度', trigger: 'change' }],
  summary: [{ required: true, message: '请填写阶段概述', trigger: 'blur' }],
  currentWork: [{ required: true, message: '请填写主要工作', trigger: 'blur' }],
  nextPlan: [{ required: true, message: '请填写下一步计划', trigger: 'blur' }]
}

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
  if (num < 0) return 0
  if (num > 100) return 100
  return num
}

const normalizeReport = (row, index) => ({
  id: row.id || row.reportId || index + 1,
  title: row.title || row.reportTitle || '未命名报告',
  reportDate: row.reportDate || row.submitDate || row.createdAt || '-',
  progress: clampProgress(row.progress ?? row.progressPercent),
  submitter: row.submitter || row.author || row.applicant || '-',
  status: row.status || row.reviewStatus || 'pending',
  summary: row.summary || row.description || '',
  currentWork: row.currentWork || row.content || '',
  problem: row.problem || row.risk || '',
  nextPlan: row.nextPlan || row.plan || ''
})

const buildPayload = (status) => ({
  projectId: projectId.value,
  title: formData.title,
  reportDate: formData.reportDate,
  progress: formData.progress,
  summary: formData.summary,
  currentWork: formData.currentWork,
  problem: formData.problem,
  nextPlan: formData.nextPlan,
  status
})

const loadProjectStatus = async () => {
  if (!hasProjectId.value) {
    projectStatus.value = ''
    return
  }

  try {
    const res = await getProjectDetail(projectId.value)
    if (res.code === 200) {
      projectStatus.value = res.data?.status || ''
    }
  } catch (error) {
    projectStatus.value = ''
  }
}

const loadReportList = async () => {
  if (!hasProjectId.value) {
    reportList.value = []
    return
  }

  historyLoading.value = true
  try {
    const res = await getProjectReportList(projectId.value)
    if (res.code === 200) {
      const rawList = Array.isArray(res.data) ? res.data : (res.data?.list || res.data?.records || [])
      reportList.value = rawList.map((item, index) => normalizeReport(item, index))
      return
    }
    throw new Error('接口返回非200')
  } catch (error) {
    reportList.value = []
    ElMessage.error('获取项目进展报告记录失败')
  } finally {
    historyLoading.value = false
  }
}

const handleReset = () => {
  formData.title = ''
  formData.reportDate = getToday()
  formData.progress = 0
  formData.summary = ''
  formData.currentWork = ''
  formData.problem = ''
  formData.nextPlan = ''
  formRef.value?.clearValidate?.()
}

const handleSaveDraft = async () => {
  if (!hasProjectId.value) {
    ElMessage.warning('缺少项目ID，无法保存草稿')
    return
  }
  if (submitBlockedReason.value) {
    ElMessage.warning(submitBlockedReason.value)
    return
  }

  if (!formData.title) {
    ElMessage.warning('请先填写报告标题')
    return
  }

  savingDraft.value = true
  try {
    const res = await createProjectReport(buildPayload('draft'))
    if (res.code === 200) {
      ElMessage.success('草稿保存成功')
      await loadReportList()
      return
    }
    throw new Error('接口返回非200')
  } catch (error) {
    ElMessage.error('草稿保存失败')
  } finally {
    savingDraft.value = false
  }
}

const handleSubmit = async () => {
  if (!hasProjectId.value) {
    ElMessage.warning('缺少项目ID，无法提交进展报告')
    return
  }
  if (submitBlockedReason.value) {
    ElMessage.warning(submitBlockedReason.value)
    return
  }

  submitting.value = true
  try {
    await formRef.value.validate()

    const createRes = await createProjectReport(buildPayload('pending'))
    if (createRes.code !== 200) {
      throw new Error('创建报告失败')
    }

    const reportId = createRes.data?.id || createRes.data?.reportId
    if (reportId) {
      try {
        await submitProjectReport(reportId)
      } catch (submitError) {
        ElMessage.warning('报告已创建，但提交状态同步失败，请刷新后确认')
      }
    }

    ElMessage.success('进展报告提交成功')
    handleReset()
    await loadReportList()
  } catch (error) {
    ElMessage.error('提交失败，请检查表单后重试')
  } finally {
    submitting.value = false
  }
}

const openDetail = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

watch(
  () => route.query.projectId,
  () => {
    handleReset()
    loadReportList()
    loadProjectStatus()
  }
)

onMounted(() => {
  loadReportList()
  loadProjectStatus()
})
</script>

<style scoped>
.report-submit-container {
  padding: 20px;
}

.submit-card,
.history-card {
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.title {
  margin: 0;
  font-size: 20px;
  color: #1f2d3d;
}

.desc {
  margin: 6px 0 0;
  font-size: 13px;
  color: #909399;
}

.history-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.mb-16 {
  margin-bottom: 16px;
}

.submit-form {
  margin-top: 4px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

@media (max-width: 768px) {
  .report-submit-container {
    padding: 12px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
