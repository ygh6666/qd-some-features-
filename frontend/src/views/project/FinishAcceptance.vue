<template>
  <div class="finish-acceptance-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="验收状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待验收" value="pending" />
            <el-option label="验收中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="未通过" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span class="title">结题验收列表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectCode" label="项目编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="100" />
        <el-table-column prop="department" label="所属科室" width="130" />
        <el-table-column prop="submitDate" label="提交日期" width="120" />
        <el-table-column prop="status" label="验收状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'pending'" type="warning">待验收</el-tag>
            <el-tag v-else-if="row.status === 'reviewing'" type="primary">验收中</el-tag>
            <el-tag v-else-if="row.status === 'approved'" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 'rejected'" type="danger">未通过</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button
              v-if="permStore.canReviewProjectLifecycle && (row.status === 'pending' || row.status === 'reviewing')"
              link
              type="success"
              @click="handleAccept(row)"
            >
              通过验收
            </el-button>
            <el-button
              v-if="permStore.canReviewProjectLifecycle && (row.status === 'pending' || row.status === 'reviewing')"
              link
              type="danger"
              @click="handleReject(row)"
            >
              不通过
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form :model="reviewForm" label-width="100px" ref="reviewFormRef" :rules="reviewRules">
        <el-form-item label="验收评分" prop="score">
          <el-rate v-model="reviewForm.score" :max="5" show-text :texts="['不合格', '需改进', '合格', '良好', '优秀']" />
        </el-form-item>
        <el-form-item label="验收意见" prop="comment">
          <el-input v-model="reviewForm.comment" type="textarea" :rows="4" placeholder="请输入验收意见" />
        </el-form-item>
        <el-form-item label="成果评价" prop="achievementEval">
          <el-input v-model="reviewForm.achievementEval" type="textarea" :rows="3" placeholder="请输入项目成果评价" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确认提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="结题详情" width="750px" destroy-on-close>
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="项目编号">{{ currentRow.projectCode }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentRow.projectName }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ currentRow.leader }}</el-descriptions-item>
        <el-descriptions-item label="所属科室">{{ currentRow.department }}</el-descriptions-item>
        <el-descriptions-item label="提交日期">{{ currentRow.submitDate }}</el-descriptions-item>
        <el-descriptions-item label="验收状态">{{ statusTextMap[currentRow.status] }}</el-descriptions-item>
        <el-descriptions-item label="研究目标完成情况" :span="2">{{ currentRow.objectiveCompletion }}</el-descriptions-item>
        <el-descriptions-item label="主要研究成果" :span="2">{{ currentRow.achievements }}</el-descriptions-item>
        <el-descriptions-item label="经费使用情况" :span="2">
          总预算{{ currentRow.budget }}万元，实际支出{{ currentRow.spent }}万元
        </el-descriptions-item>
        <el-descriptions-item label="验收意见" :span="2" v-if="currentRow.reviewComment">{{ currentRow.reviewComment }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getFinishAcceptanceList, reviewProjectFinish } from '@/api/project'
import { usePermissionStore } from '@/store/permission'

const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const reviewAction = ref('')
const currentRow = ref(null)
const reviewFormRef = ref(null)
const permStore = usePermissionStore()
const statusTextMap = { pending: '待验收', reviewing: '验收中', approved: '已通过', rejected: '未通过' }

const reviewForm = reactive({ score: 0, comment: '', achievementEval: '' })
const reviewRules = {
  score: [{ required: true, message: '请选择评分', trigger: 'change' }],
  comment: [{ required: true, message: '请输入验收意见', trigger: 'blur' }]
}

const searchForm = reactive({ projectName: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getFinishAcceptanceList({
      page: pagination.page,
      size: pagination.size,
      projectName: searchForm.projectName,
      status: searchForm.status
    })
    if (res.code === 200) {
      tableData.value = res.data.list || res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e) {
    console.error('获取结题验收列表失败:', e)
    ElMessage.error('获取结题验收列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  Object.assign(searchForm, { projectName: '', status: '' })
  handleSearch()
}

const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

const handleAccept = (row) => {
  if (!permStore.canReviewProjectLifecycle) {
    ElMessage.warning('当前角色无权审核')
    return
  }
  currentRow.value = row
  dialogTitle.value = '验收通过'
  reviewAction.value = 'approved'
  Object.assign(reviewForm, { score: 0, comment: '', achievementEval: '' })
  dialogVisible.value = true
}

const handleReject = (row) => {
  if (!permStore.canReviewProjectLifecycle) {
    ElMessage.warning('当前角色无权审核')
    return
  }
  currentRow.value = row
  dialogTitle.value = '验收不通过'
  reviewAction.value = 'rejected'
  Object.assign(reviewForm, { score: 0, comment: '', achievementEval: '' })
  dialogVisible.value = true
}

const submitReview = async () => {
  if (!permStore.canReviewProjectLifecycle) {
    ElMessage.warning('当前角色无权审核')
    return
  }
  try {
    await reviewFormRef.value.validate()
    const res = await reviewProjectFinish(currentRow.value.id, {
      status: reviewAction.value,
      score: reviewForm.score,
      comment: reviewForm.comment,
      achievementEval: reviewForm.achievementEval
    })
    if (res.code === 200) {
      ElMessage.success(reviewAction.value === 'approved' ? '验收通过' : '已驳回')
      dialogVisible.value = false
      loadData()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('提交审核失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.finish-acceptance-container { padding: 20px; }
.search-card { margin-bottom: 20px; }
.search-form { margin-bottom: 0; }
.table-card { min-height: 600px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header .title { font-size: 16px; font-weight: 600; color: #303133; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
