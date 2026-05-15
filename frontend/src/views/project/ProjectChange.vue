<template>
  <div class="project-change-container">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span class="title">项目变更申请</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="change-form"
      >
        <el-divider content-position="left">基本信息</el-divider>

        <el-form-item label="项目名称">
          <el-input v-model="projectInfo.name" disabled />
        </el-form-item>

        <el-form-item label="项目编号">
          <el-input v-model="projectInfo.code" disabled />
        </el-form-item>

        <el-form-item label="项目负责人">
          <el-input v-model="projectInfo.leader" disabled />
        </el-form-item>

        <el-divider content-position="left">变更内容</el-divider>

        <el-form-item label="变更类型" prop="changeType">
          <el-select
            v-model="formData.changeType"
            placeholder="请选择变更类型"
            style="width: 100%"
            @change="handleChangeTypeChange"
          >
            <el-option label="人员变更" value="personnel" />
            <el-option label="预算调整" value="budget" />
            <el-option label="研究内容调整" value="content" />
            <el-option label="项目延期" value="extension" />
            <el-option label="其他变更" value="other" />
          </el-select>
        </el-form-item>

        <!-- 人员变更 -->
        <div v-if="formData.changeType === 'personnel'" class="change-detail">
          <el-form-item label="变更方式" prop="personnelChangeType">
            <el-radio-group v-model="formData.personnelChangeType">
              <el-radio value="add">新增成员</el-radio>
              <el-radio value="remove">移除成员</el-radio>
              <el-radio value="replace">更换成员</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item
            v-if="formData.personnelChangeType === 'add'"
            label="新增成员"
            prop="newMembers"
          >
            <div class="members-list">
              <div v-for="(member, index) in formData.newMembers" :key="index" class="member-item">
                <el-input
                  v-model="member.name"
                  placeholder="姓名"
                  style="width: 150px; margin-right: 10px"
                />
                <el-input
                  v-model="member.title"
                  placeholder="职称"
                  style="width: 120px; margin-right: 10px"
                />
                <el-input
                  v-model="member.role"
                  placeholder="项目分工"
                  style="width: 200px; margin-right: 10px"
                />
                <el-button
                  type="danger"
                  :icon="Delete"
                  circle
                  size="small"
                  @click="removeNewMember(index)"
                />
              </div>
              <el-button type="primary" :icon="Plus" plain @click="addNewMember">
                添加成员
              </el-button>
            </div>
          </el-form-item>

          <el-form-item
            v-if="formData.personnelChangeType === 'remove'"
            label="移除成员"
            prop="removedMembers"
          >
            <el-select
              v-model="formData.removedMembers"
              multiple
              placeholder="请选择要移除的成员"
              style="width: 100%"
            >
              <el-option
                v-for="member in projectMembers"
                :key="member.id"
                :label="`${member.name} - ${member.role}`"
                :value="member.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item
            v-if="formData.personnelChangeType === 'replace'"
            label="原成员"
            prop="originalMember"
          >
            <el-select
              v-model="formData.originalMember"
              placeholder="请选择要更换的成员"
              style="width: 100%"
            >
              <el-option
                v-for="member in projectMembers"
                :key="member.id"
                :label="`${member.name} - ${member.role}`"
                :value="member.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item
            v-if="formData.personnelChangeType === 'replace'"
            label="新成员"
            prop="replacementMember"
          >
            <el-input
              v-model="formData.replacementMember.name"
              placeholder="姓名"
              style="width: 150px; margin-right: 10px"
            />
            <el-input
              v-model="formData.replacementMember.title"
              placeholder="职称"
              style="width: 120px; margin-right: 10px"
            />
            <el-input
              v-model="formData.replacementMember.role"
              placeholder="项目分工"
              style="width: 200px"
            />
          </el-form-item>
        </div>

        <!-- 预算调整 -->
        <div v-if="formData.changeType === 'budget'" class="change-detail">
          <el-form-item label="当前总预算">
            <el-input-number
              :model-value="projectInfo.budget"
              disabled
              style="width: 200px"
            />
            <span style="margin-left: 10px">万元</span>
          </el-form-item>

          <el-form-item label="调整后总预算" prop="newTotalBudget">
            <el-input-number
              v-model="formData.newTotalBudget"
              :min="0"
              :precision="2"
              :step="1"
              style="width: 200px"
            />
            <span style="margin-left: 10px">万元</span>
          </el-form-item>

          <el-form-item label="预算调整明细" prop="budgetAdjustments">
            <el-table :data="formData.budgetAdjustments" border style="width: 100%">
              <el-table-column prop="category" label="支出科目" width="180">
                <template #default="{ row }">
                  <el-select v-model="row.category" placeholder="请选择">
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
              <el-table-column prop="originalAmount" label="原预算(万元)" width="130">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.originalAmount"
                    :min="0"
                    :precision="2"
                    size="small"
                    style="width: 100%"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="newAmount" label="调整后(万元)" width="130">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.newAmount"
                    :min="0"
                    :precision="2"
                    size="small"
                    style="width: 100%"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="reason" label="调整原因">
                <template #default="{ row }">
                  <el-input
                    v-model="row.reason"
                    placeholder="请输入调整原因"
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
                    @click="removeBudgetItem($index)"
                  />
                </template>
              </el-table-column>
            </el-table>
            <el-button
              type="primary"
              :icon="Plus"
              plain
              style="margin-top: 10px"
              @click="addBudgetItem"
            >
              添加调整项
            </el-button>
          </el-form-item>
        </div>

        <!-- 研究内容调整 -->
        <div v-if="formData.changeType === 'content'" class="change-detail">
          <el-form-item label="调整内容" prop="contentAdjustment">
            <el-input
              v-model="formData.contentAdjustment"
              type="textarea"
              :rows="6"
              placeholder="请详细说明研究内容的调整情况"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="调整后目标" prop="newObjectives">
            <el-input
              v-model="formData.newObjectives"
              type="textarea"
              :rows="4"
              placeholder="请说明调整后的研究目标"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 项目延期 -->
        <div v-if="formData.changeType === 'extension'" class="change-detail">
          <el-form-item label="当前结束日期">
            <el-date-picker
              :model-value="projectInfo.endDate"
              type="date"
              disabled
              format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="申请延期至" prop="newEndDate">
            <el-date-picker
              v-model="formData.newEndDate"
              type="date"
              placeholder="请选择新的结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="延期时长">
            <el-input :value="extensionDuration" disabled>
              <template #append>个月</template>
            </el-input>
          </el-form-item>
        </div>

        <!-- 其他变更 -->
        <div v-if="formData.changeType === 'other'" class="change-detail">
          <el-form-item label="变更说明" prop="otherChangeDescription">
            <el-input
              v-model="formData.otherChangeDescription"
              type="textarea"
              :rows="6"
              placeholder="请详细说明变更内容"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <el-divider content-position="left">变更理由</el-divider>

        <el-form-item label="变更原因" prop="reason">
          <el-input
            v-model="formData.reason"
            type="textarea"
            :rows="6"
            placeholder="请详细说明变更的原因和必要性"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="影响分析" prop="impact">
          <el-input
            v-model="formData.impact"
            type="textarea"
            :rows="4"
            placeholder="请说明本次变更对项目进度、预算、成果等方面的影响"
            maxlength="1000"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">附件材料</el-divider>

        <el-form-item label="支撑材料">
          <el-upload
            class="upload-demo"
              :http-request="uploadAttachmentRequest"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            :file-list="formData.attachments"
            multiple
            accept=".pdf,.doc,.docx,.xls,.xlsx"
          >
            <el-button type="primary" :icon="Upload">上传附件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                可上传相关证明材料，支持 PDF/Word/Excel 格式，单个文件不超过 10MB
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
          <el-button @click="handleSaveDraft">保存草稿</el-button>
          <el-button type="primary" @click="handleSubmit">提交申请</el-button>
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
import { createProjectChange, getProjectDetail } from '@/api/project'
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
  name: '',
  leader: '',
  budget: 0,
  endDate: ''
})

// 项目成员列表
const projectMembers = ref([
  { id: 1, name: '', role: '' }
])

// 表单数据
const formData = reactive({
  changeType: '',
  // 人员变更
  personnelChangeType: '',
  newMembers: [{ name: '', title: '', role: '' }],
  removedMembers: [],
  originalMember: '',
  replacementMember: { name: '', title: '', role: '' },
  // 预算调整
  newTotalBudget: 0,
  budgetAdjustments: [
    { category: '', originalAmount: 0, newAmount: 0, reason: '' }
  ],
  // 研究内容调整
  contentAdjustment: '',
  newObjectives: '',
  // 项目延期
  newEndDate: '',
  // 其他变更
  otherChangeDescription: '',
  // 通用字段
  reason: '',
  impact: '',
  attachments: [],
  remark: ''
})

const uploadAttachmentRequest = createProjectDocumentUploadRequest({
  getProjectId: () => projectInfo.id || projectId.value,
  type: 'project_change_attachment'
})

// 表单验证规则
const formRules = {
  changeType: [
    { required: true, message: '请选择变更类型', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入变更原因', trigger: 'blur' }
  ],
  impact: [
    { required: true, message: '请输入影响分析', trigger: 'blur' }
  ]
}

// 计算延期时长
const extensionDuration = computed(() => {
  if (!formData.newEndDate || !projectInfo.endDate) return 0
  const oldDate = new Date(projectInfo.endDate)
  const newDate = new Date(formData.newEndDate)
  const months = (newDate.getFullYear() - oldDate.getFullYear()) * 12 +
    (newDate.getMonth() - oldDate.getMonth())
  return months > 0 ? months : 0
})

// 变更类型改变
const handleChangeTypeChange = () => {
  // 重置相关字段
  formData.personnelChangeType = ''
  formData.newMembers = [{ name: '', title: '', role: '' }]
  formData.removedMembers = []
  formData.originalMember = ''
  formData.replacementMember = { name: '', title: '', role: '' }
  formData.newTotalBudget = formData.changeType === 'budget' ? Number(projectInfo.budget || 0) : 0
  formData.budgetAdjustments = [{ category: '', originalAmount: 0, newAmount: 0, reason: '' }]
  formData.contentAdjustment = ''
  formData.newObjectives = ''
  formData.newEndDate = ''
  formData.otherChangeDescription = ''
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
    projectInfo.name = data.name || data.projectName || ''
    projectInfo.leader = data.leader || ''
    projectInfo.budget = Number(data.budget ?? data.totalBudget ?? 0)
    projectInfo.endDate = data.endDate || ''

    const members = Array.isArray(data.members) ? data.members : []
    projectMembers.value = members.length > 0
      ? members.map((member, index) => ({
        id: member.id || index + 1,
        name: member.name || '',
        role: member.role || ''
      }))
      : [{ id: 1, name: '', role: '' }]
  } catch (error) {
    console.error('加载项目信息失败:', error)
    ElMessage.error('加载项目信息失败')
  }
}

const validateChangePayload = () => {
  if (formData.changeType === 'personnel') {
    if (!formData.personnelChangeType) {
      ElMessage.warning('请选择人员变更方式')
      return false
    }
    if (formData.personnelChangeType === 'add') {
      const hasMember = formData.newMembers.some(member => (member.name || '').trim())
      if (!hasMember) {
        ElMessage.warning('请至少填写一名新增成员')
        return false
      }
    }
    if (formData.personnelChangeType === 'remove' && formData.removedMembers.length === 0) {
      ElMessage.warning('请选择需要移除的成员')
      return false
    }
    if (formData.personnelChangeType === 'replace') {
      if (!formData.originalMember) {
        ElMessage.warning('请选择需要替换的原成员')
        return false
      }
      if (!(formData.replacementMember.name || '').trim()) {
        ElMessage.warning('请填写新成员姓名')
        return false
      }
    }
  }

  if (formData.changeType === 'budget') {
    if (Number(formData.newTotalBudget || 0) <= 0) {
      ElMessage.warning('请填写调整后总预算')
      return false
    }
  }

  if (formData.changeType === 'content' && !(formData.contentAdjustment || '').trim()) {
    ElMessage.warning('请填写调整内容')
    return false
  }

  if (formData.changeType === 'extension' && !formData.newEndDate) {
    ElMessage.warning('请选择延期至日期')
    return false
  }

  if (formData.changeType === 'other' && !(formData.otherChangeDescription || '').trim()) {
    ElMessage.warning('请填写变更说明')
    return false
  }

  return true
}

const buildChangePayload = () => {
  const payload = {
    projectId: projectInfo.id,
    changeType: formData.changeType,
    reason: formData.reason,
    impact: formData.impact,
    remark: formData.remark,
    attachments: normalizeProjectDocumentFiles(formData.attachments)
  }

  if (formData.changeType === 'personnel') {
    payload.personnelChangeType = formData.personnelChangeType
    payload.newMembers = formData.newMembers
      .filter(member => (member.name || '').trim())
      .map(member => ({
        name: member.name,
        title: member.title,
        role: member.role
      }))
    payload.removedMembers = formData.removedMembers
    payload.originalMember = formData.originalMember
    payload.replacementMember = {
      name: formData.replacementMember.name,
      title: formData.replacementMember.title,
      role: formData.replacementMember.role
    }
  } else if (formData.changeType === 'budget') {
    payload.newTotalBudget = Number(formData.newTotalBudget || 0)
    payload.budgetAdjustments = formData.budgetAdjustments
  } else if (formData.changeType === 'content') {
    payload.contentAdjustment = formData.contentAdjustment
    payload.newObjectives = formData.newObjectives
  } else if (formData.changeType === 'extension') {
    payload.newEndDate = formData.newEndDate
    payload.extensionDuration = extensionDuration.value
  } else if (formData.changeType === 'other') {
    payload.otherChangeDescription = formData.otherChangeDescription
  }

  return payload
}

// 添加新成员
const addNewMember = () => {
  formData.newMembers.push({ name: '', title: '', role: '' })
}

// 删除新成员
const removeNewMember = (index) => {
  if (formData.newMembers.length > 1) {
    formData.newMembers.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个成员')
  }
}

// 添加预算调整项
const addBudgetItem = () => {
  formData.budgetAdjustments.push({ category: '', originalAmount: 0, newAmount: 0, reason: '' })
}

// 删除预算调整项
const removeBudgetItem = (index) => {
  if (formData.budgetAdjustments.length > 1) {
    formData.budgetAdjustments.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个调整项')
  }
}

// 附件上传成功
const handleUploadSuccess = (response, file, fileList) => {
  formData.attachments = fileList
  ElMessage.success('附件上传成功')
}

// 附件删除
const handleUploadRemove = (file, fileList) => {
  formData.attachments = fileList
}

// 保存草稿
const handleSaveDraft = async () => {
  ElMessage.info('变更申请暂不支持草稿，请直接提交')
}

// 提交申请
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    if (!validateChangePayload()) return

    await ElMessageBox.confirm(
      '确认提交变更申请？提交后将进入审核流程。',
      '提示',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await createProjectChange(buildChangePayload())
    if (response.code !== 200) {
      ElMessage.error(response.message || '提交失败，请重试')
      return
    }

    ElMessage.success('变更申请提交成功')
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
.project-change-container {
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

.change-form {
  padding: 20px 40px;
}

.change-detail {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.members-list {
  width: 100%;
}

.member-item {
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
  .change-form {
    padding: 20px 10px;
  }

  .member-item {
    flex-wrap: wrap;
  }

  .member-item .el-input {
    width: 100% !important;
    margin-bottom: 8px;
  }
}
</style>
