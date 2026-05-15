<template>
  <div class="midterm-list-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="searchForm.leader" placeholder="请输入负责人" clearable />
        </el-form-item>
        <el-form-item label="检查状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待检查" value="pending" />
            <el-option label="检查中" value="reviewing" />
            <el-option label="已通过" value="approved" />
            <el-option label="需整改" value="revise" />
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
          <span class="title">中期检查列表</span>
          <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectCode" label="项目编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" width="100" />
        <el-table-column prop="department" label="所属科室" width="130" />
        <el-table-column prop="progress" label="项目进度" width="140">
          <template #default="{ row }">
            <el-progress :percentage="row.progress" :stroke-width="8" :color="getProgressColor(row.progress)" />
          </template>
        </el-table-column>
        <el-table-column prop="checkDate" label="检查日期" width="120" />
        <el-table-column prop="status" label="检查状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'pending'" type="warning">待检查</el-tag>
            <el-tag v-else-if="row.status === 'reviewing'" type="primary">检查中</el-tag>
            <el-tag v-else-if="row.status === 'approved'" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 'revise'" type="danger">需整改</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看详情</el-button>
            <el-button link type="success" @click="handleCheck(row)" v-if="canReviewRow(row)">审核</el-button>
            <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, row)" style="margin-left: 12px">
              <el-button link type="primary">
                更多<el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="canSubmitRow()" command="submit">提交中期检查</el-dropdown-item>
                  <el-dropdown-item command="history">查看历史</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <!-- 审核弹窗 -->
    <el-dialog v-model="checkDialogVisible" title="中期检查审核" width="600px" destroy-on-close>
      <el-form :model="checkForm" label-width="100px" ref="checkFormRef" :rules="checkRules">
        <el-form-item label="审核结果" prop="result">
          <el-radio-group v-model="checkForm.result">
            <el-radio value="approved">通过</el-radio>
            <el-radio value="revise">需整改</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="进度评估" prop="progressEval">
          <el-radio-group v-model="checkForm.progressEval">
            <el-radio value="ahead">超前</el-radio>
            <el-radio value="ontrack">正常</el-radio>
            <el-radio value="delayed">滞后</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="comment">
          <el-input v-model="checkForm.comment" type="textarea" :rows="4" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCheck">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { getMidtermCheckListAll, reviewMidtermCheck } from '@/api/project'
import { usePermissionStore } from '@/store/permission'

const router = useRouter()
const userStore = useUserStore()
const permStore = usePermissionStore()
const loading = ref(false)
const checkDialogVisible = ref(false)
const checkFormRef = ref(null)
const currentRow = ref(null)

const checkForm = reactive({ result: '', progressEval: '', comment: '' })
const checkRules = {
  result: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  progressEval: [{ required: true, message: '请选择进度评估', trigger: 'change' }],
  comment: [{ required: true, message: '请输入审核意见', trigger: 'blur' }]
}

const searchForm = reactive({ projectName: '', leader: '', status: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const tableData = ref([])
const canReviewRow = (row) => permStore.canReviewProjectLifecycle && ['pending', 'reviewing'].includes(row?.status)
const canSubmitRow = () => permStore.canSubmitProjectLifecycle

const getProgressColor = (progress) => {
  if (progress >= 80) return '#67c23a'
  if (progress >= 50) return '#409eff'
  if (progress >= 30) return '#e6a23c'
  return '#f56c6c'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMidtermCheckListAll({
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
    console.error('获取中期检查列表失败:', e)
    ElMessage.error('获取中期检查列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => { Object.assign(searchForm, { projectName: '', leader: '', status: '' }); handleSearch() }

const resolveProjectId = (row) => Number(row?.projectId || row?.id || 0)

const handleView = (row) => {
  const projectId = resolveProjectId(row)
  if (!projectId) {
    ElMessage.warning('未找到项目ID，无法查看项目详情')
    return
  }
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/detail/${projectId}`)
}

const handleCheck = (row) => {
  if (!canReviewRow(row)) {
    ElMessage.warning('当前角色无权审核中期检查')
    return
  }
  currentRow.value = row
  Object.assign(checkForm, { result: '', progressEval: '', comment: '' })
  checkDialogVisible.value = true
}

const handleCommand = (cmd, row) => {
  const basePath = userStore.homeRoute
  if (cmd === 'submit') {
    const projectId = resolveProjectId(row)
    if (!projectId) {
      ElMessage.warning('未找到项目ID，无法进入中期检查')
      return
    }
    router.push(`${basePath}/project/midterm/${projectId}`)
  } else if (cmd === 'history') {
    handleView(row)
  }
}

const submitCheck = async () => {
  try {
    await checkFormRef.value.validate()
    const res = await reviewMidtermCheck(currentRow.value.id, {
      result: checkForm.result,
      progressEval: checkForm.progressEval,
      comment: checkForm.comment
    })
    if (res.code === 200) {
      ElMessage.success('审核提交成功')
      checkDialogVisible.value = false
      loadData()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('提交审核失败')
    }
  }
}

const handleExport = () => {
  const headers = ['项目编号', '项目名称', '负责人', '所属科室', '项目进度', '检查日期', '检查状态']
  const statusMap = { pending: '待检查', reviewing: '检查中', approved: '已通过', revise: '需整改' }
  const rows = tableData.value.map(r => [r.projectCode, r.projectName, r.leader, r.department, r.progress + '%', r.checkDate, statusMap[r.status]])
  const csvContent = '\uFEFF' + [headers.join(','), ...rows.map(r => r.join(','))].join('\n')
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8' })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `中期检查列表_${new Date().toISOString().split('T')[0]}.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
  ElMessage.success('导出成功')
}

onMounted(() => { loadData() })
</script>

<style scoped>
.midterm-list-container { padding: 20px; }
.search-card { margin-bottom: 20px; }
.search-form { margin-bottom: 0; }
.table-card { min-height: 600px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-header .title { font-size: 16px; font-weight: 600; color: #303133; }
.pagination { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>
