<template>
  <div class="ethics-apply-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">伦理审查申请</h2>
      <p class="page-desc">提交涉及人或动物的研究项目伦理审查申请</p>
    </div>

    <!-- 申请步骤 -->
    <el-card class="steps-card">
      <el-steps :active="currentStep" finish-status="success" align-center>
        <el-step title="基本信息" description="填写项目基本信息" />
        <el-step title="研究内容" description="填写研究详细内容" />
        <el-step title="伦理考量" description="填写伦理相关信息" />
        <el-step title="上传材料" description="上传申请材料" />
        <el-step title="确认提交" description="确认并提交申请" />
      </el-steps>
    </el-card>

    <!-- 表单内容 -->
    <el-card class="form-card">
      <!-- 步骤1：基本信息 -->
      <div v-show="currentStep === 0">
        <h3 class="section-title">项目基本信息</h3>
        <el-form :model="applyForm" :rules="rules" ref="formRef" label-width="140px">
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="项目名称" prop="projectName">
                <el-input v-model="applyForm.projectName" placeholder="请输入项目名称" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="项目编号" prop="projectNo">
                <el-input v-model="applyForm.projectNo" placeholder="如有立项编号请填写" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="审查类型" prop="reviewType">
                <el-select v-model="applyForm.reviewType" placeholder="请选择审查类型" style="width: 100%">
                  <el-option label="初审" value="initial" />
                  <el-option label="复审" value="review" />
                  <el-option label="年度审查" value="annual" />
                  <el-option label="修正案审查" value="amendment" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="研究类型" prop="researchType">
                <el-select v-model="applyForm.researchType" placeholder="请选择研究类型" style="width: 100%">
                  <el-option label="涉及人的研究" value="human" />
                  <el-option label="动物实验" value="animal" />
                  <el-option label="临床试验" value="clinical" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="项目负责人" prop="leader">
                <el-input v-model="applyForm.leader" placeholder="请输入项目负责人姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="所属科室" prop="department">
                <el-select v-model="applyForm.department" placeholder="请选择所属科室" style="width: 100%">
                  <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="联系电话" prop="phone">
                <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model="applyForm.email" placeholder="请输入电子邮箱" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="预计开始日期" prop="startDate">
                <el-date-picker v-model="applyForm.startDate" type="date" placeholder="选择日期" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="预计结束日期" prop="endDate">
                <el-date-picker v-model="applyForm.endDate" type="date" placeholder="选择日期" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="是否加急" prop="isUrgent">
            <el-radio-group v-model="applyForm.isUrgent">
              <el-radio :value="false">否</el-radio>
              <el-radio :value="true">是（需说明加急原因）</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="加急原因" prop="urgentReason" v-if="applyForm.isUrgent">
            <el-input v-model="applyForm.urgentReason" type="textarea" :rows="2" placeholder="请说明加急原因" />
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤2：研究内容 -->
      <div v-show="currentStep === 1">
        <h3 class="section-title">研究详细内容</h3>
        <el-form :model="applyForm" :rules="rules" ref="formRef2" label-width="140px">
          <el-form-item label="研究目的" prop="purpose">
            <el-input v-model="applyForm.purpose" type="textarea" :rows="3" placeholder="请详细描述研究目的" />
          </el-form-item>

          <el-form-item label="研究背景" prop="background">
            <el-input v-model="applyForm.background" type="textarea" :rows="4" placeholder="请描述研究背景及意义" />
          </el-form-item>

          <el-form-item label="研究方法" prop="method">
            <el-input v-model="applyForm.method" type="textarea" :rows="4" placeholder="请详细描述研究方法和技术路线" />
          </el-form-item>

          <el-form-item label="研究对象" prop="subjects">
            <el-input v-model="applyForm.subjects" type="textarea" :rows="3" placeholder="请描述研究对象（如：年龄范围、入组标准、排除标准等）" />
          </el-form-item>

          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="样本量" prop="sampleSize">
                <el-input v-model="applyForm.sampleSize" placeholder="请输入预计样本量" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="研究周期" prop="duration">
                <el-input v-model="applyForm.duration" placeholder="如：12个月" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="主要观察指标" prop="primaryEndpoint">
            <el-input v-model="applyForm.primaryEndpoint" type="textarea" :rows="2" placeholder="请描述主要观察指标" />
          </el-form-item>

          <el-form-item label="次要观察指标" prop="secondaryEndpoint">
            <el-input v-model="applyForm.secondaryEndpoint" type="textarea" :rows="2" placeholder="请描述次要观察指标" />
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤3：伦理考量 -->
      <div v-show="currentStep === 2">
        <h3 class="section-title">伦理相关信息</h3>
        <el-form :model="applyForm" :rules="rules" ref="formRef3" label-width="140px">
          <el-form-item label="潜在风险" prop="risks">
            <el-input v-model="applyForm.risks" type="textarea" :rows="3" placeholder="请描述研究可能给受试者带来的潜在风险" />
          </el-form-item>

          <el-form-item label="风险防范措施" prop="riskMeasures">
            <el-input v-model="applyForm.riskMeasures" type="textarea" :rows="3" placeholder="请描述针对潜在风险的防范和应对措施" />
          </el-form-item>

          <el-form-item label="预期受益" prop="benefits">
            <el-input v-model="applyForm.benefits" type="textarea" :rows="3" placeholder="请描述研究可能给受试者带来的预期受益" />
          </el-form-item>

          <el-form-item label="知情同意过程" prop="consentProcess">
            <el-input v-model="applyForm.consentProcess" type="textarea" :rows="3" placeholder="请描述知情同意的获取过程" />
          </el-form-item>

          <el-form-item label="隐私保护措施" prop="privacyMeasures">
            <el-input v-model="applyForm.privacyMeasures" type="textarea" :rows="3" placeholder="请描述受试者隐私和数据保护措施" />
          </el-form-item>

          <el-form-item label="受试者补偿" prop="compensation">
            <el-input v-model="applyForm.compensation" type="textarea" :rows="2" placeholder="请描述受试者补偿方案（如有）" />
          </el-form-item>

          <el-form-item label="利益冲突声明" prop="conflictOfInterest">
            <el-radio-group v-model="applyForm.hasConflict">
              <el-radio :value="false">无利益冲突</el-radio>
              <el-radio :value="true">存在利益冲突</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="利益冲突说明" v-if="applyForm.hasConflict">
            <el-input v-model="applyForm.conflictDetail" type="textarea" :rows="2" placeholder="请说明利益冲突情况" />
          </el-form-item>
        </el-form>
      </div>

      <!-- 步骤4：上传材料 -->
      <div v-show="currentStep === 3">
        <h3 class="section-title">上传申请材料</h3>
        <el-alert title="请上传以下必需材料，文件格式支持PDF、Word、Excel" type="info" :closable="false" show-icon style="margin-bottom: 20px" />

        <div class="upload-section">
          <div class="upload-item" v-for="item in uploadItems" :key="item.key">
            <div class="upload-header">
              <span class="upload-title">
                {{ item.title }}
                <el-tag v-if="item.required" type="danger" size="small">必需</el-tag>
                <el-tag v-else type="info" size="small">可选</el-tag>
              </span>
            </div>
            <el-upload
              class="upload-area"
              drag
              action="#"
              :auto-upload="false"
              :on-change="(file) => handleFileChange(file, item.key)"
              :on-remove="(file) => handleFileRemove(file, item.key)"
              :file-list="applyForm.files[item.key] || []"
              accept=".pdf,.doc,.docx,.xls,.xlsx"
              multiple
            >
              <el-icon class="el-icon--upload"><Upload /></el-icon>
              <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
              <template #tip>
                <div class="el-upload__tip">
                  支持PDF、Word、Excel格式，单个文件不超过20MB
                </div>
              </template>
            </el-upload>
          </div>
        </div>
      </div>

      <!-- 步骤5：确认提交 -->
      <div v-show="currentStep === 4">
        <h3 class="section-title">确认申请信息</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目名称" :span="2">{{ applyForm.projectName }}</el-descriptions-item>
          <el-descriptions-item label="审查类型">{{ getReviewTypeText(applyForm.reviewType) }}</el-descriptions-item>
          <el-descriptions-item label="研究类型">{{ getResearchTypeText(applyForm.researchType) }}</el-descriptions-item>
          <el-descriptions-item label="项目负责人">{{ applyForm.leader }}</el-descriptions-item>
          <el-descriptions-item label="所属科室">{{ applyForm.department }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ applyForm.phone }}</el-descriptions-item>
          <el-descriptions-item label="电子邮箱">{{ applyForm.email }}</el-descriptions-item>
          <el-descriptions-item label="研究目的" :span="2">{{ applyForm.purpose }}</el-descriptions-item>
          <el-descriptions-item label="研究对象" :span="2">{{ applyForm.subjects }}</el-descriptions-item>
          <el-descriptions-item label="样本量">{{ applyForm.sampleSize }}</el-descriptions-item>
          <el-descriptions-item label="研究周期">{{ applyForm.duration }}</el-descriptions-item>
          <el-descriptions-item label="是否加急">{{ applyForm.isUrgent ? '是' : '否' }}</el-descriptions-item>
        </el-descriptions>

        <div class="uploaded-files">
          <h4>已上传材料</h4>
          <el-table :data="uploadedFilesList" size="small">
            <el-table-column prop="type" label="材料类型" width="200" />
            <el-table-column prop="name" label="文件名称" />
            <el-table-column prop="size" label="文件大小" width="120" />
          </el-table>
        </div>

        <el-checkbox v-model="applyForm.confirmed" style="margin-top: 20px">
          我已仔细核对以上信息，确认无误并同意提交伦理审查申请
        </el-checkbox>
      </div>

      <!-- 底部按钮 -->
      <div class="form-footer">
        <el-button @click="handlePrev" v-if="currentStep > 0" :disabled="loading">上一步</el-button>
        <el-button @click="handleSaveDraft" :loading="loading">保存草稿</el-button>
        <el-button type="primary" @click="handleNext" v-if="currentStep < 4" :disabled="loading">下一步</el-button>
        <el-button type="success" @click="handleSubmit" v-if="currentStep === 4" :disabled="!applyForm.confirmed" :loading="loading">
          提交申请
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { useEthicsStore } from '@/store/ethics'
import { useDictStore } from '@/store/dict'
import { uploadApplicationFile } from '@/api/ethics'

const router = useRouter()
const ethicsStore = useEthicsStore()
const dictStore = useDictStore()
const deptOptions = computed(() => dictStore.deptList)

onMounted(() => {
  dictStore.loadDeptList()
})

const currentStep = ref(0)
const formRef = ref(null)
const formRef2 = ref(null)
const formRef3 = ref(null)
const loading = ref(false)

const applyForm = reactive({
  projectName: '',
  projectNo: '',
  reviewType: '',
  researchType: '',
  leader: '',
  department: '',
  phone: '',
  email: '',
  startDate: '',
  endDate: '',
  isUrgent: false,
  urgentReason: '',
  purpose: '',
  background: '',
  method: '',
  subjects: '',
  sampleSize: '',
  duration: '',
  primaryEndpoint: '',
  secondaryEndpoint: '',
  risks: '',
  riskMeasures: '',
  benefits: '',
  consentProcess: '',
  privacyMeasures: '',
  compensation: '',
  hasConflict: false,
  conflictDetail: '',
  files: {},
  confirmed: false
})

const rules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  reviewType: [{ required: true, message: '请选择审查类型', trigger: 'change' }],
  researchType: [{ required: true, message: '请选择研究类型', trigger: 'change' }],
  leader: [{ required: true, message: '请输入项目负责人', trigger: 'blur' }],
  department: [{ required: true, message: '请选择所属科室', trigger: 'change' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  email: [{ required: true, message: '请输入电子邮箱', trigger: 'blur' }],
  purpose: [{ required: true, message: '请输入研究目的', trigger: 'blur' }],
  method: [{ required: true, message: '请输入研究方法', trigger: 'blur' }],
  subjects: [{ required: true, message: '请输入研究对象', trigger: 'blur' }],
  risks: [{ required: true, message: '请输入潜在风险', trigger: 'blur' }],
  riskMeasures: [{ required: true, message: '请输入风险防范措施', trigger: 'blur' }],
  consentProcess: [{ required: true, message: '请输入知情同意过程', trigger: 'blur' }]
}

const uploadItems = [
  { key: 'protocol', title: '研究方案', required: true },
  { key: 'consent', title: '知情同意书', required: true },
  { key: 'crf', title: '病例报告表(CRF)', required: false },
  { key: 'cv', title: '研究者简历', required: true },
  { key: 'approval', title: '立项批准文件', required: false },
  { key: 'other', title: '其他支持性文件', required: false }
]

const uploadedFilesList = computed(() => {
  const list = []
  uploadItems.forEach(item => {
    const files = applyForm.files[item.key] || []
    files.forEach(file => {
      list.push({
        type: item.title,
        name: file.name,
        size: formatFileSize(file.size)
      })
    })
  })
  return list
})

const formatFileSize = (size) => {
  if (!size) return '-'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1024 / 1024).toFixed(2) + ' MB'
}

const getReviewTypeText = (type) => {
  const map = { initial: '初审', review: '复审', annual: '年度审查', amendment: '修正案审查' }
  return map[type] || type
}

const getResearchTypeText = (type) => {
  const map = { human: '涉及人的研究', animal: '动物实验', clinical: '临床试验' }
  return map[type] || type
}

// 文件上传处理
const handleFileChange = async (file, key) => {
  // 验证文件类型
  const allowedTypes = ['application/pdf', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'application/vnd.ms-excel', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet']
  if (!allowedTypes.includes(file.raw.type)) {
    ElMessage.error('只支持上传PDF、Word、Excel格式的文件')
    return false
  }

  // 验证文件大小（限制20MB）
  const maxSize = 20 * 1024 * 1024
  if (file.raw.size > maxSize) {
    ElMessage.error('文件大小不能超过20MB')
    return false
  }

  if (!applyForm.files[key]) {
    applyForm.files[key] = []
  }

  // 添加文件到列表
  applyForm.files[key].push({
    name: file.name,
    size: file.size,
    raw: file.raw,
    uid: file.uid
  })

  ElMessage.success('文件添加成功')
}

// 移除文件
const handleFileRemove = (file, key) => {
  if (applyForm.files[key]) {
    const index = applyForm.files[key].findIndex(f => f.uid === file.uid)
    if (index > -1) {
      applyForm.files[key].splice(index, 1)
    }
  }
}

const handlePrev = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  }
}

const handleNext = async () => {
  // 验证当前步骤的表单
  let valid = true
  if (currentStep.value === 0 && formRef.value) {
    valid = await formRef.value.validate().catch(() => false)
  } else if (currentStep.value === 1 && formRef2.value) {
    valid = await formRef2.value.validate().catch(() => false)
  } else if (currentStep.value === 2 && formRef3.value) {
    valid = await formRef3.value.validate().catch(() => false)
  }

  if (!valid) {
    ElMessage.warning('请完善必填信息')
    return
  }

  if (currentStep.value < 4) {
    currentStep.value++
  }
}

// 保存草稿
const handleSaveDraft = async () => {
  try {
    loading.value = true
    await ethicsStore.saveApplicationDraft(applyForm)
    ElMessage.success('草稿已保存')
  } catch (error) {
    ElMessage.error('保存草稿失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 提交申请
const handleSubmit = async () => {
  if (!applyForm.confirmed) {
    ElMessage.warning('请先确认信息无误')
    return
  }

  // 检查必需文件
  const requiredFiles = uploadItems.filter(item => item.required)
  for (const item of requiredFiles) {
    if (!applyForm.files[item.key] || applyForm.files[item.key].length === 0) {
      ElMessage.warning(`请上传${item.title}`)
      return
    }
  }

  ElMessageBox.confirm('确认提交伦理审查申请？提交后将进入审核流程。', '提交确认', {
    confirmButtonText: '确认提交',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      loading.value = true

      // 上传文件
      const uploadedFiles = {}
      for (const key in applyForm.files) {
        const files = applyForm.files[key]
        if (files && files.length > 0) {
          const fileUrls = []
          for (const file of files) {
            const formData = new FormData()
            formData.append('file', file.raw)
            formData.append('type', key)
            const res = await uploadApplicationFile(formData)
            fileUrls.push(res.data.url)
          }
          uploadedFiles[key] = fileUrls
        }
      }

      // 提交申请数据
      const submitData = {
        ...applyForm,
        files: uploadedFiles
      }

      await ethicsStore.submitApplication(submitData)

      ElMessage.success('申请已提交，请等待审核')

      // 跳转到申请列表
      setTimeout(() => {
        router.push('/researcher/project/list')
      }, 1500)
    } catch (error) {
      ElMessage.error('提交失败：' + (error.message || '未知错误'))
    } finally {
      loading.value = false
    }
  }).catch(() => {})
}
</script>

<style scoped>
.ethics-apply-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.steps-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.form-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a3a5f;
  margin: 0 0 20px 0;
  padding-left: 10px;
  border-left: 3px solid #2c80ff;
}

.upload-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.upload-item {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
}

.upload-header {
  margin-bottom: 12px;
}

.upload-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.upload-title .el-tag {
  margin-left: 8px;
}

.uploaded-files {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.uploaded-files h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.form-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>

