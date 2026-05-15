<template>
  <div class="ethics-review-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">伦理评审</h2>
      <p class="page-desc">对涉及人或动物的研究项目进行伦理评审</p>
    </div>

    <!-- 我的审查任务 -->
    <el-card class="task-card">
      <template #header>
        <div class="card-header">
          <span>我的审查任务</span>
          <el-radio-group v-model="taskFilter" size="small">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="pending">待审查</el-radio-button>
            <el-radio-button value="completed">已完成</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="filteredTasks" stripe style="width: 100%">
        <el-table-column prop="applicationNo" label="申请编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="reviewRole" label="审查角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reviewRole === 'primary' ? 'danger' : ''" size="small">
              {{ row.reviewRole === 'primary' ? '主审' : '参审' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewMethod" label="审查方式" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reviewMethod === 'meeting' ? 'warning' : 'success'" size="small">
              {{ row.reviewMethod === 'meeting' ? '会议审查' : '快速审查' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止日期" width="110" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleReview(row)" v-if="row.status === 'pending'">
              审查
            </el-button>
            <el-button type="primary" link size="small" @click="handleViewOpinion(row)" v-else>
              查看
            </el-button>
            <el-button type="success" link size="small" @click="handleDownload(row)">
              材料
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 审查对话框 -->
    <el-dialog v-model="reviewDialogVisible" title="伦理评审" width="900px" top="5vh">
      <div class="review-content" v-if="currentTask">
        <!-- 项目信息 -->
        <div class="section">
          <h4 class="section-title">项目信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="申请编号">{{ currentTask.applicationNo }}</el-descriptions-item>
            <el-descriptions-item label="审查方式">
              {{ currentTask.reviewMethod === 'meeting' ? '会议审查' : '快速审查' }}
            </el-descriptions-item>
            <el-descriptions-item label="项目名称" :span="2">{{ currentTask.projectName }}</el-descriptions-item>
            <el-descriptions-item label="申请人">{{ currentTask.applicant }}</el-descriptions-item>
            <el-descriptions-item label="所属科室">{{ currentTask.department }}</el-descriptions-item>
            <el-descriptions-item label="研究类型">{{ currentTask.researchType }}</el-descriptions-item>
            <el-descriptions-item label="研究对象">{{ currentTask.subjects }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 伦理审查要点 -->
        <div class="section">
          <h4 class="section-title">伦理审查要点</h4>
          <el-table :data="reviewPoints" size="small" border>
            <el-table-column prop="category" label="审查类别" width="120" />
            <el-table-column prop="item" label="审查要点" min-width="250" />
            <el-table-column prop="evaluation" label="评价" width="150">
              <template #default="{ row }">
                <el-radio-group v-model="row.evaluation" size="small">
                  <el-radio-button value="qualified">合格</el-radio-button>
                  <el-radio-button value="unqualified">不合格</el-radio-button>
                  <el-radio-button value="na">不适用</el-radio-button>
                </el-radio-group>
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="意见" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.comment" size="small" placeholder="填写意见" />
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 审查意见 -->
        <div class="section">
          <h4 class="section-title">审查意见</h4>
          <el-form :model="reviewForm" label-width="100px">
            <el-form-item label="审查建议">
              <el-radio-group v-model="reviewForm.suggestion">
                <el-radio value="approve">同意开展研究</el-radio>
                <el-radio value="conditional">修改后同意</el-radio>
                <el-radio value="resubmit">修改后重审</el-radio>
                <el-radio value="reject">不同意开展研究</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="主要问题" v-if="reviewForm.suggestion !== 'approve'">
              <el-input
                v-model="reviewForm.issues"
                type="textarea"
                :rows="3"
                placeholder="请描述主要问题"
              />
            </el-form-item>

            <el-form-item label="修改建议" v-if="reviewForm.suggestion === 'conditional' || reviewForm.suggestion === 'resubmit'">
              <el-input
                v-model="reviewForm.modifications"
                type="textarea"
                :rows="3"
                placeholder="请提出具体修改建议"
              />
            </el-form-item>

            <el-form-item label="综合意见">
              <el-input
                v-model="reviewForm.opinion"
                type="textarea"
                :rows="4"
                placeholder="请输入综合审查意见"
              />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="info" @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" @click="handleSubmitReview">提交审查意见</el-button>
      </template>
    </el-dialog>

    <!-- 查看意见对话框 -->
    <el-dialog v-model="opinionDialogVisible" title="审查意见" width="700px">
      <div v-if="currentTask">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="申请编号">{{ currentTask.applicationNo }}</el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ currentTask.projectName }}</el-descriptions-item>
          <el-descriptions-item label="审查建议">
            <el-tag :type="getSuggestionTag(currentTask.suggestion)">
              {{ getSuggestionText(currentTask.suggestion) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审查意见">{{ currentTask.opinion }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentTask.submitTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useEthicsStore } from '@/store/ethics'
import { getMyReviewTasks, saveReviewDraft, submitReview, downloadReviewMaterials } from '@/api/ethics'

const ethicsStore = useEthicsStore()
const reviewDialogVisible = ref(false)
const opinionDialogVisible = ref(false)
const currentTask = ref(null)
const taskFilter = ref('all')
const loading = ref(false)

const reviewForm = reactive({
  suggestion: 'approve',
  issues: '',
  modifications: '',
  opinion: ''
})

// 审查任务列表 - 从后端API获取
const taskList = ref([])

// 审查要点
const reviewPoints = ref([
  { category: '科学性', item: '研究设计是否科学合理', evaluation: '', comment: '' },
  { category: '科学性', item: '样本量计算是否充分', evaluation: '', comment: '' },
  { category: '知情同意', item: '知情同意书内容是否完整', evaluation: '', comment: '' },
  { category: '知情同意', item: '知情同意过程是否规范', evaluation: '', comment: '' },
  { category: '风险评估', item: '风险是否充分告知受试者', evaluation: '', comment: '' },
  { category: '风险评估', item: '风险与受益比是否合理', evaluation: '', comment: '' },
  { category: '隐私保护', item: '受试者隐私保护措施是否充分', evaluation: '', comment: '' },
  { category: '隐私保护', item: '数据安全措施是否到位', evaluation: '', comment: '' },
  { category: '受试者保护', item: '受试者权益保障措施是否完善', evaluation: '', comment: '' },
  { category: '受试者保护', item: '不良事件处理预案是否完备', evaluation: '', comment: '' }
])

const filteredTasks = computed(() => {
  if (taskFilter.value === 'all') return taskList.value
  if (taskFilter.value === 'pending') return taskList.value.filter(t => t.status === 'pending')
  return taskList.value.filter(t => t.status === 'completed')
})

// 从后端加载审查任务
const loadData = async () => {
  loading.value = true
  try {
    const params = {
      status: taskFilter.value === 'all' ? undefined : taskFilter.value,
      page: 1,
      pageSize: 100
    }
    const res = await getMyReviewTasks(params)
    const data = res.data || res
    taskList.value = data.list || []
  } catch (error) {
    console.error('加载审查任务失败:', error)
    taskList.value = []
  } finally {
    loading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadData()
})

const getStatusTag = (status) => {
  const map = { pending: 'warning', completed: 'success' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { pending: '待审查', completed: '已完成' }
  return map[status] || status
}

const getSuggestionTag = (suggestion) => {
  const map = { approve: 'success', conditional: 'warning', resubmit: '', reject: 'danger' }
  return map[suggestion] || 'info'
}

const getSuggestionText = (suggestion) => {
  const map = { approve: '同意开展', conditional: '修改后同意', resubmit: '修改后重审', reject: '不同意' }
  return map[suggestion] || suggestion
}

const handleReview = (row) => {
  currentTask.value = row
  Object.assign(reviewForm, { suggestion: 'approve', issues: '', modifications: '', opinion: '' })
  reviewPoints.value.forEach(p => { p.evaluation = ''; p.comment = '' })
  reviewDialogVisible.value = true
}

const handleViewOpinion = (row) => {
  currentTask.value = row
  opinionDialogVisible.value = true
}

const handleDownload = async (row) => {
  try {
    const res = await downloadReviewMaterials(row.id)
    // 处理文件下载
    const blob = new Blob([res], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `审查材料_${row.applicationNo}.zip`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('开始下载材料')
  } catch (error) {
    ElMessage.error('下载失败：' + (error.message || '未知错误'))
  }
}

const handleSaveDraft = async () => {
  try {
    const reviewPointsData = reviewPoints.value.map(p => ({
      category: p.category,
      item: p.item,
      evaluation: p.evaluation,
      comment: p.comment
    }))

    await saveReviewDraft(currentTask.value.id, {
      suggestion: reviewForm.suggestion,
      mainIssues: reviewForm.issues,
      modificationSuggestions: reviewForm.modifications,
      draftOpinion: reviewForm.opinion,
      reviewPoints: JSON.stringify(reviewPointsData)
    })
    ElMessage.success('草稿已保存')
  } catch (error) {
    ElMessage.error('保存草稿失败：' + (error.message || '未知错误'))
  }
}

const handleSubmitReview = async () => {
  if (!reviewForm.opinion) {
    ElMessage.warning('请输入综合审查意见')
    return
  }

  try {
    const reviewPointsData = reviewPoints.value.map(p => ({
      category: p.category,
      item: p.item,
      evaluation: p.evaluation,
      comment: p.comment
    }))

    await submitReview(currentTask.value.id, {
      suggestion: reviewForm.suggestion,
      mainIssues: reviewForm.issues,
      modificationSuggestions: reviewForm.modifications,
      opinion: reviewForm.opinion,
      reviewPoints: JSON.stringify(reviewPointsData)
    })
    ElMessage.success('审查意见已提交')
    reviewDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('提交失败：' + (error.message || '未知错误'))
  }
}
</script>

<style scoped>
.ethics-review-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.task-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.review-content { max-height: 60vh; overflow-y: auto; }

.section { margin-bottom: 24px; }
.section:last-child { margin-bottom: 0; }
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a3a5f;
  margin: 0 0 12px 0;
  padding-left: 10px;
  border-left: 3px solid #2c80ff;
}
</style>

