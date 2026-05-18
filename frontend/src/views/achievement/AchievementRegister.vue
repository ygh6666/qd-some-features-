<template>
  <div class="achievement-register-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-page-header @back="handleBack" title="返回">
        <template #content>
          <h2>{{ isEdit ? '编辑成果' : '登记成果' }}</h2>
        </template>
      </el-page-header>
    </div>

    <!-- 表单区域 -->
    <el-card class="form-card" shadow="never">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        label-position="right"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <div class="section-title">基本信息</div>

          <el-form-item label="成果类型" prop="type">
            <el-radio-group v-model="formData.type" @change="handleTypeChange">
              <el-radio-button value="paper">论文</el-radio-button>
              <el-radio-button value="patent">专利</el-radio-button>
              <el-radio-button value="book">著作</el-radio-button>
              <el-radio-button value="award">获奖</el-radio-button>
              <el-radio-button value="transformation">成果转化</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="成果名称" prop="title">
            <el-input
              v-model="formData.title"
              placeholder="请输入成果名称"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="所属科室" prop="department">
            <el-select v-model="formData.department" placeholder="请选择所属科室">
              <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
            </el-select>
          </el-form-item>

          <el-form-item label="关联项目" prop="projectId">
            <div class="project-picker">
              <el-select
                v-model="formData.projectId"
                placeholder="请选择已归档项目（可选）"
                clearable
                filterable
                :loading="projectLoading"
                class="project-select"
                @change="handleProjectSelect"
              >
                <el-option
                  v-for="project in projectList"
                  :key="project.id"
                  :label="getProjectOptionLabel(project)"
                  :value="project.id"
                />
              </el-select>
              <el-button @click="loadArchivedProjects" :loading="projectLoading">调用已归档项目</el-button>
            </div>
            <div v-if="selectedArchiveProject" class="project-hint">
              已调用归档项目：{{ selectedArchiveProject.projectName || selectedArchiveProject.name }}
              （项目编号：{{ selectedArchiveProject.projectCode || '-' }}）
            </div>
          </el-form-item>
        </div>

        <!-- 论文信息 -->
        <div class="form-section" v-if="formData.type === 'paper'">
          <div class="section-title">论文信息</div>

          <el-form-item label="第一作者" prop="author">
            <el-input v-model="formData.author" placeholder="请输入第一作者姓名" />
          </el-form-item>

          <el-form-item label="通讯作者" prop="correspondingAuthor">
            <el-input v-model="formData.correspondingAuthor" placeholder="请输入通讯作者姓名" />
          </el-form-item>

          <el-form-item label="其他作者" prop="coAuthors">
            <el-input
              v-model="formData.coAuthors"
              type="textarea"
              :rows="2"
              placeholder="请输入其他作者，多个作者用逗号分隔"
            />
          </el-form-item>

          <el-form-item label="期刊名称" prop="journalName">
            <el-input v-model="formData.journalName" placeholder="请输入期刊名称" />
          </el-form-item>

          <el-form-item label="期刊分区" prop="journalZone">
            <el-select v-model="formData.journalZone" placeholder="请选择期刊分区">
              <el-option label="SCI一区" value="sci_q1" />
              <el-option label="SCI二区" value="sci_q2" />
              <el-option label="SCI三区" value="sci_q3" />
              <el-option label="SCI四区" value="sci_q4" />
              <el-option label="核心期刊" value="core" />
              <el-option label="普通期刊" value="normal" />
            </el-select>
          </el-form-item>

          <el-form-item label="影响因子" prop="impactFactor">
            <el-input-number v-model="formData.impactFactor" :min="0" :precision="3" placeholder="请输入影响因子" />
          </el-form-item>

          <el-form-item label="发表日期" prop="publishDate">
            <el-date-picker
              v-model="formData.publishDate"
              type="date"
              placeholder="请选择发表日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item label="DOI" prop="doi">
            <el-input v-model="formData.doi" placeholder="请输入DOI" />
          </el-form-item>

          <el-form-item label="论文摘要" prop="abstract">
            <el-input
              v-model="formData.abstract"
              type="textarea"
              :rows="4"
              placeholder="请输入论文摘要"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 专利信息 -->
        <div class="form-section" v-if="formData.type === 'patent'">
          <div class="section-title">专利信息</div>

          <el-form-item label="专利类型" prop="patentType">
            <el-select v-model="formData.patentType" placeholder="请选择专利类型">
              <el-option label="发明专利" value="invention" />
              <el-option label="实用新型" value="utility" />
              <el-option label="外观设计" value="design" />
            </el-select>
          </el-form-item>

          <el-form-item label="专利号" prop="patentNumber">
            <el-input v-model="formData.patentNumber" placeholder="请输入专利号" />
          </el-form-item>

          <el-form-item label="发明人" prop="inventor">
            <el-input v-model="formData.inventor" placeholder="请输入发明人，多个用逗号分隔" />
          </el-form-item>

          <el-form-item label="专利权人" prop="patentHolder">
            <el-input v-model="formData.patentHolder" placeholder="请输入专利权人" />
          </el-form-item>

          <el-form-item label="申请日期" prop="applicationDate">
            <el-date-picker
              v-model="formData.applicationDate"
              type="date"
              placeholder="请选择申请日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item label="授权日期" prop="authorizationDate">
            <el-date-picker
              v-model="formData.authorizationDate"
              type="date"
              placeholder="请选择授权日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item label="专利状态" prop="patentStatus">
            <el-select v-model="formData.patentStatus" placeholder="请选择专利状态">
              <el-option label="已申请" value="applied" />
              <el-option label="已授权" value="authorized" />
              <el-option label="已转让" value="transferred" />
              <el-option label="已失效" value="expired" />
            </el-select>
          </el-form-item>

          <el-form-item label="专利摘要" prop="abstract">
            <el-input
              v-model="formData.abstract"
              type="textarea"
              :rows="4"
              placeholder="请输入专利摘要"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 著作信息 -->
        <div class="form-section" v-if="formData.type === 'book'">
          <div class="section-title">著作信息</div>

          <el-form-item label="著作类型" prop="bookType">
            <el-select v-model="formData.bookType" placeholder="请选择著作类型">
              <el-option label="专著" value="monograph" />
              <el-option label="编著" value="compilation" />
              <el-option label="译著" value="translation" />
              <el-option label="教材" value="textbook" />
            </el-select>
          </el-form-item>

          <el-form-item label="主编/作者" prop="author">
            <el-input v-model="formData.author" placeholder="请输入主编或作者姓名" />
          </el-form-item>

          <el-form-item label="参编人员" prop="coAuthors">
            <el-input
              v-model="formData.coAuthors"
              type="textarea"
              :rows="2"
              placeholder="请输入参编人员，多个用逗号分隔"
            />
          </el-form-item>

          <el-form-item label="出版社" prop="publisher">
            <el-input v-model="formData.publisher" placeholder="请输入出版社名称" />
          </el-form-item>

          <el-form-item label="ISBN" prop="isbn">
            <el-input v-model="formData.isbn" placeholder="请输入ISBN" />
          </el-form-item>

          <el-form-item label="出版日期" prop="publishDate">
            <el-date-picker
              v-model="formData.publishDate"
              type="date"
              placeholder="请选择出版日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item label="字数（万字）" prop="wordCount">
            <el-input-number v-model="formData.wordCount" :min="0" placeholder="请输入字数" />
          </el-form-item>

          <el-form-item label="内容简介" prop="abstract">
            <el-input
              v-model="formData.abstract"
              type="textarea"
              :rows="4"
              placeholder="请输入内容简介"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 获奖信息 -->
        <div class="form-section" v-if="formData.type === 'award'">
          <div class="section-title">获奖信息</div>

          <el-form-item label="奖项名称" prop="awardName">
            <el-input v-model="formData.awardName" placeholder="请输入奖项名称" />
          </el-form-item>

          <el-form-item label="奖项级别" prop="awardLevel">
            <el-select v-model="formData.awardLevel" placeholder="请选择奖项级别">
              <el-option label="国家级" value="national" />
              <el-option label="省部级" value="provincial" />
              <el-option label="市级" value="municipal" />
              <el-option label="院级" value="hospital" />
            </el-select>
          </el-form-item>

          <el-form-item label="奖项等级" prop="awardGrade">
            <el-select v-model="formData.awardGrade" placeholder="请选择奖项等级">
              <el-option label="特等奖" value="special" />
              <el-option label="一等奖" value="first" />
              <el-option label="二等奖" value="second" />
              <el-option label="三等奖" value="third" />
              <el-option label="优秀奖" value="excellent" />
            </el-select>
          </el-form-item>

          <el-form-item label="获奖人" prop="awardee">
            <el-input v-model="formData.awardee" placeholder="请输入获奖人，多个用逗号分隔" />
          </el-form-item>

          <el-form-item label="颁奖单位" prop="awardOrganization">
            <el-input v-model="formData.awardOrganization" placeholder="请输入颁奖单位" />
          </el-form-item>

          <el-form-item label="获奖日期" prop="awardDate">
            <el-date-picker
              v-model="formData.awardDate"
              type="date"
              placeholder="请选择获奖日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item label="证书编号" prop="certificateNumber">
            <el-input v-model="formData.certificateNumber" placeholder="请输入证书编号" />
          </el-form-item>

          <el-form-item label="获奖说明" prop="abstract">
            <el-input
              v-model="formData.abstract"
              type="textarea"
              :rows="4"
              placeholder="请输入获奖说明"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 成果转化信息 -->
        <div class="form-section" v-if="formData.type === 'transformation'">
          <div class="section-title">成果转化信息</div>

          <el-form-item label="转化类型" prop="transformationType">
            <el-select v-model="formData.transformationType" placeholder="请选择转化类型">
              <el-option label="技术转让" value="tech_transfer" />
              <el-option label="技术许可" value="tech_license" />
              <el-option label="技术入股" value="tech_equity" />
              <el-option label="成果应用" value="application" />
              <el-option label="产业化" value="industrialization" />
            </el-select>
          </el-form-item>

          <el-form-item label="转化成果" prop="transformationResult">
            <el-input v-model="formData.transformationResult" placeholder="请输入转化成果名称" />
          </el-form-item>

          <el-form-item label="合作单位" prop="partnerOrganization">
            <el-input v-model="formData.partnerOrganization" placeholder="请输入合作单位" />
          </el-form-item>

          <el-form-item label="负责人" prop="principal">
            <el-input v-model="formData.principal" placeholder="请输入负责人姓名" />
          </el-form-item>

          <el-form-item label="转化金额（万元）" prop="transformationAmount">
            <el-input-number v-model="formData.transformationAmount" :min="0" :precision="2" placeholder="请输入转化金额" />
          </el-form-item>

          <el-form-item label="签约日期" prop="contractDate">
            <el-date-picker
              v-model="formData.contractDate"
              type="date"
              placeholder="请选择签约日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>

          <el-form-item label="转化状态" prop="transformationStatus">
            <el-select v-model="formData.transformationStatus" placeholder="请选择转化状态">
              <el-option label="洽谈中" value="negotiating" />
              <el-option label="已签约" value="signed" />
              <el-option label="实施中" value="implementing" />
              <el-option label="已完成" value="completed" />
            </el-select>
          </el-form-item>

          <el-form-item label="转化说明" prop="abstract">
            <el-input
              v-model="formData.abstract"
              type="textarea"
              :rows="4"
              placeholder="请输入转化说明"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 附件上传 -->
        <div class="form-section">
          <div class="section-title">附件材料</div>

          <el-form-item label="附件上传">
            <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :file-list="fileList"
              :on-change="handleFileChange"
              :on-remove="handleFileRemove"
              multiple
            >
              <el-button type="primary" :icon="Upload">选择文件</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  支持上传PDF、Word、Excel、图片等格式，单个文件不超过10MB
                </div>
              </template>
            </el-upload>
          </el-form-item>
        </div>

        <!-- 备注信息 -->
        <div class="form-section">
          <div class="section-title">备注信息</div>

          <el-form-item label="备注">
            <el-input
              v-model="formData.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 操作按钮 -->
        <el-form-item>
          <template v-if="canOperateCurrentForm">
            <el-button type="primary" @click="handleSubmit" :loading="loading">提交审核</el-button>
            <el-button @click="handleSaveDraft" :loading="loading">保存草稿</el-button>
          </template>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAchievementStore } from '@/store/achievement'
import { useDictStore } from '@/store/dict'
import { useUserStore } from '@/store/user'
import { getProjectArchiveList } from '@/api/project'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { usePermissionStore } from '@/store/permission'

const router = useRouter()
const route = useRoute()
const achievementStore = useAchievementStore()
const dictStore = useDictStore()
const userStore = useUserStore()
const permStore = usePermissionStore()
const deptOptions = computed(() => dictStore.deptList)

// 是否编辑模式
const isEdit = ref(false)
const achievementId = ref(null)

// 表单引用
const formRef = ref(null)

// 加载状态
const loading = ref(false)
const projectLoading = ref(false)

// 项目列表
const projectList = ref([])
const selectedArchiveProject = computed(() =>
  projectList.value.find(project => String(project.id) === String(formData.projectId))
)
const routeProjectId = computed(() => route.query.projectId ? String(route.query.projectId) : '')
const canOperateCurrentForm = computed(() => (
  isEdit.value ? permStore.canManageAchievement : permStore.canCreateAchievement
))

// 文件列表
const fileList = ref([])

// 表单数据
const formData = reactive({
  type: 'paper',
  title: '',
  department: '',
  projectId: '',
  // 论文字段
  author: '',
  correspondingAuthor: '',
  coAuthors: '',
  journalName: '',
  journalZone: '',
  impactFactor: null,
  publishDate: '',
  doi: '',
  // 专利字段
  patentType: '',
  patentNumber: '',
  inventor: '',
  patentHolder: '',
  applicationDate: '',
  authorizationDate: '',
  patentStatus: '',
  // 著作字段
  bookType: '',
  publisher: '',
  isbn: '',
  wordCount: null,
  // 获奖字段
  awardName: '',
  awardLevel: '',
  awardGrade: '',
  awardee: '',
  awardOrganization: '',
  awardDate: '',
  certificateNumber: '',
  // 成果转化字段
  transformationType: '',
  transformationResult: '',
  partnerOrganization: '',
  principal: '',
  transformationAmount: null,
  contractDate: '',
  transformationStatus: '',
  // 通用字段
  abstract: '',
  remark: ''
})

// 表单验证规则
const formRules = reactive({
  type: [{ required: true, message: '请选择成果类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入成果名称', trigger: 'blur' }],
  department: [{ required: true, message: '请选择所属科室', trigger: 'change' }]
})

// 页面加载
onMounted(async () => {
  await dictStore.loadDeptList()
  await loadArchivedProjects()
  if (routeProjectId.value) {
    ensureProjectInOptions({
      projectId: routeProjectId.value,
      projectCode: route.query.projectCode || '',
      projectName: route.query.projectName || '',
      department: route.query.department || '',
      creator: route.query.leader || ''
    })
    formData.projectId = routeProjectId.value
    if (!formData.department && route.query.department) {
      formData.department = route.query.department
    }
  }
  // 检查是否为编辑模式
  if (route.params.id) {
    isEdit.value = true
    achievementId.value = route.params.id
    if (!permStore.canManageAchievement) {
      ElMessage.error('当前角色无权编辑成果')
      router.back()
      return
    }
    await loadAchievementData()
    return
  }

  if (!permStore.canCreateAchievement) {
    ElMessage.error('当前角色无权登记成果')
    router.back()
  }
})

// 加载成果数据
const loadAchievementData = async () => {
  try {
    loading.value = true
    await achievementStore.fetchAchievementDetail(achievementId.value)
    const data = achievementStore.currentAchievement
    Object.assign(formData, data)
    ensureProjectInOptions(data)
  } catch (error) {
    ElMessage.error('加载成果数据失败')
  } finally {
    loading.value = false
  }
}

const loadArchivedProjects = async () => {
  try {
    projectLoading.value = true
    const response = await getProjectArchiveList({
      page: 1,
      pageSize: 500,
      status: 'archived'
    })
    if (response.code === 200) {
      projectList.value = response.data?.list || []
      if (routeProjectId.value) {
        ensureProjectInOptions({
          projectId: routeProjectId.value,
          projectCode: route.query.projectCode || '',
          projectName: route.query.projectName || '',
          department: route.query.department || '',
          creator: route.query.leader || ''
        })
      }
      ensureProjectInOptions(formData)
      return
    }
    ElMessage.error(response.message || '加载归档项目失败')
  } catch (error) {
    ElMessage.error('加载归档项目失败')
  } finally {
    projectLoading.value = false
  }
}

const ensureProjectInOptions = (data) => {
  const projectId = data?.projectId
  if (!projectId) {
    return
  }
  const exists = projectList.value.some(project => String(project.id) === String(projectId))
  if (exists) {
    return
  }
  projectList.value.unshift({
    id: projectId,
    projectCode: data.projectCode || '',
    projectName: data.projectName || `项目${projectId}`,
    department: data.department || '',
    leader: data.creator || ''
  })
}

const getProjectOptionLabel = (project) => {
  const name = project.projectName || project.name || `项目${project.id}`
  const code = project.projectCode || project.code || '-'
  return `${name}（${code}）`
}

const mapLeaderToTypeField = (leader) => {
  if (!leader) {
    return
  }
  if (formData.type === 'paper' || formData.type === 'book') {
    if (!formData.author) {
      formData.author = leader
    }
    return
  }
  if (formData.type === 'patent') {
    if (!formData.inventor) {
      formData.inventor = leader
    }
    return
  }
  if (formData.type === 'award') {
    if (!formData.awardee) {
      formData.awardee = leader
    }
    return
  }
  if (formData.type === 'transformation' && !formData.principal) {
    formData.principal = leader
  }
}

const handleProjectSelect = (projectId) => {
  if (!projectId) {
    return
  }
  const project = projectList.value.find(item => String(item.id) === String(projectId))
  if (!project) {
    return
  }
  formData.department = project.department || formData.department
  mapLeaderToTypeField(project.leader || '')
}

// 类型变化
const handleTypeChange = () => {
  if (selectedArchiveProject.value) {
    mapLeaderToTypeField(selectedArchiveProject.value.leader || '')
  }
  // 清空类型相关字段
  formRef.value?.clearValidate()
}

// 文件变化
const handleFileChange = (file, files) => {
  fileList.value = files
}

// 删除文件
const handleFileRemove = (file, files) => {
  fileList.value = files
}

// 提交审核
const handleSubmit = async () => {
  if (!canOperateCurrentForm.value) {
    ElMessage.error('当前角色无权操作成果')
    return
  }
  try {
    await formRef.value.validate()
    loading.value = true

    if (isEdit.value) {
      await achievementStore.modifyAchievement(achievementId.value, formData)
      await achievementStore.submitAchievementForReview(achievementId.value)
    } else {
      const result = await achievementStore.addAchievement({ ...formData, status: 'pending' })
      // 假设返回的数据中包含新创建的成果ID
      if (result.data && result.data.id) {
        await achievementStore.submitAchievementForReview(result.data.id)
      }
    }

    ElMessage.success('提交成功')
    router.back()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '提交失败')
    }
  } finally {
    loading.value = false
  }
}

// 保存草稿
const handleSaveDraft = async () => {
  if (!canOperateCurrentForm.value) {
    ElMessage.error('当前角色无权操作成果')
    return
  }
  try {
    loading.value = true

    if (isEdit.value) {
      await achievementStore.modifyAchievement(achievementId.value, formData)
    } else {
      await achievementStore.addAchievement({ ...formData, status: 'draft' })
    }

    ElMessage.success('保存成功')
    router.back()
  } catch (error) {
    ElMessage.error(error.message || '保存失败')
  } finally {
    loading.value = false
  }
}

// 取消
const handleCancel = () => {
  router.back()
}

// 返回
const handleBack = () => {
  router.back()
}
</script>

<style scoped>
.achievement-register-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.form-card {
  max-width: 900px;
  margin: 0 auto;
}

.form-section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409EFF;
}

.upload-demo {
  width: 100%;
}

.project-picker {
  display: flex;
  gap: 12px;
  width: 100%;
}

.project-select {
  flex: 1;
}

.project-hint {
  margin-top: 8px;
  color: #606266;
  font-size: 12px;
}

.el-upload__tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
}
</style>
