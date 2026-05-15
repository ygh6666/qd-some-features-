<template>
  <div class="project-apply-container">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <div class="title-row">
            <span class="title">{{ pageTitle }}</span>
            <el-tag v-if="currentDraftId" type="warning" size="small" effect="plain">草稿已保存</el-tag>
          </div>
          <el-steps :active="currentStep" finish-status="success" simple>
            <el-step title="基本信息" />
            <el-step title="研究内容" />
            <el-step title="预算编制" />
            <el-step title="附件上传" />
          </el-steps>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="apply-form"
      >
        <!-- 步骤1: 基本信息 -->
        <div v-show="currentStep === 0" class="form-step">
          <el-divider content-position="left">项目基本信息</el-divider>

          <el-form-item label="项目名称" prop="name">
            <el-input
              v-model="formData.name"
              placeholder="请输入项目名称"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="项目类型" prop="type">
            <el-select v-model="formData.type" placeholder="请选择项目类型" style="width: 100%">
              <el-option v-for="item in projectTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>

          <el-form-item label="项目级别" prop="level">
            <el-select v-model="formData.level" placeholder="请选择项目级别" style="width: 100%">
              <el-option v-for="item in projectLevelOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>

          <el-form-item label="项目来源" prop="source">
            <el-input
              v-model="formData.source"
              placeholder="如：国家自然科学基金、省科技厅等"
            />
          </el-form-item>

          <el-form-item label="所属科室" prop="department">
            <el-select v-model="formData.department" placeholder="请选择所属科室" style="width: 100%">
              <el-option v-for="dept in departmentDeptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
            </el-select>
          </el-form-item>

          <el-form-item label="项目负责人" prop="leader">
            <el-select
              v-model="formData.leader"
              placeholder="请选择项目负责人"
              filterable
              remote
              reserve-keyword
              clearable
              :remote-method="searchSystemUsers"
              :loading="userLoading"
              style="width: 100%"
              @visible-change="handleUserSelectVisibleChange"
              @change="handleLeaderChange"
            >
              <el-option
                v-for="user in userOptions"
                :key="user.id || user.value"
                :label="user.label"
                :value="user.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="formData.phone" placeholder="请输入联系电话" />
          </el-form-item>

          <el-form-item label="电子邮箱" prop="email">
            <el-input v-model="formData.email" placeholder="请输入电子邮箱" />
          </el-form-item>

          <el-form-item label="项目周期" prop="duration">
            <el-date-picker
              v-model="formData.duration"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="项目成员" prop="members">
            <div class="members-list">
              <div v-for="(member, index) in formData.members" :key="index" class="member-item">
                <el-select
                  v-model="member.name"
                  placeholder="检索并选择成员"
                  filterable
                  remote
                  reserve-keyword
                  clearable
                  :remote-method="searchSystemUsers"
                  :loading="userLoading"
                  style="width: 180px; margin-right: 10px"
                  @visible-change="handleUserSelectVisibleChange"
                >
                  <el-option
                    v-for="user in userOptions"
                    :key="user.id || user.value"
                    :label="user.label"
                    :value="user.value"
                  />
                </el-select>
                <el-input
                  v-model="member.title"
                  placeholder="职称"
                  style="width: 120px; margin-right: 10px"
                />
                <el-input
                  v-model="member.role"
                  placeholder="分工"
                  style="width: 200px; margin-right: 10px"
                />
                <el-button
                  type="danger"
                  :icon="Delete"
                  circle
                  size="small"
                  @click="removeMember(index)"
                />
              </div>
              <el-button type="primary" :icon="Plus" plain @click="addMember">
                添加成员
              </el-button>
            </div>
          </el-form-item>
        </div>

        <!-- 步骤2: 研究内容 -->
        <div v-show="currentStep === 1" class="form-step">
          <el-divider content-position="left">研究内容</el-divider>

          <el-form-item label="研究背景" prop="background">
            <el-input
              v-model="formData.background"
              type="textarea"
              :rows="6"
              placeholder="请简要描述研究背景和意义"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="研究目标" prop="objectives">
            <el-input
              v-model="formData.objectives"
              type="textarea"
              :rows="4"
              placeholder="请描述研究的主要目标"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="研究内容" prop="content">
            <el-input
              v-model="formData.content"
              type="textarea"
              :rows="8"
              placeholder="请详细描述研究的主要内容和技术路线"
              maxlength="3000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="创新点" prop="innovation">
            <el-input
              v-model="formData.innovation"
              type="textarea"
              :rows="4"
              placeholder="请描述本研究的创新之处"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="预期成果" prop="expectedResults">
            <el-input
              v-model="formData.expectedResults"
              type="textarea"
              :rows="4"
              placeholder="请描述预期取得的研究成果"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="涉及伦理审查" prop="needsEthics">
            <el-radio-group v-model="formData.needsEthics">
              <el-radio :value="true">是</el-radio>
              <el-radio :value="false">否</el-radio>
            </el-radio-group>
            <div v-if="formData.needsEthics" class="ethics-tip">
              <el-alert
                title="该项目涉及人或动物研究，需要提交伦理审查申请"
                type="warning"
                :closable="false"
                show-icon
              />
            </div>
          </el-form-item>
        </div>

        <!-- 步骤3: 预算编制 -->
        <div v-show="currentStep === 2" class="form-step">
          <el-divider content-position="left">经费预算</el-divider>

          <el-form-item label="总预算" prop="totalBudget">
            <el-input-number
              v-model="formData.totalBudget"
              :min="0"
              :precision="2"
              :step="1"
              style="width: 200px"
            />
            <span style="margin-left: 10px">万元</span>
          </el-form-item>

          <el-form-item label="预算明细" prop="budgetDetails">
            <el-table :data="formData.budgetDetails" border style="width: 100%">
              <el-table-column prop="category" label="支出科目" width="180">
                <template #default="{ row }">
                  <el-select v-model="row.category" placeholder="请选择">
                    <el-option label="设备费" value="equipment" />
                    <el-option label="材料费" value="materials" />
                    <el-option label="测试化验加工费" value="testing" />
                    <el-option label="燃料动力费" value="fuel" />
                    <el-option label="差旅费" value="travel" />
                    <el-option label="会议费" value="conference" />
                    <el-option label="国际合作与交流费" value="cooperation" />
                    <el-option label="出版/文献/信息传播费" value="publication" />
                    <el-option label="劳务费" value="labor" />
                    <el-option label="专家咨询费" value="consultation" />
                    <el-option label="其他" value="other" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column prop="amount" label="金额(万元)" width="150">
                <template #default="{ row }">
                  <el-input-number
                    v-model="row.amount"
                    :min="0"
                    :precision="2"
                    :step="0.1"
                    size="small"
                    style="width: 100%"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明">
                <template #default="{ row }">
                  <el-input
                    v-model="row.description"
                    placeholder="请输入预算说明"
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
              添加预算项
            </el-button>
          </el-form-item>

          <el-form-item label="预算说明" prop="budgetNote">
            <el-input
              v-model="formData.budgetNote"
              type="textarea"
              :rows="4"
              placeholder="请说明预算编制的依据和理由"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 步骤4: 附件上传 -->
        <div v-show="currentStep === 3" class="form-step">
          <el-divider content-position="left">附件材料</el-divider>

          <el-form-item label="申报书" prop="applicationFile">
            <el-upload
              class="upload-demo"
              :action="uploadUrl"
              :on-success="handleApplicationSuccess"
              :on-remove="handleApplicationRemove"
              :file-list="formData.applicationFile"
              :limit="1"
              accept=".pdf,.doc,.docx"
            >
              <el-button type="primary" :icon="Upload">上传申报书</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  只能上传 PDF/Word 文件，且不超过 10MB
                </div>
              </template>
            </el-upload>
          </el-form-item>

          <el-form-item label="其他附件">
            <el-upload
              class="upload-demo"
              :action="uploadUrl"
              :on-success="handleAttachmentSuccess"
              :on-remove="handleAttachmentRemove"
              :file-list="formData.attachments"
              multiple
              accept=".pdf,.doc,.docx,.xls,.xlsx,.zip"
            >
              <el-button type="primary" :icon="Upload">上传附件</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  可上传多个文件，支持 PDF/Word/Excel/ZIP 格式，单个文件不超过 20MB
                </div>
              </template>
            </el-upload>
          </el-form-item>

          <el-form-item label="备注说明">
            <el-input
              v-model="formData.remark"
              type="textarea"
              :rows="4"
              placeholder="其他需要说明的事项"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <div class="form-footer">
          <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
          <el-button v-if="currentStep < 3" type="primary" @click="nextStep">下一步</el-button>
          <el-button @click="handleSaveDraft">保存草稿</el-button>
          <el-button v-if="currentDraftId" type="danger" plain @click="handleClearDraft">
            清除草稿
          </el-button>
          <el-button v-if="currentStep === 3" type="primary" @click="handleSubmit">
            提交申报
          </el-button>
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
import {
  createProject,
  getProjectDetail,
  saveProjectDraft,
  deleteProjectDraft,
  getProjectTypes,
  getProjectLevels,
  listProjectUsers
} from '@/api/project'
import { useDictStore } from '@/store/dict'
import {
  DEFAULT_PROJECT_LEVEL_OPTIONS,
  DEFAULT_PROJECT_TYPE_OPTIONS,
  ensureOptionList
} from '@/utils/businessDict'
import { filterProjectApplicantDepartments } from '@/utils/projectDepartment'

const dictStore = useDictStore()
const deptOptions = computed(() => dictStore.deptList)
const departmentDeptOptions = computed(() => filterProjectApplicantDepartments(deptOptions.value))

const projectTypeOptions = ref([])
const projectLevelOptions = ref([])
const userOptions = ref([])
const userLoading = ref(false)

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const currentStep = ref(0)
const editProjectId = computed(() => route.query.id)
const isEditMode = computed(() => !!editProjectId.value)
const pageTitle = computed(() => (isEditMode.value ? '编辑项目' : '项目申报'))
const currentDraftId = ref(null)

// 上传地址
const uploadUrl = computed(() => {
  return import.meta.env.VITE_API_BASE_URL + '/api/upload'
})

// 表单数据
const formData = reactive({
  // 基本信息
  name: '',
  type: '',
  level: '',
  source: '',
  department: '',
  leader: '',
  phone: '',
  email: '',
  duration: [],
  members: [
    { name: '', title: '', role: '' }
  ],
  // 研究内容
  background: '',
  objectives: '',
  content: '',
  innovation: '',
  expectedResults: '',
  needsEthics: false,
  // 预算编制
  totalBudget: 0,
  budgetDetails: [
    { category: '', amount: 0, description: '' }
  ],
  budgetNote: '',
  // 附件上传
  applicationFile: [],
  attachments: [],
  remark: ''
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入项目名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择项目类型', trigger: 'change' }
  ],
  level: [
    { required: true, message: '请选择项目级别', trigger: 'change' }
  ],
  source: [
    { required: true, message: '请输入项目来源', trigger: 'blur' }
  ],
  department: [
    { required: true, message: '请选择所属科室', trigger: 'change' }
  ],
  leader: [
    { required: true, message: '请选择项目负责人', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入电子邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  duration: [
    { required: true, message: '请选择项目周期', trigger: 'change' }
  ],
  background: [
    { required: true, message: '请输入研究背景', trigger: 'blur' }
  ],
  objectives: [
    { required: true, message: '请输入研究目标', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入研究内容', trigger: 'blur' }
  ],
  totalBudget: [
    { required: true, message: '请输入总预算', trigger: 'blur' }
  ]
}

const formatUserOptionLabel = (user) => {
  return user?.name || ''
}

const getDepartmentDeptIdSet = () => new Set(
  departmentDeptOptions.value
    .map(item => Number(item.id))
    .filter(id => Number.isFinite(id) && id > 0)
)

const getDepartmentNameSet = () => new Set(
  departmentDeptOptions.value
    .filter(item => typeof item.name === 'string' && item.name.trim())
    .map(item => item.name.trim())
)

const ensureDepartmentSelectionValid = () => {
  if (!formData.department) {
    return
  }
  const exists = departmentDeptOptions.value.some(item => item.name === formData.department)
  if (!exists) {
    formData.department = ''
  }
}

const buildDepartmentPayload = () => {
  const selected = departmentDeptOptions.value.find(item => item.name === formData.department)
  if (!selected) {
    return {
      department: formData.department,
      departmentId: null,
      departmentCode: ''
    }
  }
  return {
    department: selected.name,
    departmentId: selected.id,
    departmentCode: selected.code || ''
  }
}

const isDepartmentRoleUser = (user) => {
  if (!user) return false
  if (user.role === 'admin' || user.username === 'admin') return false
  if (user.role === 'department_head') return false
  if (user.status !== undefined && user.status !== null && Number(user.status) !== 1) return false

  const deptId = Number(user.deptId)
  const departmentDeptIdSet = getDepartmentDeptIdSet()
  if (Number.isFinite(deptId) && deptId > 0 && departmentDeptIdSet.has(deptId)) {
    return true
  }

  const departmentName = typeof user.department === 'string' ? user.department.trim() : ''
  if (!departmentName) return false
  const departmentNameSet = getDepartmentNameSet()
  return departmentNameSet.has(departmentName)
}

const normalizeUserOptions = (users = []) => {
  const deduped = new Map()

  users.forEach((user) => {
    if (!user) return
    if (!isDepartmentRoleUser(user)) return
    const name = typeof user.name === 'string' ? user.name.trim() : ''
    if (!name || deduped.has(name)) return
    deduped.set(name, {
      id: user.id,
      value: name,
      label: formatUserOptionLabel(user),
      phone: user.phone || '',
      email: user.email || ''
    })
  })

  return Array.from(deduped.values())
}

const appendOptionIfMissing = (optionsRef, value) => {
  const text = typeof value === 'string' ? value.trim() : ''
  if (!text) return
  if (optionsRef.value.some(option => option.value === text)) return
  optionsRef.value.push({ label: text, value: text })
}

const appendUserOptionByName = (name) => {
  const text = typeof name === 'string' ? name.trim() : ''
  if (!text) return
  if (userOptions.value.some(option => option.value === text)) return
  userOptions.value.push({
    id: `manual-${text}`,
    value: text,
    label: text
  })
}

const ensureSelectedUsersInOptions = () => {
  appendUserOptionByName(formData.leader)
  formData.members.forEach(member => appendUserOptionByName(member?.name))
}

const handleLeaderChange = (leaderName) => {
  if (!leaderName) {
    formData.phone = ''
    formData.email = ''
    return
  }
  const selected = userOptions.value.find(option => option.value === leaderName)
  if (!selected) {
    return
  }
  formData.phone = selected.phone || ''
  formData.email = selected.email || ''
}

const searchSystemUsers = async (keyword = '') => {
  userLoading.value = true
  try {
    const searchText = typeof keyword === 'string' ? keyword.trim() : ''
    const baseParams = { page: 1, pageSize: 100, status: 1 }
    let users = []

    if (!searchText) {
      const response = await listProjectUsers(baseParams)
      users = response?.data?.list || []
    } else {
      const [nameResponse, usernameResponse] = await Promise.all([
        listProjectUsers({ ...baseParams, name: searchText }),
        listProjectUsers({ ...baseParams, username: searchText })
      ])
      users = [
        ...(nameResponse?.data?.list || []),
        ...(usernameResponse?.data?.list || [])
      ]
    }

    userOptions.value = normalizeUserOptions(users)
    ensureSelectedUsersInOptions()
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    userLoading.value = false
  }
}

const handleUserSelectVisibleChange = (visible) => {
  if (visible && userOptions.value.length === 0) {
    searchSystemUsers('')
  }
}

// 添加成员
const addMember = () => {
  formData.members.push({ name: '', title: '', role: '' })
}

// 删除成员
const removeMember = (index) => {
  if (formData.members.length > 1) {
    formData.members.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个项目成员')
  }
}

// 添加预算项
const addBudgetItem = () => {
  formData.budgetDetails.push({ category: '', amount: 0, description: '' })
}

// 删除预算项
const removeBudgetItem = (index) => {
  if (formData.budgetDetails.length > 1) {
    formData.budgetDetails.splice(index, 1)
  } else {
    ElMessage.warning('至少保留一个预算项')
  }
}

// 申报书上传成功
const handleApplicationSuccess = (response, file, fileList) => {
  formData.applicationFile = fileList
  ElMessage.success('申报书上传成功')
}

// 申报书删除
const handleApplicationRemove = (file, fileList) => {
  formData.applicationFile = fileList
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

// 上一步
const prevStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

// 每个步骤对应的验证字段
const stepFields = {
  0: ['name', 'type', 'level', 'source', 'department', 'leader', 'phone', 'email', 'duration'],
  1: ['background', 'objectives', 'content'],
  2: ['totalBudget'],
  3: []
}

// 下一步 - 只验证当前步骤字段
const nextStep = async () => {
  try {
    const fields = stepFields[currentStep.value]
    if (fields && fields.length > 0) {
      await formRef.value.validateField(fields)
    }
    if (currentStep.value < 3) {
      currentStep.value++
    }
  } catch (error) {
    ElMessage.error('请完善当前步骤的必填信息')
  }
}

// 保存草稿
const handleSaveDraft = async () => {
  try {
    const payload = {
      ...formData,
      ...buildDepartmentPayload(),
      duration: formData.duration ? [formData.duration[0], formData.duration[1]] : []
    }
    if (currentDraftId.value) {
      payload.id = currentDraftId.value
    }

    const response = await saveProjectDraft(payload)

    if (response.code === 200) {
      if (response.data && response.data.id) {
        currentDraftId.value = response.data.id
        if (!isEditMode.value) {
          router.replace({ query: { id: response.data.id } })
        }
      }
      ElMessage.success('草稿保存成功，下次登录可继续编辑')
    }
  } catch (error) {
    ElMessage.error('草稿保存失败')
  }
}

// 清除草稿
const handleClearDraft = async () => {
  try {
    await ElMessageBox.confirm(
      '确认清除当前草稿？清除后数据将无法恢复。',
      '提示',
      {
        confirmButtonText: '确认清除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    if (currentDraftId.value) {
      await deleteProjectDraft(currentDraftId.value)
    }
    currentDraftId.value = null
    resetFormData()
    if (route.query.id) {
      router.replace({ query: {} })
    }
    ElMessage.success('草稿已清除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清除草稿失败')
    }
  }
}

// 重置表单数据
const resetFormData = () => {
  formData.name = ''
  formData.type = ''
  formData.level = ''
  formData.source = ''
  formData.department = ''
  formData.leader = ''
  formData.phone = ''
  formData.email = ''
  formData.duration = []
  formData.members = [{ name: '', title: '', role: '' }]
  formData.background = ''
  formData.objectives = ''
  formData.content = ''
  formData.innovation = ''
  formData.expectedResults = ''
  formData.needsEthics = false
  formData.totalBudget = 0
  formData.budgetDetails = [{ category: '', amount: 0, description: '' }]
  formData.budgetNote = ''
  formData.applicationFile = []
  formData.attachments = []
  formData.remark = ''
}

// 提交申报
const handleSubmit = async () => {
  try {
    await formRef.value.validate()

    await ElMessageBox.confirm(
      '确认提交项目申报？提交后将进入审核流程。',
      '提示',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await createProject({
      ...formData,
      ...buildDepartmentPayload(),
      startDate: formData.duration ? formData.duration[0] : '',
      endDate: formData.duration ? formData.duration[1] : '',
      totalBudget: formData.totalBudget,
      level: formData.level
    })

    if (response.code === 200) {
      ElMessage.success('项目申报提交成功')
      router.back()
    }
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

const loadProjectForEdit = async () => {
  if (!isEditMode.value) return

  try {
    const response = await getProjectDetail(editProjectId.value)
    if (response.code !== 200 || !response.data) {
      ElMessage.error('加载项目数据失败')
      return
    }

    const data = response.data
    if (data.status === 'draft') {
      currentDraftId.value = data.id
    }

    formData.name = data.name || ''
    formData.type = data.type || ''
    formData.level = data.level || ''
    appendOptionIfMissing(projectTypeOptions, formData.type)
    appendOptionIfMissing(projectLevelOptions, formData.level)
    formData.source = data.source || ''
    formData.department = data.department || ''
    ensureDepartmentSelectionValid()
    formData.leader = data.leader || ''
    formData.phone = data.phone || ''
    formData.email = data.email || ''

    if (Array.isArray(data.duration) && data.duration.length >= 2) {
      formData.duration = [data.duration[0], data.duration[1]]
    } else if (data.startDate && data.endDate) {
      formData.duration = [data.startDate, data.endDate]
    } else {
      formData.duration = []
    }

    formData.members = Array.isArray(data.members) && data.members.length > 0
      ? data.members.map(item => ({
        name: item.name || '',
        title: item.title || '',
        role: item.role || ''
      }))
      : [{ name: '', title: '', role: '' }]
    ensureSelectedUsersInOptions()

    formData.background = data.background || ''
    formData.objectives = data.objectives || ''
    formData.content = data.content || ''
    formData.innovation = data.innovation || ''
    formData.expectedResults = data.expectedResults || ''
    formData.needsEthics = Boolean(data.needsEthics)

    formData.totalBudget = Number(data.totalBudget ?? data.budget ?? 0)
    formData.budgetDetails = Array.isArray(data.budgetDetails) && data.budgetDetails.length > 0
      ? data.budgetDetails.map(item => ({
        category: item.category || '',
        amount: Number(item.amount ?? item.budgetAmount ?? 0),
        description: item.description || ''
      }))
      : [{ category: '', amount: 0, description: '' }]
    formData.budgetNote = data.budgetNote || ''

    formData.applicationFile = Array.isArray(data.applicationFile) ? data.applicationFile : []
    formData.attachments = Array.isArray(data.attachments) ? data.attachments : []
    formData.remark = data.remark || ''
  } catch (error) {
    ElMessage.error('加载项目数据失败')
  }
}

const loadProjectDictOptions = async () => {
  try {
    const [typeResponse, levelResponse] = await Promise.all([
      getProjectTypes(),
      getProjectLevels()
    ])
    projectTypeOptions.value = ensureOptionList(typeResponse?.data, DEFAULT_PROJECT_TYPE_OPTIONS)
    projectLevelOptions.value = ensureOptionList(levelResponse?.data, DEFAULT_PROJECT_LEVEL_OPTIONS)
  } catch (error) {
    projectTypeOptions.value = ensureOptionList([], DEFAULT_PROJECT_TYPE_OPTIONS)
    projectLevelOptions.value = ensureOptionList([], DEFAULT_PROJECT_LEVEL_OPTIONS)
    console.error('加载项目业务字典失败:', error)
  }
}

onMounted(async () => {
  await Promise.all([
    dictStore.loadDeptList(true),
    loadProjectDictOptions()
  ])
  await loadProjectForEdit()
  await searchSystemUsers('')
})
</script>

<style scoped>
.project-apply-container {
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

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-header .title {
  font-size: 18px;
  font-weight: 600;
  color: #1a3a5f;
}

.card-header .el-steps {
  flex: 1;
  max-width: 600px;
  margin-left: 40px;
}

.apply-form {
  padding: 20px 40px;
}

.form-step {
  min-height: 400px;
}

.members-list {
  width: 100%;
}

.member-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.ethics-tip {
  margin-top: 10px;
}

.form-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    gap: 16px;
  }

  .card-header .el-steps {
    margin-left: 0;
    width: 100%;
  }

  .apply-form {
    padding: 20px 10px;
  }

  .member-item {
    flex-wrap: wrap;
  }

  .member-item .el-input {
    width: 100% !important;
    margin-bottom: 8px;
  }

  .member-item .el-select {
    width: 100% !important;
    margin-bottom: 8px;
  }
}
</style>
