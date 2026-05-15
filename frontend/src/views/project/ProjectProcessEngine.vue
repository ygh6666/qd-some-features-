<template>
  <div class="project-process-engine">
    <el-card class="summary-card" shadow="never">
      <div class="summary-header">
        <div>
          <h2 class="title">项目流程引擎</h2>
          <p class="desc">统一处理项目审核、进展报告审核、中期检查、变更审批、结题验收</p>
        </div>
        <el-tag type="danger" size="large">待处理 {{ totalPending }}</el-tag>
      </div>

      <el-row :gutter="12" class="node-row">
        <el-col v-for="node in nodes" :key="node.code" :span="4">
          <div
            class="node-card"
            :class="{ active: filters.nodeCode === node.code }"
            @click="handleNodeCardClick(node)"
          >
            <div class="node-name">{{ node.name }}</div>
            <div class="node-desc">{{ node.description }}</div>
            <div class="node-count">{{ node.pendingCount || 0 }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="filters" class="search-form">
        <el-form-item label="流程节点">
          <el-select v-model="filters.nodeCode" clearable placeholder="全部节点" style="width: 220px">
            <el-option v-for="node in nodes" :key="node.code" :label="node.name" :value="node.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" clearable placeholder="全部状态" style="width: 180px">
            <el-option label="待审核" value="applying" />
            <el-option label="待审核（兼容旧数据）" value="pending" />
            <el-option label="审核中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="已驳回" value="rejected" />
            <el-option label="需修改" value="revise" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="filters.projectName" clearable placeholder="请输入项目名称" style="width: 220px" />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" clearable placeholder="项目编号/标题" style="width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="taskList" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="nodeName" label="节点" width="150" />
        <el-table-column prop="title" label="任务标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="projectCode" label="项目编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="220" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="110" />
        <el-table-column prop="department" label="所属科室" width="140" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row)">{{ getStatusText(row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submittedAt" label="提交时间" width="140" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleOpenTask(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadTaskList"
          @current-change="loadTaskList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getProjectProcessEngineNodes, getProjectProcessEngineTasks } from '@/api/project'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const nodes = ref([])
const taskList = ref([])
const totalPending = ref(0)

const filters = reactive({
  nodeCode: '',
  status: '',
  projectName: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const getStatusType = (rowOrStatus) => {
  const status = typeof rowOrStatus === 'object' ? rowOrStatus?.status : rowOrStatus
  const typeMap = {
    applying: 'warning',
    pending: 'warning',
    reviewing: 'primary',
    approved: 'success',
    rejected: 'danger',
    revise: 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (rowOrStatus) => {
  const status = typeof rowOrStatus === 'object' ? rowOrStatus?.status : rowOrStatus
  if (status === 'applying' || status === 'pending') {
    return '待审核'
  }
  const textMap = {
    pending: '待审核',
    reviewing: '审核中',
    approved: '已通过',
    rejected: '已驳回',
    revise: '需修改'
  }
  return textMap[status] || (status || '-')
}

const loadNodeList = async () => {
  try {
    const res = await getProjectProcessEngineNodes()
    if (res.code === 200) {
      nodes.value = res.data?.nodes || []
      totalPending.value = Number(res.data?.totalPending || 0)
    }
  } catch (error) {
    console.error('加载流程节点失败:', error)
    ElMessage.error('加载流程节点失败')
  }
}

const loadTaskList = async () => {
  loading.value = true
  try {
    const res = await getProjectProcessEngineTasks({
      page: pagination.page,
      pageSize: pagination.pageSize,
      nodeCode: filters.nodeCode || undefined,
      status: filters.status || undefined,
      projectName: filters.projectName || undefined,
      keyword: filters.keyword || undefined
    })
    if (res.code === 200) {
      taskList.value = res.data?.list || []
      pagination.total = Number(res.data?.total || 0)
    }
  } catch (error) {
    console.error('加载流程任务失败:', error)
    ElMessage.error('加载流程任务失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadTaskList()
}

const handleReset = () => {
  filters.nodeCode = ''
  filters.status = ''
  filters.projectName = ''
  filters.keyword = ''
  pagination.page = 1
  loadTaskList()
}

const handleNodeCardClick = (node) => {
  filters.nodeCode = filters.nodeCode === node.code ? '' : node.code
  pagination.page = 1
  loadTaskList()
}

const handleOpenTask = (row) => {
  const actionPath = row.actionPath || row.nodePath
  if (!actionPath) {
    ElMessage.warning('该任务未配置处理路径')
    return
  }
  const normalized = actionPath.startsWith('/') ? actionPath : `/${actionPath}`
  router.push(`${userStore.homeRoute}${normalized}`)
}

onMounted(async () => {
  await loadNodeList()
  await loadTaskList()
})
</script>

<style scoped>
.project-process-engine {
  padding: 20px;
}

.summary-card {
  margin-bottom: 16px;
}

.summary-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.title {
  margin: 0;
  font-size: 20px;
  color: #1f2d3d;
}

.desc {
  margin: 6px 0 0;
  color: #909399;
  font-size: 13px;
}

.node-row {
  margin-top: 8px;
}

.node-card {
  border: 1px solid #e8edf5;
  border-radius: 10px;
  padding: 12px;
  cursor: pointer;
  min-height: 100px;
  transition: all 0.2s ease;
}

.node-card:hover {
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.node-card.active {
  border-color: #409eff;
  background: #f0f7ff;
}

.node-name {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.node-desc {
  font-size: 12px;
  color: #909399;
  min-height: 32px;
}

.node-count {
  margin-top: 8px;
  color: #f56c6c;
  font-size: 22px;
  font-weight: 700;
}

.search-card {
  margin-bottom: 16px;
}

.search-form {
  margin-bottom: -18px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
