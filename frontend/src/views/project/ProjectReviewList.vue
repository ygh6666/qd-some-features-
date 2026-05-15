<template>
  <div class="project-review-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="searchForm.leader" placeholder="请输入负责人" clearable />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待科室主任初审" value="applying" />

            <el-option label="待科研管理人员审核" value="pending" />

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
          <span class="title">项目审核列表</span>
          <div class="header-actions">
            <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectCode" label="项目编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="100" />
        <el-table-column prop="department" label="所属科室" width="150" show-overflow-tooltip />
        <el-table-column prop="projectType" label="项目类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.projectType === 'national'" type="danger">国家级</el-tag>
            <el-tag v-else-if="row.projectType === 'provincial'" type="warning">省级</el-tag>
            <el-tag v-else-if="row.projectType === 'municipal'" type="success">市级</el-tag>
            <el-tag v-else type="info">院级</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="status" label="审核状态" width="140">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'applying'" type="warning">{{ getStatusText(row.status, row.statusLabel) }}</el-tag>

            <el-tag v-else-if="row.status === 'pending'" type="primary">{{ getStatusText(row.status, row.statusLabel) }}</el-tag>


          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">查看</el-button>
            <el-button
              link
              type="success"
              :icon="Checked"
              @click="handleReview(row)"
              v-if="row.status === 'applying' || row.status === 'pending'"
            >
              审核
            </el-button>
            <el-button
              link
              type="info"
              :icon="Document"
              @click="handleHistory(row)"
            >
              历史
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        class="pagination"
      />
    </el-card>

    <!-- 审核历史弹窗 -->
    <el-dialog
      v-model="historyDialogVisible"
      :title="'审核历史 - ' + currentProject.projectName"
      width="700px"
      destroy-on-close
    >
      <div class="history-dialog-content">
        <!-- 项目基本信息 -->
        <div class="project-info">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="项目编号">{{ currentProject.projectCode }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ currentProject.leader }}</el-descriptions-item>
            <el-descriptions-item label="所属科室">{{ currentProject.department }}</el-descriptions-item>
            <el-descriptions-item label="申请日期">{{ currentProject.applyDate }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 审核历史时间线 -->
        <div class="history-timeline" v-if="currentProject.reviewHistory && currentProject.reviewHistory.length > 0">
          <el-timeline>
            <el-timeline-item
              v-for="item in currentProject.reviewHistory"
              :key="item.id"
              :timestamp="item.date"
              :type="item.type"
              placement="top"
            >
              <el-card class="history-card">
                <div class="history-item">
                  <div class="history-header">
                    <span class="reviewer">{{ item.reviewer }}</span>
                    <el-tag v-if="item.reviewStage" size="small" type="info">{{ getReviewStageText(item.reviewStage) }}</el-tag>
                    <el-tag size="small" type="info">{{ item.role }}</el-tag>
                    <el-tag
                      size="small"
                      :type="getResultTagType(item.result)"
                      class="result-tag"
                    >
                      {{ item.result }}
                    </el-tag>
                  </div>
                  <div class="history-comment">
                    <span class="label">审核意见：</span>
                    <span class="content">{{ item.comment }}</span>
                  </div>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 无审核记录提示 -->
        <el-empty
          v-else
          description="暂无审核记录"
          :image-size="100"
        />
      </div>

      <template #footer>
        <el-button @click="historyDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, View, Checked, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getProjectReviewList, getProjectReviewHistory } from '@/api/project'
import { getProjectStatusDisplayText } from '@/utils/ethicsGate'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

// 审核历史弹窗相关
const historyDialogVisible = ref(false)
const currentProject = ref({
  projectCode: '',
  projectName: '',
  leader: '',
  department: '',
  applyDate: '',
  reviewHistory: []
})

const searchForm = reactive({
  projectName: '',
  leader: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const tableData = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getProjectReviewList({
      page: pagination.page,
      size: pagination.size,
      projectName: searchForm.projectName,
      leader: searchForm.leader,
      status: searchForm.status
    })
    if (res.code === 200) {
      tableData.value = res.data.list || res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e) {
    console.error('获取审核列表失败:', e)
    ElMessage.error('获取审核列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.projectName = ''
  searchForm.leader = ''
  searchForm.status = ''
  handleSearch()
}

const handleView = (row) => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/detail/${row.id}`)
}

const handleReview = (row) => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/review/${row.id}`)
}

const handleHistory = async (row) => {
  try {
    const res = await getProjectReviewHistory(row.id)
    currentProject.value = {
      projectCode: row.projectCode,
      projectName: row.projectName,
      leader: row.leader,
      department: row.department,
      applyDate: row.applyDate,
      reviewHistory: (res.code === 200 && res.data) ? res.data : []
    }
  } catch (e) {
    currentProject.value = {
      projectCode: row.projectCode,
      projectName: row.projectName,
      leader: row.leader,
      department: row.department,
      applyDate: row.applyDate,
      reviewHistory: row.reviewHistory || []
    }
  }
  historyDialogVisible.value = true
}

const getStatusText = (status, statusLabel) => getProjectStatusDisplayText(status, statusLabel)

const getReviewStageText = (stage) => {
  const map = {
    applying: '科室主任初审',
    pending: '科研管理人员审核'
  }
  return map[stage] || stage || '-'
}

const getResultTagType = (result) => {
  const typeMap = {
    '通过': 'success',
    '退回': 'danger',
    '驳回': 'danger',
    '审核中': 'primary',
    '需修改': 'warning'
  }
  return typeMap[result] || 'info'
}

const handleExport = () => {
  ElMessage.success('导出功能开发中')
}

const handleSizeChange = () => {
  loadData()
}

const handlePageChange = () => {
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.project-review-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  margin-bottom: 0;
}

.table-card {
  min-height: 600px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header .title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 审核历史弹窗样式 */
.history-dialog-content {
  max-height: 500px;
  overflow-y: auto;
}

.project-info {
  margin-bottom: 20px;
}

.history-timeline {
  padding: 10px 0;
}

.history-card {
  margin-bottom: 0;
}

.history-card :deep(.el-card__body) {
  padding: 12px 15px;
}

.history-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-header {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.history-header .reviewer {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.history-header .result-tag {
  margin-left: auto;
}

.history-comment {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
  background-color: #f5f7fa;
  padding: 8px 12px;
  border-radius: 4px;
}

.history-comment .label {
  color: #909399;
}

.history-comment .content {
  color: #303133;
}
</style>
