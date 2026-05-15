<template>
  <div class="project-review-container">
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <span class="title">项目审核</span>
          <el-tag :type="getStatusType(reviewData.status)" size="large">
            {{ getStatusText(reviewData.status, reviewData.statusLabel) }}
          </el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目名称" :span="2">{{ reviewData.projectName }}</el-descriptions-item>
        <el-descriptions-item label="项目编号">{{ reviewData.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">
          <el-tag :type="getTypeTagType(reviewData.projectType)">{{ getTypeText(reviewData.projectType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="项目负责人">{{ reviewData.leader }}</el-descriptions-item>
        <el-descriptions-item label="所属科室">{{ reviewData.department }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ reviewData.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="预算金额">{{ reviewData.budget }} 万元</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-alert
      v-if="reviewData.status === 'applying' || reviewData.status === 'pending'"
      :title="reviewStageText"
      :type="reviewData.status === 'applying' ? 'info' : 'warning'"
      :closable="false"
      show-icon
      style="margin: 20px 0"
    />

    <el-card class="tabs-card">
      <template #header>
        <span class="card-title">审核历史</span>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="item in reviewData.reviewHistory"
          :key="item.id"
          :timestamp="item.date"
          :type="item.type"
          placement="top"
        >
          <el-card>
            <div class="history-header">
              <span class="reviewer">{{ item.reviewer }}</span>
              <el-tag v-if="item.reviewStage" size="small" type="info">{{ getReviewStageText(item.reviewStage) }}</el-tag>
              <el-tag :type="getReviewResultType(item.result)" size="small">{{ item.result }}</el-tag>
            </div>
            <p class="history-comment">{{ item.comment }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <el-alert
      v-if="reviewData.status === 'applying' || reviewData.status === 'pending'"
      :title="reviewStageText"
      :type="reviewData.status === 'applying' ? 'info' : 'warning'"
      :closable="false"
      show-icon
      style="margin: 20px 0"
    />

    <el-card v-if="canReview" class="review-card">
      <template #header>
        <span class="card-title">{{ reviewCardTitle }}</span>
      </template>

      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px" class="review-form">
        <el-form-item label="审核结果" prop="result">
          <el-radio-group v-model="formData.result">
            <el-radio value="approved">通过</el-radio>
            <el-radio value="rejected">驳回</el-radio>
            <el-radio value="revise">需修改</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="审核意见" prop="comment">
          <el-input v-model="formData.comment" type="textarea" :rows="6" placeholder="请输入审核意见" maxlength="1000" show-word-limit />
        </el-form-item>

        <el-form-item v-if="formData.result === 'approved' && isManagerReview" label="项目编号" prop="projectCode">
          <el-input v-model="formData.projectCode" placeholder="请输入项目编号" style="width: 300px" />
        </el-form-item>

        <el-form-item v-if="formData.result === 'approved' && isManagerReview" label="批准预算" prop="approvedBudget">
          <el-input-number v-model="formData.approvedBudget" :min="0" :precision="2" :step="1" style="width: 200px" />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item v-if="formData.result === 'revise'" label="修改要求" prop="reviseRequirement">
          <el-input v-model="formData.reviseRequirement" type="textarea" :rows="4" placeholder="请输入修改要求" maxlength="800" show-word-limit />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmitReview">提交审核</el-button>
          <el-button @click="handleCancel">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reviewProject, getProjectDetail } from '@/api/project'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import { getProjectStatusDisplayText } from '@/utils/ethicsGate'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const userStore = useUserStore()
const permStore = usePermissionStore()

const currentRole = computed(() => userStore.userRole)
const isDeptReview = computed(() => currentRole.value === 'department_head' && reviewData.status === 'applying')
const isManagerReview = computed(() => currentRole.value === 'research_manager' && reviewData.status === 'pending')
const canReview = computed(() => permStore.canReviewProject && (isDeptReview.value || isManagerReview.value))
const reviewStageText = computed(() => {
  if (reviewData.status === 'applying') {
    return '当前项目处于科室主任初审阶段，请先完成初审。'
  }
  if (reviewData.status === 'pending') {
    return '当前项目已通过科室主任初审，正在等待科研管理人员审核。伦理和财务模块将在科研管理人员审核通过后开放。'
  }
  return ''
})
const reviewCardTitle = computed(() => {
  if (isDeptReview.value) return '科室主任初审'
  if (isManagerReview.value) return '科研管理人员审核'
  return '项目审核'
})

const reviewData = reactive({
  id: route.params.id || 1,
  projectName: 'Sample Project',
  projectCode: '',
  projectType: 'national',
  leader: 'Zhang San',
  department: 'Cardiology',
  applyDate: '2024-01-10',
  budget: 150,
  status: 'applying',
  statusLabel: '',
  background: `Sample background text.`,
  objectives: `1. Objective one
2. Objective two
3. Objective three
4. Objective four`,
  content: `Sample research content.`,
  innovation: `1. Innovation one
2. Innovation two
3. Innovation three`,
  expectedResults: `1. Paper one
2. Patent two
3. Software three`,
  members: [
    { name: 'Zhang San', title: 'Chief Physician', role: 'PI' },
    { name: 'Li Si', title: 'Associate Chief Physician', role: 'Clinical Research' },
    { name: 'Wang Wu', title: 'Attending Physician', role: 'Data Collection' }
  ],
  budgetDetails: [
    { category: 'Equipment', amount: 50, description: 'Servers and workstations' },
    { category: 'Materials', amount: 30, description: 'Experimental consumables' },
    { category: 'Testing', amount: 20, description: 'Data analysis services' },
    { category: 'Travel', amount: 15, description: 'Academic exchange' },
    { category: 'Conference', amount: 10, description: 'Academic meetings' },
    { category: 'Labor', amount: 20, description: 'Research assistants' },
    { category: 'Other', amount: 5, description: 'Other expenses' }
  ],
  attachments: [
    { id: 1, name: 'application.pdf', size: '2.5MB', uploadDate: '2024-01-10 10:30' },
    { id: 2, name: 'protocol.docx', size: '3.8MB', uploadDate: '2024-01-10 11:15' }
  ],
  reviewHistory: [
    {
      id: 1,
      date: '2024-01-11 14:30',
      reviewer: 'Department Head',
      reviewStage: 'applying',
      result: '通过',
      comment: 'The project direction is clear and innovative.',
      type: 'success'
    }
  ]
})

const formData = reactive({
  result: '',
  comment: '',
  projectCode: '',
  approvedBudget: reviewData.budget,
  reviseRequirement: ''
})

const formRules = {
  result: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  comment: [{ required: true, message: '请输入审核意见', trigger: 'blur' }],
  projectCode: [{ required: true, message: '请输入项目编号', trigger: 'blur' }],
  approvedBudget: [{ required: true, message: '请输入批准预算', trigger: 'blur' }],
  reviseRequirement: [{ required: true, message: '请输入修改要求', trigger: 'blur' }]
}

const getStatusType = (status) => {
  const map = {
    applying: 'warning',
    pending: 'warning',
    approved: 'success',
    processing: 'success',
    rejected: 'danger',
    terminated: 'danger',
    revise: 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status, statusLabel) => getProjectStatusDisplayText(status, statusLabel)

const getReviewStageText = (stage) => {
  const map = {
    applying: '待科室主任初审',
    pending: '待科研管理人员审核'
  }
  return map[stage] || stage || '-'
}

const getTypeTagType = (type) => {
  const map = {
    national: 'danger',
    provincial: 'warning',
    municipal: '',
    hospital: 'info'
  }
  return map[type] || 'info'
}

const getTypeText = (type) => {
  const map = {
    national: '国家级',
    provincial: '省级',
    municipal: '市级',
    hospital: '院级'
  }
  return map[type] || type
}

const getReviewResultType = (result) => {
  const map = {
    '通过': 'success',
    '驳回': 'danger',
    '需修改': 'warning'
  }
  return map[result] || 'info'
}

const handleDownload = (row) => {
  ElMessage.success(`已下载：${row.name}`)
}

const handleSubmitReview = async () => {
  try {
    await formRef.value?.validate()
    const resultText = {
      approved: '通过',
      rejected: '驳回',
      revise: '需修改'
    }[formData.result]

    await ElMessageBox.confirm(`确认提交本次审核结果：${resultText}？`, '提交确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await reviewProject(reviewData.id, {
      result: formData.result,
      comment: formData.comment,
      projectCode: formData.projectCode,
      approvedBudget: formData.approvedBudget,
      reviseRequirement: formData.reviseRequirement
    })

    if (response.code === 200) {
      ElMessage.success('审核提交成功')
      router.back()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('提交审核失败:', error)
      ElMessage.error('提交审核失败')
    }
  }
}

const handleCancel = () => {
  router.back()
}

const loadProjectData = async () => {
  try {
    const response = await getProjectDetail(route.params.id)
    if (response.code === 200 && response.data) {
      const data = response.data
      reviewData.projectName = data.name || reviewData.projectName
      reviewData.projectCode = data.code || reviewData.projectCode
      formData.projectCode = data.code || formData.projectCode || reviewData.projectCode
      reviewData.projectType = data.type || reviewData.projectType
      reviewData.leader = data.leader || reviewData.leader
      reviewData.department = data.department || reviewData.department
      reviewData.applyDate = data.applyDate || reviewData.applyDate
      reviewData.budget = data.budget ?? reviewData.budget
      reviewData.background = data.background || reviewData.background
      reviewData.objectives = data.objectives || reviewData.objectives
      reviewData.content = data.content || reviewData.content
      reviewData.innovation = data.innovation || reviewData.innovation
      reviewData.expectedResults = data.expectedResults || reviewData.expectedResults
      if (data.members && data.members.length > 0) reviewData.members = data.members
      if (data.budgetDetails && data.budgetDetails.length > 0) reviewData.budgetDetails = data.budgetDetails
      if (data.reviewHistory) reviewData.reviewHistory = data.reviewHistory
      if (data.status) reviewData.status = data.status
      if (data.statusLabel) reviewData.statusLabel = data.statusLabel
      formData.approvedBudget = data.approvedBudget ?? data.budget ?? reviewData.budget
    }
  } catch (error) {
    console.error('加载项目审核信息失败:', error)
  }
}

onMounted(() => {
  loadProjectData()
})
</script>

<style scoped>
.project-review-container {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card-header,
.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.title,
.card-title,
.reviewer {
  font-weight: 600;
}

.history-comment {
  margin: 12px 0 0;
  white-space: pre-wrap;
}

.review-form {
  max-width: 900px;
}
</style>
