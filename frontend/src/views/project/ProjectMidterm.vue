<template>
  <div class="project-midterm-container">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span class="title">项目中期检查</span>
        </div>
      </template>
      <el-alert
        v-if="submitBlockedReason"
        :title="submitBlockedReason"
        type="warning"
        :closable="false"
        show-icon
        style="margin: 20px 20px 0"
      />

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="140px"
        class="midterm-form"
      >
        <el-divider content-position="left">项目基本信息</el-divider>

        <el-form-item label="项目名称">
          <el-input v-model="projectInfo.name" disabled />
        </el-form-item>

        <el-form-item label="项目编号">
          <el-input v-model="projectInfo.code" disabled />
        </el-form-item>

        <el-form-item label="项目负责人">
          <el-input v-model="projectInfo.leader" disabled />
        </el-form-item>

        <el-form-item label="立项时间">
          <el-input v-model="projectInfo.approvalDate" disabled />
        </el-form-item>

        <el-form-item label="项目周期">
          <el-input :value="`${projectInfo.startDate} ~ ${projectInfo.endDate}`" disabled />
        </el-form-item>

        <el-divider content-position="left">执行情况</el-divider>

        <el-form-item label="检查时间" prop="checkDate">
          <el-date-picker
            v-model="formData.checkDate"
            type="date"
            placeholder="请选择检查日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="项目进度" prop="progress">
          <el-slider
            v-model="formData.progress"
            :marks="{ 0: '0%', 25: '25%', 50: '50%', 75: '75%', 100: '100%' }"
            :step="5"
            show-input
          />
        </el-form-item>

        <el-form-item label="进度评估" prop="progressStatus">
          <el-radio-group v-model="formData.progressStatus">
            <el-radio value="ahead">超前</el-radio>
            <el-radio value="ontrack">正常</el-radio>
            <el-radio value="delayed">滞后</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="研究工作总结" prop="workSummary">
          <el-input
            v-model="formData.workSummary"
            type="textarea"
            :rows="8"
            placeholder="请详细总结项目启动以来完成的主要研究工作，包括研究方法、实验过程、数据采集等"
            maxlength="3000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="阶段性成果" prop="achievements">
          <el-input
            v-model="formData.achievements"
            type="textarea"
            :rows="6"
            placeholder="请列举已取得的阶段性成果，如发表论文、申请专利、获得奖项等"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="存在的问题" prop="problems">
          <el-input
            v-model="formData.problems"
            type="textarea"
            :rows="5"
            placeholder="请说明项目执行过程中遇到的困难和问题"
            maxlength="1500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="解决措施" prop="solutions">
          <el-input
            v-model="formData.solutions"
            type="textarea"
            :rows="5"
            placeholder="请说明针对上述问题采取或拟采取的解决措施"
            maxlength="1500"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">经费使用情况</el-divider>

        <el-form-item label="总预算">
          <el-input-number :model-value="projectInfo.budget" disabled style="width: 200px" />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="已到账经费" prop="receivedFunds">
          <el-input-number
            v-model="formData.receivedFunds"
            :min="0"
            :precision="2"
            :step="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="已支出经费" prop="spentFunds">
          <el-input-number
            v-model="formData.spentFunds"
            :min="0"
            :precision="2"
            :step="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="经费使用率">
          <el-progress
            :percentage="fundUsageRate"
            :color="getFundUsageColor(fundUsageRate)"
            :stroke-width="20"
          />
        </el-form-item>

        <el-form-item label="经费支出明细" prop="fundDetails">
          <el-table :data="formData.fundDetails" border style="width: 100%">
            <el-table-column prop="category" label="支出科目" width="150">
              <template #default="{ row }">
                <el-select v-model="row.category" placeholder="请选择" size="small">
                  <el-option label="设备费" value="equipment" />
                  <el-option label="材料费" value="materials" />
                  <el-option label="测试化验加工费" value="testing" />
                  <el-option label="差旅费" value="travel" />
                  <el-option label="会议费" value="conference" />
                  <el-option label="劳务费" value="labor" />
                  <el-option label="其他" value="other" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="budgetAmount" label="预算(万元)" width="120">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.budgetAmount"
                  :min="0"
                  :precision="2"
                  size="small"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column prop="spentAmount" label="已支出(万元)" width="120">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.spentAmount"
                  :min="0"
                  :precision="2"
                  size="small"
                  style="width: 100%"
                />
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明">
              <template #default="{ row }">
                <el-input
                  v-model="row.description"
                  placeholder="请输入说明"
                  size="small"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ $index }">
                <el-button
                  type="danger"
                  :icon="Delete"
                  circle
                  size="small"
                  @click="removeFundItem($index)"
                />
              </template>
            </el-table-column>
          </el-table>
          <el-button
            type="primary"
            :icon="Plus"
            plain
            style="margin-top: 10px"
            @click="addFundItem"
          >
            添加支出项
          </el-button>
        </el-form-item>

        <el-form-item label="经费使用说明" prop="fundUsageNote">
          <el-input
            v-model="formData.fundUsageNote"
            type="textarea"
            :rows="4"
            placeholder="请说明经费使用的合理性和规范性"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">下一步工作计划</el-divider>

        <el-form-item label="后续研究计划" prop="futurePlan">
          <el-input
            v-model="formData.futurePlan"
            type="textarea"
            :rows="6"
            placeholder="请说明下一阶段的研究计划和工作安排"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="预期完成时间" prop="expectedCompletionDate">
          <el-date-picker
            v-model="formData.expectedCompletionDate"
            type="date"
            placeholder="请选择预期完成日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="是否需要延期" prop="needExtension">
          <el-radio-group v-model="formData.needExtension">
            <el-radio :value="false">否</el-radio>
            <el-radio :value="true">是</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item v-if="formData.needExtension" label="延期原因" prop="extensionReason">
          <el-input
            v-model="formData.extensionReason"
            type="textarea"
            :rows="4"
            placeholder="请说明需要延期的原因"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">附件材料</el-divider>

        <el-form-item label="检查报告">
          <el-upload
            class="upload-demo"
            :http-request="uploadReportRequest"
            :on-success="handleReportSuccess"
            :on-remove="handleReportRemove"
            :file-list="formData.reportFile"
            :limit="1"
            accept=".pdf,.doc,.docx"
          >
            <el-button type="primary" :icon="Upload">上传检查报告</el-button>
            <template #tip>
              <div class="el-upload__tip">
                只能上传 PDF/Word 文件，且不超过 10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="支撑材料">
          <el-upload
            class="upload-demo"
            :http-request="uploadAttachmentRequest"
            :on-success="handleAttachmentSuccess"
            :on-remove="handleAttachmentRemove"
            :file-list="formData.attachments"
            multiple
            accept=".pdf,.doc,.docx,.xls,.xlsx,.jpg,.png"
          >
            <el-button type="primary" :icon="Upload">上传附件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                可上传阶段性成果证明材料、经费支出凭证等，支持多种格式，单个文件不超过 20MB
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="备注说明">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="其他需要说明的事项"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="form-footer">
          <el-button :disabled="!!submitBlockedReason" @click="handleSaveDraft">保存草稿</el-button>
          <el-button type="primary" :disabled="!!submitBlockedReason" @click="handleSubmit">提交检查</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </div>
      </template>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Upload } from '@element-plus/icons-vue'
import { getProjectDetail, submitMidtermCheck } from '@/api/project'
import { getProjectStatusText, isProjectExecutionBlocked } from '@/utils/ethicsGate'
import {
  createProjectDocumentUploadRequest,
  normalizeProjectDocumentFiles
} from '@/utils/projectDocumentUpload'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const projectId = computed(() => Number(route.params.id || 0))

// 上传地址
const uploadUrl = computed(() => {
  return import.meta.env.VITE_API_BASE_URL + '/api/upload'
})

// 项目信息
const projectInfo = reactive({
  id: 0,
  code: '',
  status: '',
  name: '心血管疾病早期预警系统研究',
  leader: '张三',
  approvalDate: '',
  startDate: '',
  endDate: '',
  budget: 0
})

// 表单数据
const submitBlockedReason = computed(() => {
  if (!isProjectExecutionBlocked(projectInfo.status)) {
    return ''
  }
  return `当前项目状态为“${getProjectStatusText(projectInfo.status)}”，暂不允许提交中期检查`
})

const formData = reactive({
  checkDate: '',
  progress: 50,
  progressStatus: 'ontrack',
  workSummary: '',
  achievements: '',
  problems: '',
  solutions: '',
  receivedFunds: 0,
  spentFunds: 0,
  fundDetails: [
    { category: '', budgetAmount: 0, spentAmount: 0, description: '' }
  ],
  fundUsageNote: '',
  futurePlan: '',
  expectedCompletionDate: '',
  needExtension: false,
  extensionReason: '',
  reportFile: [],
  attachments: [],
  remark: ''
})

const uploadReportRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_midterm_report'
})
const uploadAttachmentRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_midterm_attachment'
})

// 表单验证规则
const formRules = {
  checkDate: [
    { required: true, message: '请选择检查日期', trigger: 'change' }
  ],
  progress: [
    { required: true, message: '请设置项目进度', trigger: 'blur' }
  ],
  progressStatus: [
    { required: true, message: '请选择进度评估', trigger: 'change' }
  ],
  workSummary: [
    { required: true, message: '请输入研究工作总结', trigger: 'blur' }
  ],
  achievements: [
    { required: true, message: '请输入阶段性成果', trigger: 'blur' }
  ],
  receivedFunds: [
    { required: true, message: '请输入已到账经费', trigger: 'blur' }
  ],
  spentFunds: [
    { required: true, message: '请输入已支出经费', trigger: 'blur' }
  ],
  fundUsageNote: [
    { required: true, message: '请输入经费使用说明', trigger: 'blur' }
  ],
  futurePlan: [
    { required: true, message: '请输入后续研究计划', trigger: 'blur' }
  ],
  expectedCompletionDate: [
    { required: true, message: '请选择预期完成时间', trigger: 'change' }
  ]
}

// 计算经费使用率
const fundUsageRate = computed(() => {
  if (formData.receivedFunds === 0) return 0
  return Math.round((formData.spentFunds / formData.receivedFunds) * 100)
})

const fetchProjectInfo = async () => {
  if (!projectId.value) {
    ElMessage.error('无效的项目ID')
    return
  }

  try {
    const response = await getProjectDetail(projectId.value)
    if (response.code !== 200 || !response.data) {
      ElMessage.error('加载项目信息失败')
      return
    }

    const data = response.data
    projectInfo.id = Number(data.id || projectId.value)
    projectInfo.code = data.code || data.projectCode || ''
    projectInfo.name = data.name || data.projectName || ''
    projectInfo.leader = data.leader || ''
    projectInfo.status = data.status || ''
    projectInfo.approvalDate = data.approvalDate || data.applyDate || ''
    projectInfo.startDate = data.startDate || ''
    projectInfo.endDate = data.endDate || ''
    projectInfo.budget = Number(data.budget ?? data.totalBudget ?? 0)

    formData.progress = Number(data.progress ?? formData.progress)
    formData.progressStatus = data.progressStatus || formData.progressStatus
    formData.receivedFunds = Number(data.received ?? formData.receivedFunds)
    formData.spentFunds = Number(data.spent ?? formData.spentFunds)
    formData.expectedCompletionDate = formData.expectedCompletionDate || projectInfo.endDate
  } catch (error) {
    console.error('加载项目信息失败:', error)
    ElMessage.error('加载项目信息失败')
  }
}

// 获取经费使用率颜色
const getFundUsageColor = (rate) => {
  if (rate >= 90) return '#f56c6c'
  if (rate >= 70) return '#e6a23c'
  if (rate >= 50) return '#2c80ff'
  return '#67c23a'
}

// 添加经费支出项
const addFundItem = () => {
  formData.fundDetails.push({ category: '', budgetAmount: 0, spentAmount: 0, description: '' })
}

// 删除经费支出项
const removeFundItem = (index) => {
  if (formData.fundDetails.length > 1) {
    formData.fundDetails.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个支出项')
  }
}

// 检查报告上传成功
const handleReportSuccess = (response, file, fileList) => {
  formData.reportFile = fileList
  ElMessage.success('检查报告上传成功')
}

// 检查报告删除
const handleReportRemove = (file, fileList) => {
  formData.reportFile = fileList
}

// 附件上传成功
const handleAttachmentSuccess = (response, file, fileList) => {
  formData.attachments = fileList
  ElMessage.success('附件上传成功')
}

// 附件删除
const handleAttachmentRemove = (file, fileList) => {
  formData.attachments = fileList
}

const buildMidtermPayload = () => ({
  projectId: projectInfo.id,
  checkDate: formData.checkDate,
  progress: Number(formData.progress || 0),
  progressStatus: formData.progressStatus,
  workSummary: formData.workSummary,
  achievements: formData.achievements,
  problems: formData.problems,
  solutions: formData.solutions,
  receivedFunds: Number(formData.receivedFunds || 0),
  spentFunds: Number(formData.spentFunds || 0),
  fundDetails: formData.fundDetails,
  fundUsageNote: formData.fundUsageNote,
  futurePlan: formData.futurePlan,
  expectedCompletionDate: formData.expectedCompletionDate,
  needExtension: Boolean(formData.needExtension),
  extensionReason: formData.extensionReason,
  reportFile: normalizeProjectDocumentFiles(formData.reportFile),
  attachments: normalizeProjectDocumentFiles(formData.attachments),
  remark: formData.remark
})

// 保存草稿
const handleSaveDraft = async () => {
  if (submitBlockedReason.value) {
    ElMessage.warning(submitBlockedReason.value)
    return
  }
  ElMessage.info('中期检查暂不支持草稿，请直接提交')
  return
  try {
    // TODO: 调用保存草稿API
    ElMessage.success('草稿保存成功')
  } catch (error) {
    ElMessage.error('草稿保存失败')
  }
}

// 提交检查
const handleSubmit = async () => {
  try {
    if (submitBlockedReason.value) {
      ElMessage.warning(submitBlockedReason.value)
      return
    }
    await formRef.value.validate()

    await ElMessageBox.confirm(
      '确认提交中期检查报告？提交后将进入审核流程。',
      '提示',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await submitMidtermCheck(buildMidtermPayload())
    if (response.code !== 200) {
      ElMessage.error(response.message || '提交失败，请重试')
      return
    }

    ElMessage.success('中期检查报告提交成功')
    router.back()
    return

    await ElMessageBox.confirm(
      '确认提交中期检查报告？提交后将进入审核流程。',
      '提示',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // TODO: 调用提交API
    ElMessage.success('中期检查报告提交成功')
    router.back()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败，请重试')
    }
  }
}

// 取消
const handleCancel = () => {
  router.back()
}

onMounted(() => {
  fetchProjectInfo()
})
</script>

<style scoped>
.project-midterm-container {
  padding: 0;
}

.form-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 18px;
  font-weight: 600;
  color: #1a3a5f;
}

.midterm-form {
  padding: 20px 40px;
}

.form-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .midterm-form {
    padding: 20px 10px;
  }
}
</style>
