<template>
  <div class="project-finish-container">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span class="title">项目结题申请</span>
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
        class="finish-form"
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

        <el-form-item label="计划完成时间">
          <el-input v-model="projectInfo.endDate" disabled />
        </el-form-item>

        <el-form-item label="实际完成时间" prop="actualEndDate">
          <el-date-picker
            v-model="formData.actualEndDate"
            type="date"
            placeholder="请选择实际完成日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-divider content-position="left">研究工作总结</el-divider>

        <el-form-item label="研究目标完成情况" prop="objectiveCompletion">
          <el-input
            v-model="formData.objectiveCompletion"
            type="textarea"
            :rows="6"
            placeholder="请对照立项时的研究目标，逐项说明完成情况"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="研究内容完成情况" prop="contentCompletion">
          <el-input
            v-model="formData.contentCompletion"
            type="textarea"
            :rows="8"
            placeholder="请详细总结项目执行期间完成的主要研究内容和工作"
            maxlength="3000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="主要研究方法" prop="researchMethods">
          <el-input
            v-model="formData.researchMethods"
            type="textarea"
            :rows="5"
            placeholder="请说明项目采用的主要研究方法和技术路线"
            maxlength="1500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="主要研究结论" prop="conclusions">
          <el-input
            v-model="formData.conclusions"
            type="textarea"
            :rows="6"
            placeholder="请总结项目的主要研究结论和发现"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">研究成果</el-divider>

        <el-form-item label="论文发表情况" prop="papers">
          <div class="achievement-list">
            <div v-for="(paper, index) in formData.papers" :key="index" class="achievement-item">
              <el-input
                v-model="paper.title"
                placeholder="论文标题"
                style="width: 300px; margin-right: 10px"
              />
              <el-input
                v-model="paper.journal"
                placeholder="期刊名称"
                style="width: 200px; margin-right: 10px"
              />
              <el-select
                v-model="paper.level"
                placeholder="级别"
                style="width: 120px; margin-right: 10px"
              >
                <el-option label="SCI" value="sci" />
                <el-option label="EI" value="ei" />
                <el-option label="核心期刊" value="core" />
                <el-option label="其他" value="other" />
              </el-select>
              <el-button
                type="danger"
                :icon="Delete"
                circle
                size="small"
                @click="removePaper(index)"
              />
            </div>
            <el-button type="primary" :icon="Plus" plain @click="addPaper">
              添加论文
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="专利申请情况" prop="patents">
          <div class="achievement-list">
            <div v-for="(patent, index) in formData.patents" :key="index" class="achievement-item">
              <el-input
                v-model="patent.name"
                placeholder="专利名称"
                style="width: 300px; margin-right: 10px"
              />
              <el-select
                v-model="patent.type"
                placeholder="专利类型"
                style="width: 150px; margin-right: 10px"
              >
                <el-option label="发明专利" value="invention" />
                <el-option label="实用新型" value="utility" />
                <el-option label="外观设计" value="design" />
              </el-select>
              <el-select
                v-model="patent.status"
                placeholder="状态"
                style="width: 120px; margin-right: 10px"
              >
                <el-option label="已授权" value="granted" />
                <el-option label="申请中" value="pending" />
              </el-select>
              <el-button
                type="danger"
                :icon="Delete"
                circle
                size="small"
                @click="removePatent(index)"
              />
            </div>
            <el-button type="primary" :icon="Plus" plain @click="addPatent">
              添加专利
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="获奖情况" prop="awards">
          <div class="achievement-list">
            <div v-for="(award, index) in formData.awards" :key="index" class="achievement-item">
              <el-input
                v-model="award.name"
                placeholder="奖项名称"
                style="width: 300px; margin-right: 10px"
              />
              <el-select
                v-model="award.level"
                placeholder="级别"
                style="width: 150px; margin-right: 10px"
              >
                <el-option label="国家级" value="national" />
                <el-option label="省部级" value="provincial" />
                <el-option label="市厅级" value="municipal" />
                <el-option label="其他" value="other" />
              </el-select>
              <el-input
                v-model="award.rank"
                placeholder="排名"
                style="width: 100px; margin-right: 10px"
              />
              <el-button
                type="danger"
                :icon="Delete"
                circle
                size="small"
                @click="removeAward(index)"
              />
            </div>
            <el-button type="primary" :icon="Plus" plain @click="addAward">
              添加获奖
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="其他成果" prop="otherAchievements">
          <el-input
            v-model="formData.otherAchievements"
            type="textarea"
            :rows="4"
            placeholder="如著作、软件著作权、成果转化、人才培养等"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">经费决算</el-divider>

        <el-form-item label="总预算">
          <el-input-number :model-value="projectInfo.budget" disabled style="width: 200px" />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="实际到账" prop="totalReceived">
          <el-input-number
            v-model="formData.totalReceived"
            :min="0"
            :precision="2"
            :step="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="实际支出" prop="totalSpent">
          <el-input-number
            v-model="formData.totalSpent"
            :min="0"
            :precision="2"
            :step="1"
            style="width: 200px"
          />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="结余金额">
          <el-input-number
            :model-value="balanceAmount"
            disabled
            style="width: 200px"
          />
          <span style="margin-left: 10px">万元</span>
        </el-form-item>

        <el-form-item label="经费支出汇总" prop="fundSummary">
          <el-table :data="formData.fundSummary" border style="width: 100%" show-summary>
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
            <el-table-column prop="actualAmount" label="实际支出(万元)" width="140">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.actualAmount"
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
            placeholder="请说明经费使用的合理性、规范性和效益"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">项目评价</el-divider>

        <el-form-item label="创新性评价" prop="innovationEvaluation">
          <el-input
            v-model="formData.innovationEvaluation"
            type="textarea"
            :rows="4"
            placeholder="请评价项目的创新性和学术价值"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="应用价值评价" prop="applicationValue">
          <el-input
            v-model="formData.applicationValue"
            type="textarea"
            :rows="4"
            placeholder="请评价项目的应用价值和社会效益"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="存在的不足" prop="limitations">
          <el-input
            v-model="formData.limitations"
            type="textarea"
            :rows="3"
            placeholder="请说明项目存在的不足和改进方向"
            maxlength="800"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">附件材料</el-divider>

        <el-form-item label="结题报告" prop="finalReport">
          <el-upload
            class="upload-demo"
            :http-request="uploadFinalReportRequest"
            :on-success="handleReportSuccess"
            :on-remove="handleReportRemove"
            :file-list="formData.finalReport"
            :limit="1"
            accept=".pdf,.doc,.docx"
          >
            <el-button type="primary" :icon="Upload">上传结题报告</el-button>
            <template #tip>
              <div class="el-upload__tip">
                只能上传 PDF/Word 文件，且不超过 20MB
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="成果证明材料">
          <el-upload
            class="upload-demo"
            :http-request="uploadAchievementRequest"
            :on-success="handleAchievementSuccess"
            :on-remove="handleAchievementRemove"
            :file-list="formData.achievementFiles"
            multiple
            accept=".pdf,.doc,.docx,.jpg,.png"
          >
            <el-button type="primary" :icon="Upload">上传成果材料</el-button>
            <template #tip>
              <div class="el-upload__tip">
                如论文首页、专利证书、获奖证书等，支持多种格式
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="经费决算表">
          <el-upload
            class="upload-demo"
            :http-request="uploadFinancialRequest"
            :on-success="handleFinancialSuccess"
            :on-remove="handleFinancialRemove"
            :file-list="formData.financialFiles"
            multiple
            accept=".pdf,.xls,.xlsx"
          >
            <el-button type="primary" :icon="Upload">上传决算表</el-button>
            <template #tip>
              <div class="el-upload__tip">
                请上传经费决算表及相关凭证
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="其他附件">
          <el-upload
            class="upload-demo"
            :http-request="uploadOtherRequest"
            :on-success="handleOtherSuccess"
            :on-remove="handleOtherRemove"
            :file-list="formData.otherFiles"
            multiple
          >
            <el-button type="primary" :icon="Upload">上传附件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                其他需要提交的材料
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
          <el-button type="primary" :disabled="!!submitBlockedReason" @click="handleSubmit">提交结题</el-button>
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
import { getProjectDetail, submitProjectFinish } from '@/api/project'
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
  name: '',
  leader: '',
  approvalDate: '',
  endDate: '',
  budget: 0
})

// 表单数据
const submitBlockedReason = computed(() => {
  if (!isProjectExecutionBlocked(projectInfo.status)) {
    return ''
  }
  return `当前项目状态为“${getProjectStatusText(projectInfo.status)}”，暂不允许提交结题申请`
})

const formData = reactive({
  actualEndDate: '',
  objectiveCompletion: '',
  contentCompletion: '',
  researchMethods: '',
  conclusions: '',
  papers: [{ title: '', journal: '', level: '' }],
  patents: [{ name: '', type: '', status: '' }],
  awards: [{ name: '', level: '', rank: '' }],
  otherAchievements: '',
  totalReceived: 0,
  totalSpent: 0,
  fundSummary: [
    { category: '', budgetAmount: 0, actualAmount: 0, description: '' }
  ],
  fundUsageNote: '',
  innovationEvaluation: '',
  applicationValue: '',
  limitations: '',
  finalReport: [],
  achievementFiles: [],
  financialFiles: [],
  otherFiles: [],
  remark: ''
})

const uploadFinalReportRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_finish_report'
})
const uploadAchievementRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_finish_achievement'
})
const uploadFinancialRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_finish_financial'
})
const uploadOtherRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_finish_attachment'
})

// 表单验证规则
const formRules = {
  actualEndDate: [
    { required: true, message: '请选择实际完成时间', trigger: 'change' }
  ],
  objectiveCompletion: [
    { required: true, message: '请输入研究目标完成情况', trigger: 'blur' }
  ],
  contentCompletion: [
    { required: true, message: '请输入研究内容完成情况', trigger: 'blur' }
  ],
  researchMethods: [
    { required: true, message: '请输入主要研究方法', trigger: 'blur' }
  ],
  conclusions: [
    { required: true, message: '请输入主要研究结论', trigger: 'blur' }
  ],
  totalReceived: [
    { required: true, message: '请输入实际到账金额', trigger: 'blur' }
  ],
  totalSpent: [
    { required: true, message: '请输入实际支出金额', trigger: 'blur' }
  ],
  fundUsageNote: [
    { required: true, message: '请输入经费使用说明', trigger: 'blur' }
  ],
  innovationEvaluation: [
    { required: true, message: '请输入创新性评价', trigger: 'blur' }
  ],
  applicationValue: [
    { required: true, message: '请输入应用价值评价', trigger: 'blur' }
  ]
}

// 计算结余金额
const balanceAmount = computed(() => {
  return (formData.totalReceived - formData.totalSpent).toFixed(2)
})

const sanitizeArrayItems = (items = [], fields = []) => {
  if (!Array.isArray(items)) return []
  return items
    .map((item) => {
      const normalized = {}
      fields.forEach((field) => {
        normalized[field] = item?.[field] || ''
      })
      return normalized
    })
    .filter(item => fields.some(field => String(item[field] || '').trim()))
}

const buildFinishPayload = () => {
  return {
    projectId: projectInfo.id,
    actualEndDate: formData.actualEndDate,
    objectiveCompletion: formData.objectiveCompletion,
    contentCompletion: formData.contentCompletion,
    researchMethods: formData.researchMethods,
    conclusions: formData.conclusions,
    papers: sanitizeArrayItems(formData.papers, ['title', 'journal', 'level']),
    patents: sanitizeArrayItems(formData.patents, ['name', 'type', 'status']),
    awards: sanitizeArrayItems(formData.awards, ['name', 'level', 'rank']),
    otherAchievements: formData.otherAchievements,
    achievements: formData.otherAchievements || formData.objectiveCompletion,
    totalReceived: Number(formData.totalReceived || 0),
    totalSpent: Number(formData.totalSpent || 0),
    fundSummary: formData.fundSummary,
    fundUsageNote: formData.fundUsageNote,
    innovationEvaluation: formData.innovationEvaluation,
    applicationValue: formData.applicationValue,
    limitations: formData.limitations,
    finalReport: normalizeProjectDocumentFiles(formData.finalReport),
    achievementFiles: normalizeProjectDocumentFiles(formData.achievementFiles),
    financialFiles: normalizeProjectDocumentFiles(formData.financialFiles),
    otherFiles: normalizeProjectDocumentFiles(formData.otherFiles),
    remark: formData.remark
  }
}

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
    projectInfo.status = data.status || ''
    projectInfo.name = data.name || data.projectName || ''
    projectInfo.leader = data.leader || ''
    projectInfo.approvalDate = data.approvalDate || data.applyDate || ''
    projectInfo.endDate = data.endDate || ''
    projectInfo.budget = Number(data.budget ?? data.totalBudget ?? 0)

    formData.totalReceived = Number(data.received ?? 0)
    formData.totalSpent = Number(data.spent ?? 0)
  } catch (error) {
    console.error('加载项目信息失败:', error)
    ElMessage.error('加载项目信息失败')
  }
}

// 添加论文
const addPaper = () => {
  formData.papers.push({ title: '', journal: '', level: '' })
}

// 删除论文
const removePaper = (index) => {
  if (formData.papers.length > 1) {
    formData.papers.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一项')
  }
}

// 添加专利
const addPatent = () => {
  formData.patents.push({ name: '', type: '', status: '' })
}

// 删除专利
const removePatent = (index) => {
  if (formData.patents.length > 1) {
    formData.patents.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一项')
  }
}

// 添加获奖
const addAward = () => {
  formData.awards.push({ name: '', level: '', rank: '' })
}

// 删除获奖
const removeAward = (index) => {
  if (formData.awards.length > 1) {
    formData.awards.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一项')
  }
}

// 添加经费支出项
const addFundItem = () => {
  formData.fundSummary.push({ category: '', budgetAmount: 0, actualAmount: 0, description: '' })
}

// 删除经费支出项
const removeFundItem = (index) => {
  if (formData.fundSummary.length > 1) {
    formData.fundSummary.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个支出项')
  }
}

// 结题报告上传成功
const handleReportSuccess = (response, file, fileList) => {
  formData.finalReport = fileList
  ElMessage.success('结题报告上传成功')
}

// 结题报告删除
const handleReportRemove = (file, fileList) => {
  formData.finalReport = fileList
}

// 成果材料上传成功
const handleAchievementSuccess = (response, file, fileList) => {
  formData.achievementFiles = fileList
  ElMessage.success('成果材料上传成功')
}

// 成果材料删除
const handleAchievementRemove = (file, fileList) => {
  formData.achievementFiles = fileList
}

// 决算表上传成功
const handleFinancialSuccess = (response, file, fileList) => {
  formData.financialFiles = fileList
  ElMessage.success('决算表上传成功')
}

// 决算表删除
const handleFinancialRemove = (file, fileList) => {
  formData.financialFiles = fileList
}

// 其他附件上传成功
const handleOtherSuccess = (response, file, fileList) => {
  formData.otherFiles = fileList
  ElMessage.success('附件上传成功')
}

// 其他附件删除
const handleOtherRemove = (file, fileList) => {
  formData.otherFiles = fileList
}

// 保存草稿
const handleSaveDraft = async () => {
  if (submitBlockedReason.value) {
    ElMessage.warning(submitBlockedReason.value)
    return
  }
  ElMessage.info('结题申请暂不支持草稿，请直接提交')
}

// 提交结题
const handleSubmit = async () => {
  try {
    if (submitBlockedReason.value) {
      ElMessage.warning(submitBlockedReason.value)
      return
    }
    await formRef.value.validate()

    await ElMessageBox.confirm(
      '确认提交结题申请？提交后将进入审核流程。',
      '提示',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await submitProjectFinish(buildFinishPayload())
    if (response.code !== 200) {
      ElMessage.error(response.message || '提交失败，请重试')
      return
    }

    ElMessage.success('结题申请提交成功')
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
.project-finish-container {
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

.finish-form {
  padding: 20px 40px;
}

.achievement-list {
  width: 100%;
}

.achievement-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.form-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .finish-form {
    padding: 20px 10px;
  }

  .achievement-item {
    flex-wrap: wrap;
  }

  .achievement-item .el-input,
  .achievement-item .el-select {
    width: 100% !important;
    margin-bottom: 8px;
  }
}
</style>
