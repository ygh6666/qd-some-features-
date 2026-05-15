<template>
  <div class="change-approval-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="变更类型">
          <el-select v-model="searchForm.changeType" placeholder="请选择" clearable>
            <el-option label="人员变更" value="personnel" />
            <el-option label="预算调整" value="budget" />
            <el-option label="研究内容调整" value="content" />
            <el-option label="项目延期" value="extension" />
            <el-option label="其他变更" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待审批" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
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
          <span class="title">变更审批列表</span>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="changeType" label="变更类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getChangeTypeTag(row.changeType)">{{ getChangeTypeText(row.changeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="reason" label="变更原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'pending'" type="warning">待审批</el-tag>
            <el-tag v-else-if="row.status === 'approved'" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 'rejected'" type="danger">已驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button
              v-if="permStore.canReviewProjectLifecycle && row.status === 'pending'"
              link
              type="success"
              @click="handleApprove(row)"
            >
              通过
            </el-button>
            <el-button
              v-if="permStore.canReviewProjectLifecycle && row.status === 'pending'"
              link
              type="danger"
              @click="handleReject(row)"
            >
              驳回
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

    <el-dialog v-model="approvalDialogVisible" :title="approvalTitle" width="500px" destroy-on-close>
      <el-form :model="approvalForm" label-width="100px">
        <el-form-item label="审批意见">
          <el-input v-model="approvalForm.comment" type="textarea" :rows="4" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approvalDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApproval">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="变更详情" width="700px" destroy-on-close>
      <el-descriptions :column="2" border v-if="currentRow">
        <el-descriptions-item label="项目名称" :span="2">{{ currentRow.projectName }}</el-descriptions-item>
        <el-descriptions-item label="变更类型">{{ getChangeTypeText(currentRow.changeType) }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentRow.applicant }}</el-descriptions-item>
        <el-descriptions-item label="申请日期">{{ currentRow.applyDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ currentRow.status === 'pending' ? '待审批' : currentRow.status === 'approved' ? '已通过' : '已驳回' }}
        </el-descriptions-item>
        <el-descriptions-item label="变更原因" :span="2">{{ currentRow.reason }}</el-descriptions-item>
        <el-descriptions-item label="影响分析" :span="2">{{ currentRow.impact }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="currentRow.reviewComment">
          {{ currentRow.reviewComment }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getChangeApprovalList, reviewProjectChange } from '@/api/project'
import { usePermissionStore } from '@/store/permission'

const loading = ref(false)
const approvalDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const approvalTitle = ref('')
const approvalAction = ref('')
const currentRow = ref(null)
const approvalForm = reactive({ comment: '' })
const permStore = usePermissionStore()

const searchForm = reactive({ projectName: '', changeType: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref([])

const getChangeTypeText = (type) => {
  const map = {
    personnel: '人员变更',
    budget: '预算调整',
    content: '研究内容调整',
    extension: '项目延期',
    other: '其他变更'
  }
  return map[type] || type || '-'
}

const getChangeTypeTag = (type) => {
  const map = {
    personnel: 'primary',
    budget: 'warning',
    content: 'success',
    extension: 'info',
    other: ''
  }
  return map[type] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    const response = await getChangeApprovalList({
      projectName: searchForm.projectName,
      changeType: searchForm.changeType,
      status: searchForm.status,
      page: pagination.page,
      pageSize: pagination.size
    })
    if (response.code === 200) {
      tableData.value = response.data.list || response.data.records || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('获取变更审批列表失败:', error)
    ElMessage.error('获取变更审批列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  Object.assign(searchForm, { projectName: '', changeType: '', status: '' })
  handleSearch()
}

const handleView = (row) => {
  currentRow.value = row
  detailDialogVisible.value = true
}

const handleApprove = (row) => {
  if (!permStore.canReviewProjectLifecycle) {
    ElMessage.warning('当前角色无权审核')
    return
  }
  currentRow.value = row
  approvalTitle.value = '审批通过'
  approvalAction.value = 'approved'
  approvalForm.comment = ''
  approvalDialogVisible.value = true
}

const handleReject = (row) => {
  if (!permStore.canReviewProjectLifecycle) {
    ElMessage.warning('当前角色无权审核')
    return
  }
  currentRow.value = row
  approvalTitle.value = '审批驳回'
  approvalAction.value = 'rejected'
  approvalForm.comment = ''
  approvalDialogVisible.value = true
}

const submitApproval = async () => {
  if (!permStore.canReviewProjectLifecycle) {
    ElMessage.warning('当前角色无权审核')
    return
  }
  if (!approvalForm.comment) {
    ElMessage.warning('请输入审批意见')
    return
  }
  try {
    const response = await reviewProjectChange(currentRow.value.id, {
      result: approvalAction.value,
      comment: approvalForm.comment
    })
    if (response.code === 200) {
      ElMessage.success(approvalAction.value === 'approved' ? '审批通过' : '已驳回')
      approvalDialogVisible.value = false
      loadData()
    }
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批操作失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.change-approval-container { padding: 20px; }
.search-card { margin-bottom: 20px; }
.search-form { margin-bottom: 0; }
.table-card { min-height: 600px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header .title { font-size: 16px; font-weight: 600; color: #303133; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
