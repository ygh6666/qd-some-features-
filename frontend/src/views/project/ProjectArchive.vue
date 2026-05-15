<template>
  <div class="project-archive-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input v-model="searchForm.projectName" placeholder="请输入项目名称" clearable />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="searchForm.leader" placeholder="请输入负责人" clearable />
        </el-form-item>
        <el-form-item label="项目状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="已结题" value="finished" />
            <el-option label="已归档" value="archived" />
            <el-option label="已终止" value="terminated" />
          </el-select>
        </el-form-item>
        <el-form-item label="归档年份">
          <el-date-picker
            v-model="searchForm.archiveYear"
            type="year"
            placeholder="选择年份"
            clearable
          />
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
          <span class="title">项目归档列表</span>
          <div class="header-actions">
            <el-button v-if="canArchiveOperation" type="primary" :icon="Upload" @click="handleBatchArchive">批量归档</el-button>
            <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column v-if="canArchiveOperation" type="selection" width="55" />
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
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="archiveDate" label="归档日期" width="120" />
        <el-table-column prop="status" label="项目状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'finished'" type="success">已结题</el-tag>
            <el-tag v-else-if="row.status === 'archived'" type="info">已归档</el-tag>
            <el-tag v-else-if="row.status === 'terminated'" type="danger">已终止</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click="handleView(row)">查看</el-button>
            <el-button link type="success" :icon="Download" @click="handleDownload(row)">下载</el-button>
            <el-button
              link
              type="warning"
              :icon="Upload"
              @click="handleArchive(row)"
              v-if="canArchiveOperation && row.status === 'finished'"
            >
              归档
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Upload, Download, View } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { usePermissionStore } from '@/store/permission'
import { getProjectArchiveList, archiveProject, batchArchiveProjects, downloadProjectArchive, exportProjectList, exportProjectArchiveList } from '@/api/project'

const router = useRouter()
const userStore = useUserStore()
const permStore = usePermissionStore()
const loading = ref(false)
const selectedRows = ref([])

const searchForm = reactive({
  projectName: '',
  leader: '',
  status: '',
  archiveYear: null
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const tableData = ref([])
const canArchiveOperation = computed(() => permStore.canArchiveProject)

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      projectName: searchForm.projectName,
      leader: searchForm.leader,
      status: searchForm.status
    }
    if (searchForm.archiveYear) {
      params.archiveYear = new Date(searchForm.archiveYear).getFullYear()
    }
    const res = await getProjectArchiveList(params)
    if (res.code === 200) {
      tableData.value = res.data.list || res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e) {
    console.error('获取归档列表失败:', e)
    ElMessage.error('获取归档列表失败')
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
  searchForm.archiveYear = null
  handleSearch()
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const handleView = (row) => {
  const basePath = userStore.homeRoute
  router.push(`${basePath}/project/detail/${row.id}`)
}

const handleDownload = async (row) => {
  try {
    const res = await downloadProjectArchive(row.id)
    const blob = new Blob([res], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${row.projectCode}_${row.projectName}_归档报告.pdf`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (e) {
    console.error('下载失败:', e)
    ElMessage.error('下载归档文件失败')
  }
}

const handleArchive = (row) => {
  if (!canArchiveOperation.value) {
    ElMessage.warning('当前角色无权执行归档操作')
    return
  }

  ElMessageBox.confirm(`确定要归档项目"${row.projectName}"吗？归档后项目将标记为已归档状态。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await archiveProject(row.id)
      if (res.code === 200) {
        ElMessage.success('归档成功')
        loadData()
      }
    } catch (e) {
      ElMessage.error('归档失败')
    }
  }).catch(() => {})
}

const handleBatchArchive = () => {
  if (!canArchiveOperation.value) {
    ElMessage.warning('当前角色无权执行归档操作')
    return
  }

  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要归档的项目')
    return
  }

  const finishedProjects = selectedRows.value.filter(row => row.status === 'finished')
  if (finishedProjects.length === 0) {
    ElMessage.warning('所选项目中没有可归档的项目（状态为已结题）')
    return
  }

  ElMessageBox.confirm(`确定要批量归档 ${finishedProjects.length} 个项目吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = finishedProjects.map(p => p.id)
      const res = await batchArchiveProjects(ids)
      if (res.code === 200) {
        ElMessage.success(`成功归档 ${finishedProjects.length} 个项目`)
        loadData()
      }
    } catch (e) {
      ElMessage.error('批量归档失败')
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    const params = {
      projectName: searchForm.projectName,
      leader: searchForm.leader,
      status: searchForm.status
    }
    if (searchForm.archiveYear) {
      params.archiveYear = new Date(searchForm.archiveYear).getFullYear()
    }
    const res = await exportProjectArchiveList(params)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `项目归档列表_${new Date().toISOString().split('T')[0]}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error('导出失败:', e)
    ElMessage.error('导出Excel失败')
  }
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
.project-archive-container {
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
</style>
