<template>
  <div class="achievement-detail-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-page-header @back="handleBack" title="返回">
        <template #content>
          <h2>成果详情</h2>
        </template>
      </el-page-header>
      <div class="header-actions">
        <el-button v-if="canEdit" type="primary" :icon="Edit" @click="handleEdit">编辑</el-button>
        <el-button v-if="canSubmit" type="success" :icon="Check" @click="handleSubmit">提交审核</el-button>
        <el-button v-if="canReview" type="warning" :icon="Document" @click="showReviewDialog = true">审核</el-button>
        <el-button v-if="canArchive" type="info" :icon="FolderOpened" @click="handleArchive">归档</el-button>
        <el-button :icon="Download" @click="handleExport">导出</el-button>
      </div>
    </div>

    <!-- 成果信息 -->
    <el-card class="info-card" shadow="never" v-loading="achievementStore.loading">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
          <div class="header-tags">
            <el-tag :type="getTypeTagType(achievement.type)">{{ getTypeLabel(achievement.type) }}</el-tag>
            <el-tag :type="getStatusTagType(achievement.status)">{{ getStatusLabel(achievement.status) }}</el-tag>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="成果名称" :span="2">
          <strong>{{ achievement.title }}</strong>
        </el-descriptions-item>
        <el-descriptions-item label="所属科室">{{ achievement.department }}</el-descriptions-item>
        <el-descriptions-item label="关联项目">
          <el-link v-if="achievement.projectId" type="primary" @click="viewProject(achievement.projectId)">
            {{ achievement.projectName }}
          </el-link>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="登记人">{{ achievement.creator }}</el-descriptions-item>
        <el-descriptions-item label="登记时间">{{ achievement.createTime }}</el-descriptions-item>

        <!-- 论文信息 -->
        <template v-if="achievement.type === 'paper'">
          <el-descriptions-item label="第一作者">{{ achievement.author }}</el-descriptions-item>
          <el-descriptions-item label="通讯作者">{{ achievement.correspondingAuthor }}</el-descriptions-item>
          <el-descriptions-item label="其他作者" :span="2">{{ achievement.coAuthors }}</el-descriptions-item>
          <el-descriptions-item label="期刊名称">{{ achievement.journalName }}</el-descriptions-item>
          <el-descriptions-item label="期刊分区">{{ achievement.journalZone }}</el-descriptions-item>
          <el-descriptions-item label="影响因子">{{ achievement.impactFactor }}</el-descriptions-item>
          <el-descriptions-item label="发表日期">{{ achievement.publishDate }}</el-descriptions-item>
          <el-descriptions-item label="DOI" :span="2">{{ achievement.doi }}</el-descriptions-item>
          <el-descriptions-item label="论文摘要" :span="2">{{ achievement.abstract }}</el-descriptions-item>
        </template>

        <!-- 专利信息 -->
        <template v-if="achievement.type === 'patent'">
          <el-descriptions-item label="专利类型">{{ achievement.patentType }}</el-descriptions-item>
          <el-descriptions-item label="专利号">{{ achievement.patentNumber }}</el-descriptions-item>
          <el-descriptions-item label="发明人" :span="2">{{ achievement.inventor }}</el-descriptions-item>
          <el-descriptions-item label="专利权人" :span="2">{{ achievement.patentHolder }}</el-descriptions-item>
          <el-descriptions-item label="申请日期">{{ achievement.applicationDate }}</el-descriptions-item>
          <el-descriptions-item label="授权日期">{{ achievement.authorizationDate }}</el-descriptions-item>
          <el-descriptions-item label="专利状态">{{ achievement.patentStatus }}</el-descriptions-item>
          <el-descriptions-item label="专利摘要" :span="2">{{ achievement.abstract }}</el-descriptions-item>
        </template>

        <!-- 著作信息 -->
        <template v-if="achievement.type === 'book'">
          <el-descriptions-item label="著作类型">{{ achievement.bookType }}</el-descriptions-item>
          <el-descriptions-item label="主编/作者">{{ achievement.author }}</el-descriptions-item>
          <el-descriptions-item label="参编人员" :span="2">{{ achievement.coAuthors }}</el-descriptions-item>
          <el-descriptions-item label="出版社">{{ achievement.publisher }}</el-descriptions-item>
          <el-descriptions-item label="ISBN">{{ achievement.isbn }}</el-descriptions-item>
          <el-descriptions-item label="出版日期">{{ achievement.publishDate }}</el-descriptions-item>
          <el-descriptions-item label="字数">{{ achievement.wordCount }} 万字</el-descriptions-item>
          <el-descriptions-item label="内容简介" :span="2">{{ achievement.abstract }}</el-descriptions-item>
        </template>

        <!-- 获奖信息 -->
        <template v-if="achievement.type === 'award'">
          <el-descriptions-item label="奖项名称" :span="2">{{ achievement.awardName }}</el-descriptions-item>
          <el-descriptions-item label="奖项级别">{{ achievement.awardLevel }}</el-descriptions-item>
          <el-descriptions-item label="奖项等级">{{ achievement.awardGrade }}</el-descriptions-item>
          <el-descriptions-item label="获奖人" :span="2">{{ achievement.awardee }}</el-descriptions-item>
          <el-descriptions-item label="颁奖单位">{{ achievement.awardOrganization }}</el-descriptions-item>
          <el-descriptions-item label="获奖日期">{{ achievement.awardDate }}</el-descriptions-item>
          <el-descriptions-item label="证书编号">{{ achievement.certificateNumber }}</el-descriptions-item>
          <el-descriptions-item label="获奖说明" :span="2">{{ achievement.abstract }}</el-descriptions-item>
        </template>

        <!-- 成果转化信息 -->
        <template v-if="achievement.type === 'transformation'">
          <el-descriptions-item label="转化类型">{{ achievement.transformationType }}</el-descriptions-item>
          <el-descriptions-item label="转化成果">{{ achievement.transformationResult }}</el-descriptions-item>
          <el-descriptions-item label="合作单位">{{ achievement.partnerOrganization }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ achievement.principal }}</el-descriptions-item>
          <el-descriptions-item label="转化金额">{{ achievement.transformationAmount }} 万元</el-descriptions-item>
          <el-descriptions-item label="签约日期">{{ achievement.contractDate }}</el-descriptions-item>
          <el-descriptions-item label="转化状态">{{ achievement.transformationStatus }}</el-descriptions-item>
          <el-descriptions-item label="转化说明" :span="2">{{ achievement.abstract }}</el-descriptions-item>
        </template>

        <el-descriptions-item label="备注" :span="2">{{ achievement.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 附件材料 -->
    <el-card class="attachment-card" shadow="never" v-if="achievement.attachments && achievement.attachments.length > 0">
      <template #header>
        <span>附件材料</span>
      </template>
      <el-table :data="achievement.attachments" stripe>
        <el-table-column prop="name" label="文件名" />
        <el-table-column prop="size" label="大小" width="120" />
        <el-table-column prop="uploadTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handlePreview(row)">预览</el-button>
            <el-button link type="primary" :icon="Download" @click="handleDownload(row)">下载</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 审核历史 -->
    <el-card class="review-history-card" shadow="never" v-if="reviewHistory.length > 0">
      <template #header>
        <span>审核历史</span>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="item in reviewHistory"
          :key="item.id"
          :timestamp="item.reviewTime"
          placement="top"
        >
          <el-card>
            <div class="timeline-header">
              <span class="reviewer">{{ item.reviewer }}</span>
              <el-tag :type="item.result === 'approved' ? 'success' : 'danger'" size="small">
                {{ item.result === 'approved' ? '通过' : '驳回' }}
              </el-tag>
            </div>
            <div class="timeline-content">
              <p><strong>审核意见：</strong>{{ item.comment }}</p>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 审核对话框 -->
    <el-dialog
      v-model="showReviewDialog"
      title="成果审核"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="100px">
        <el-form-item label="审核结果" prop="result">
          <el-radio-group v-model="reviewForm.result">
            <el-radio value="approved">通过</el-radio>
            <el-radio value="rejected">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="comment">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入审核意见"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="handleReviewSubmit" :loading="reviewLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAchievementStore } from '@/store/achievement'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { usePermissionStore } from '@/store/permission'
import { archiveAchievement, getAchievementReviewHistory } from '@/api/achievement'
import {
  Edit,
  Check,
  Document,
  FolderOpened,
  Download,
  View
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const achievementStore = useAchievementStore()
const userStore = useUserStore()
const permStore = usePermissionStore()
const basePath = computed(() => userStore.homeRoute)

// 成果ID
const achievementId = ref(route.params.id)

// 成果数据
const achievement = computed(() => achievementStore.currentAchievement || {})

// 审核历史
const reviewHistory = ref([])

// 审核对话框
const showReviewDialog = ref(false)
const reviewLoading = ref(false)
const reviewFormRef = ref(null)
const reviewForm = reactive({
  result: 'approved',
  comment: ''
})
const reviewRules = {
  result: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  comment: [{ required: true, message: '请输入审核意见', trigger: 'blur' }]
}

// 权限判断
const canEdit = computed(() => {
  return achievement.value.status === 'draft' && permStore.canManageAchievement
})

const canSubmit = computed(() => {
  return achievement.value.status === 'draft' && permStore.canManageAchievement
})

const canReview = computed(() => {
  return achievement.value.canReview === true
})

const canArchive = computed(() => {
  return achievement.value.status === 'approved' && permStore.canArchiveAchievement
})

// 页面加载
onMounted(async () => {
  await loadAchievementDetail()
  await loadReviewHistory()
})

// 加载成果详情
const loadAchievementDetail = async () => {
  try {
    await achievementStore.fetchAchievementDetail(achievementId.value)
  } catch (error) {
    ElMessage.error('加载成果详情失败')
  }
}

// 加载审核历史
const loadReviewHistory = async () => {
  try {
    const res = await getAchievementReviewHistory(achievementId.value)
    reviewHistory.value = res.data || []
  } catch (error) {
    console.error('加载审核历史失败', error)
  }
}

// 获取类型标签
const getTypeLabel = (type) => {
  const typeMap = {
    paper: '论文',
    patent: '专利',
    book: '著作',
    award: '获奖',
    transformation: '成果转化'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type) => {
  const typeMap = {
    paper: 'success',
    patent: 'warning',
    book: 'danger',
    award: 'info',
    transformation: ''
  }
  return typeMap[type] || ''
}

// 获取状态标签
const getStatusLabel = (status) => {
  const statusMap = {
    draft: '草稿',
    pending: '待审核',
    approved: '已通过',
    rejected: '已驳回',
    archived: '已归档'
  }
  return statusMap[status] || status
}

const getStatusTagType = (status) => {
  const statusMap = {
    draft: 'info',
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    archived: ''
  }
  return statusMap[status] || ''
}

// 返回
const handleBack = () => {
  router.back()
}

// 编辑
const handleEdit = () => {
  router.push(`${basePath.value}/achievement/edit/${achievementId.value}`)
}

// 提交审核
const handleSubmit = async () => {
  try {
    await ElMessageBox.confirm('确认提交该成果进行审核？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await achievementStore.submitAchievementForReview(achievementId.value)
    ElMessage.success('提交成功')
    await loadAchievementDetail()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '提交失败')
    }
  }
}

// 审核提交
const handleReviewSubmit = async () => {
  try {
    await reviewFormRef.value.validate()
    reviewLoading.value = true

    await achievementStore.reviewAchievementItem(achievementId.value, {
      status: reviewForm.result,
      comment: reviewForm.comment
    })

    ElMessage.success('审核成功')
    showReviewDialog.value = false
    await loadAchievementDetail()
    await loadReviewHistory()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '审核失败')
    }
  } finally {
    reviewLoading.value = false
  }
}

// 归档
const handleArchive = async () => {
  try {
    await ElMessageBox.confirm('确认归档该成果？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await archiveAchievement(achievementId.value)
    ElMessage.success('归档成功')
    await loadAchievementDetail()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '归档失败')
    }
  }
}

// 导出
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

// 查看项目
const viewProject = (projectId) => {
  router.push(`${basePath.value}/project/detail/${projectId}`)
}

// 预览附件
const handlePreview = (file) => {
  ElMessage.info('预览功能开发中...')
}

// 下载附件
const handleDownload = (file) => {
  ElMessage.info('下载功能开发中...')
}
</script>

<style scoped>
.achievement-detail-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.info-card,
.attachment-card,
.review-history-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-tags {
  display: flex;
  gap: 8px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.reviewer {
  font-weight: bold;
  color: #303133;
}

.timeline-content p {
  margin: 5px 0;
  color: #606266;
}
</style>

