<template>
  <div class="ethics-assign-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">任务分配</h2>
      <p class="page-desc">对预审通过的伦理审查申请进行审查任务分配，分配后将出现在对应委员的伦理评审列表中</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-item pending">
          <div class="stat-icon"><el-icon><Clock /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingAssign }}</div>
            <div class="stat-label">待分配</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item assigned">
          <div class="stat-icon"><el-icon><Check /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.assigned }}</div>
            <div class="stat-label">已分配</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item decision">
          <div class="stat-icon"><el-icon><Stamp /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.needDecision }}</div>
            <div class="stat-label">需审查决议</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-item nodecision">
          <div class="stat-icon"><el-icon><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.noDecision }}</div>
            <div class="stat-label">仅需评审</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="申请编号">
          <el-input v-model="filterForm.applicationNo" placeholder="请输入申请编号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="项目名称">
          <el-input v-model="filterForm.projectName" placeholder="请输入项目名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="分配状态">
          <el-select v-model="filterForm.assignStatus" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待分配" value="pending" />
            <el-option label="已分配" value="assigned" />
          </el-select>
        </el-form-item>
        <el-form-item label="审查方式">
          <el-select v-model="filterForm.reviewMethod" placeholder="全部方式" clearable style="width: 140px">
            <el-option label="会议审查" value="meeting" />
            <el-option label="简易审查" value="expedited" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否需要决议">
          <el-select v-model="filterForm.needDecision" placeholder="全部" clearable style="width: 140px">
            <el-option label="需要决议" :value="true" />
            <el-option label="仅需评审" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 待分配列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>任务分配列表（仅显示预审通过的申请）</span>
<el-button v-if="canOperateAssign" type="primary" size="small" @click="handleBatchAssign" :disabled="!selectedRows.length">
            批量分配
          </el-button>
        </div>
      </template>

      <el-table :data="filteredAssignList" stripe style="width: 100%" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="applicationNo" label="申请编号" width="140" />
        <el-table-column prop="projectName" label="项目名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="reviewType" label="审查类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getReviewTypeText(row.reviewType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewMethod" label="审查方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getReviewMethodTag(row.reviewMethod)" size="small">
              {{ getReviewMethodText(row.reviewMethod) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="needDecision" label="需审查决议" width="110">
          <template #default="{ row }">
            <el-tag :type="row.needDecision ? 'danger' : 'info'" size="small">
              {{ row.needDecision ? '需要决议' : '仅需评审' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskTag(row.riskLevel)" size="small" effect="dark">
              {{ getRiskText(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assignStatus" label="分配状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.assignStatus === 'assigned' ? 'success' : 'info'" size="small">
              {{ row.assignStatus === 'assigned' ? '已分配' : '待分配' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assignedReviewers" label="已分配审查员" min-width="150">
          <template #default="{ row }">
            <template v-if="row.assignedReviewers && row.assignedReviewers.length">
              <el-tag v-for="reviewer in row.assignedReviewers" :key="reviewer" size="small" class="reviewer-tag">
                {{ reviewer }}
              </el-tag>
            </template>
            <span v-else class="no-assign">未分配</span>
          </template>
        </el-table-column>
<el-table-column v-if="canOperateAssign" label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleAssign(row)">
              {{ row.assignStatus === 'assigned' ? '重新分配' : '分配' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 委员工作量统计 -->
    <el-card class="workload-card">
      <template #header>
        <span>委员工作量统计</span>
      </template>
      <el-table :data="reviewerWorkload" stripe size="small">
        <el-table-column prop="name" label="委员姓名" width="120" />
        <el-table-column prop="role" label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="getMemberRoleTag(row.role)" size="small">{{ getMemberRoleText(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="职称" width="120" />
        <el-table-column prop="specialty" label="专业领域" width="150" />
        <el-table-column prop="pendingCount" label="待审数量" width="100">
          <template #default="{ row }">
            <el-tag :type="row.pendingCount > 3 ? 'danger' : 'success'" size="small">{{ row.pendingCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="completedCount" label="本月已审" width="100" />
        <el-table-column prop="totalCount" label="累计审查" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'available' ? 'success' : 'info'" size="small">
              {{ row.status === 'available' ? '可分配' : '暂停' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分配对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配审查任务" width="750px" destroy-on-close>
      <div class="assign-info" v-if="currentApplication">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="申请编号">{{ currentApplication.applicationNo }}</el-descriptions-item>
          <el-descriptions-item label="项目名称" :span="2">{{ currentApplication.projectName }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getRiskTag(currentApplication.riskLevel)" size="small">{{ getRiskText(currentApplication.riskLevel) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审查方式">
            <el-tag :type="getReviewMethodTag(assignForm.reviewMethod)" size="small">
              {{ getReviewMethodText(assignForm.reviewMethod) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="需审查决议">
            <el-tag :type="assignForm.needDecision ? 'danger' : 'info'" size="small">
              {{ assignForm.needDecision ? '需要决议' : '仅需评审' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <el-alert
          v-if="assignForm.needDecision === true"
          title="该项目需要审查决议，分配完成后将同时出现在伦理评审和审查决议列表中"
          type="warning"
          :closable="false"
          show-icon
          style="margin-top: 16px"
        />
        <el-alert
          v-else-if="assignForm.needDecision === false"
          title="该项目仅需伦理评审，分配完成后将出现在对应委员的伦理评审列表中"
          type="info"
          :closable="false"
          show-icon
          style="margin-top: 16px"
        />
        <el-alert
          v-else
          title="请先在下方确认是否需要决议"
          type="info"
          :closable="false"
          show-icon
          style="margin-top: 16px"
        />
      </div>

      <div class="assign-form">
        <el-form :model="assignForm" label-width="120px">
          <el-form-item label="是否需要决议">
            <el-radio-group v-model="assignForm.needDecision">
              <el-radio :value="true">需要决议</el-radio>
              <el-radio :value="false">仅需评审</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="审查方式">
            <el-radio-group v-model="assignForm.reviewMethod">
              <el-radio value="meeting">会议审查</el-radio>
              <el-radio value="expedited">简易审查</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="主审委员" v-if="assignForm.reviewMethod === 'meeting'">
            <el-select v-model="assignForm.primaryReviewer" placeholder="请选择主审委员" style="width: 100%">
              <el-option
                v-for="reviewer in availableReviewers"
                :key="reviewer.id"
                :label="`${reviewer.name} (${reviewer.title}) - 待审${reviewer.pendingCount}件`"
                :value="reviewer.name"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="参审委员" v-if="assignForm.reviewMethod === 'meeting'">
            <el-select v-model="assignForm.secondaryReviewers" multiple placeholder="请选择参审委员" style="width: 100%">
              <el-option
                v-for="reviewer in availableReviewers"
                :key="reviewer.id"
                :label="`${reviewer.name} (${reviewer.title})`"
                :value="reviewer.name"
                :disabled="reviewer.name === assignForm.primaryReviewer"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="审查委员" v-if="assignForm.reviewMethod === 'expedited'">
            <el-select v-model="assignForm.expeditedReviewer" placeholder="请选择审查委员" style="width: 100%">
              <el-option
                v-for="reviewer in availableReviewers"
                :key="reviewer.id"
                :label="`${reviewer.name} (${reviewer.title}) - 待审${reviewer.pendingCount}件`"
                :value="reviewer.name"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="审查会议" v-if="assignForm.reviewMethod === 'meeting'">
            <el-select v-model="assignForm.meetingId" placeholder="请选择审查会议" style="width: 100%">
              <el-option label="2024年1月第2次伦理审查会议 (2024-01-20)" :value="1" />
              <el-option label="2024年2月第1次伦理审查会议 (2024-02-03)" :value="2" />
              <el-option label="2024年2月第2次伦理审查会议 (2024-02-17)" :value="3" />
            </el-select>
          </el-form-item>

          <el-form-item label="审查截止日期" v-if="assignForm.reviewMethod === 'expedited'">
            <el-date-picker v-model="assignForm.deadline" type="date" placeholder="选择截止日期" style="width: 100%" />
          </el-form-item>

          <el-form-item label="审查说明">
            <el-input
              v-model="assignForm.remark"
              type="textarea"
              :rows="2"
              placeholder="请输入备注，或说明该审查方式的安排依据"
            />
          </el-form-item>

        </el-form>
      </div>

      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAssign">确认分配</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Clock, Check, Stamp, Document } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { useEthicsStore } from '@/store/ethics'
import { useUserStore, ETHICS_SUB_ROLES } from '@/store/user'
import { getApplicationDetail, getAssignList, assignReviewTask, batchAssignTasks, getReviewerWorkload } from '@/api/ethics'

const ethicsStore = useEthicsStore()
const userStore = useUserStore()
const route = useRoute()
const assignDialogVisible = ref(false)
const currentApplication = ref(null)
const selectedRows = ref([])
const loading = ref(false)

const filterForm = reactive({
  applicationNo: '',
  projectName: '',
  assignStatus: '',
  reviewMethod: '',
  needDecision: null
})

const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

const stats = reactive({ pendingAssign: 0, assigned: 0, needDecision: 0, noDecision: 0 })

const assignForm = reactive({
  needDecision: true,
  reviewMethod: 'meeting',
  primaryReviewer: '',
  primaryReviewerId: null,
  secondaryReviewers: [],
  secondaryReviewerIds: [],
  expeditedReviewer: '',
  expeditedReviewerId: null,
  meetingId: null,
  deadline: null,
  remark: ''
})

// 任务分配列表 - 从后端API获取
const assignList = ref([])

// 委员工作量 - 从后端API获取
const reviewerWorkload = ref([])

const availableReviewers = computed(() => reviewerWorkload.value.filter(r => r.status === 'available'))
const canDispatch = computed(() => userStore.hasRole('ethics_committee'))
const canOperateAssign = computed(() => {
  if (userStore.hasRole('admin') || userStore.hasRole('research_manager')) {
    return true
  }
  if (!canDispatch.value) {
    return false
  }
  const subRole = String(userStore.ethicsSubRole || '').toLowerCase()
  return subRole === ETHICS_SUB_ROLES.SECRETARY
    || subRole === ETHICS_SUB_ROLES.CHAIRMAN
    || subRole === 'secretary'
    || subRole === 'chairman'
})

const filteredAssignList = computed(() => {
  return assignList.value.filter(item => {
    const matchNo = !filterForm.applicationNo || item.applicationNo.includes(filterForm.applicationNo)
    const matchName = !filterForm.projectName || item.projectName.includes(filterForm.projectName)
    const matchStatus = !filterForm.assignStatus || item.assignStatus === filterForm.assignStatus
    const matchMethod = !filterForm.reviewMethod || item.reviewMethod === filterForm.reviewMethod
    const matchDecision = filterForm.needDecision === null || filterForm.needDecision === '' || item.needDecision === filterForm.needDecision
    return matchNo && matchName && matchStatus && matchMethod && matchDecision
  })
})

// 从后端加载分配列表
const loadAssignList = async () => {
  loading.value = true
  try {
    const params = {
      keyword: filterForm.projectName || filterForm.applicationNo,
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    const res = await getAssignList(params)
    const data = res.data || res
    assignList.value = data.list || []
    pagination.total = data.total || 0
    updateStats()
  } catch (error) {
    console.error('加载分配列表失败:', error)
    assignList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 从后端加载委员工作量
const loadWorkload = async () => {
  try {
    const res = await getReviewerWorkload()
    reviewerWorkload.value = res.data || []
  } catch (error) {
    console.error('加载委员工作量失败:', error)
    reviewerWorkload.value = []
  }
}

const updateStats = () => {
  stats.pendingAssign = assignList.value.filter(a => a.assignStatus === 'pending').length
  stats.assigned = assignList.value.filter(a => a.assignStatus === 'assigned').length
  stats.needDecision = assignList.value.filter(a => a.needDecision).length
  stats.noDecision = assignList.value.filter(a => !a.needDecision).length
}

const getReviewTypeText = (type) => {
  const map = { initial: '初审', review: '复审', annual: '年度审查', amendment: '修正案审查' }
  return map[type] || type
}

const getReviewMethodTag = (method) => {
  if (method === 'meeting') return 'warning'
  if (method === 'expedited') return 'success'
  return 'info'
}

const getReviewMethodText = (method) => {
  if (method === 'meeting') return '会议审查'
  if (method === 'expedited') return '简易审查'
  return '待选择'
}

const getRiskTag = (level) => {
  const map = { high: 'danger', medium: 'warning', low: 'success' }
  return map[level] || 'info'
}

const getRiskText = (level) => {
  const map = { high: '高风险', medium: '中等风险', low: '低风险' }
  return map[level] || level || '未评估'
}

const getMemberRoleTag = (role) => {
  const map = { chairman: 'danger', vice_chairman: 'warning', member: '', secretary: 'success' }
  return map[role] || 'info'
}

const getMemberRoleText = (role) => {
  const map = { chairman: '主任委员', vice_chairman: '副主任委员', member: '委员', secretary: '秘书' }
  return map[role] || role
}

const handleSearch = () => {
  pagination.page = 1
  loadAssignList()
}
const handleReset = () => {
  Object.assign(filterForm, { applicationNo: '', projectName: '', assignStatus: '', reviewMethod: '', needDecision: null })
  pagination.page = 1
  loadAssignList()
}

const handleSelectionChange = (rows) => { selectedRows.value = rows }

const handleAssign = (row) => {
  if (!canOperateAssign.value) {
    ElMessage.warning('当前角色仅可查看，无法执行任务分配')
    return
  }
  currentApplication.value = row
  Object.assign(assignForm, {
    needDecision: row.needDecision ?? true,
    reviewMethod: row.reviewMethod || (row.riskLevel === 'low' ? 'expedited' : 'meeting'),
    primaryReviewer: '',
    primaryReviewerId: null,
    secondaryReviewers: [],
    secondaryReviewerIds: [],
    expeditedReviewer: '',
    expeditedReviewerId: null,
    meetingId: null,
    deadline: null,
    remark: ''
  })
  assignDialogVisible.value = true
}

const openByRouteQuery = async () => {
  const rawId = route.query?.applicationId
  if (!rawId) {
    return
  }
  const targetId = Number(rawId)
  if (!Number.isFinite(targetId)) {
    return
  }

  let target = assignList.value.find(item => Number(item.id) === targetId)
  if (!target) {
    try {
      const res = await getApplicationDetail(targetId)
      target = res.data || res
    } catch (error) {
      console.error('加载申请详情失败:', error)
      return
    }
  }

  if (target) {
    handleAssign(target)
  }
}

const handleBatchAssign = async () => {
  if (!canOperateAssign.value) {
    ElMessage.warning('当前角色仅可查看，无法执行批量分配')
    return
  }
  if (!selectedRows.value.length) return
  try {
    const applicationIds = selectedRows.value.map(r => r.id)
    await batchAssignTasks({ applicationIds })
    ElMessage.success(`批量分配 ${selectedRows.value.length} 个任务成功`)
    loadAssignList()
    loadWorkload()
  } catch (error) {
    ElMessage.error('批量分配失败：' + (error.message || '未知错误'))
  }
}

const handleSubmitAssign = async () => {
  if (!canOperateAssign.value) {
    ElMessage.warning('当前角色仅可查看，无法执行任务分配')
    return
  }
  if (typeof assignForm.needDecision !== 'boolean') {
    ElMessage.warning('请选择是否需要决议')
    return
  }
  if (assignForm.reviewMethod === 'meeting') {
    if (!assignForm.primaryReviewer) {
      ElMessage.warning('请选择主审委员')
      return
    }
  } else {
    if (!assignForm.expeditedReviewer) {
      ElMessage.warning('请选择审查委员')
      return
    }
  }

  try {
    // 构建分配请求数据
    const reviewerIds = []
    const reviewerNames = []
    const roleTypes = []

    if (assignForm.reviewMethod === 'meeting') {
      // 主审委员
      const primary = availableReviewers.value.find(r => r.name === assignForm.primaryReviewer)
      if (primary) {
        reviewerIds.push(primary.id)
        reviewerNames.push(primary.name)
        roleTypes.push('primary')
      }
      // 参审委员
      assignForm.secondaryReviewers.forEach(name => {
        const reviewer = availableReviewers.value.find(r => r.name === name)
        if (reviewer) {
          reviewerIds.push(reviewer.id)
          reviewerNames.push(reviewer.name)
          roleTypes.push('secondary')
        }
      })
    } else {
      // 简易审查委员
      const expedited = availableReviewers.value.find(r => r.name === assignForm.expeditedReviewer)
      if (expedited) {
        reviewerIds.push(expedited.id)
        reviewerNames.push(expedited.name)
        roleTypes.push('expedited')
      }
    }

    await assignReviewTask(currentApplication.value.id, {
      reviewerIds,
      reviewerNames,
      roleTypes,
      needDecision: assignForm.needDecision,
      reviewMethod: assignForm.reviewMethod,
      meetingId: assignForm.meetingId,
      deadline: assignForm.deadline,
      remark: assignForm.remark
    })

    ElMessage.success('任务分配成功，已同步到对应委员的伦理评审列表' + (assignForm.needDecision ? '和审查决议列表' : ''))
    assignDialogVisible.value = false
    loadAssignList()
    loadWorkload()
  } catch (error) {
    ElMessage.error('分配失败：' + (error.message || '未知错误'))
  }
}

onMounted(async () => {
  await Promise.all([loadAssignList(), loadWorkload()])
  await openByRouteQuery()
})

watch(() => route.query?.applicationId, () => {
  openByRouteQuery()
})
</script>

<style scoped>
.ethics-assign-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.stat-row { margin-bottom: 16px; }
.stat-item {
  display: flex; align-items: center; gap: 16px; padding: 20px;
  border-radius: 12px; background: #fff; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.stat-icon {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; font-size: 24px; color: #fff;
}
.stat-item.pending .stat-icon { background: linear-gradient(135deg, #909399 0%, #606266 100%); }
.stat-item.assigned .stat-icon { background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%); }
.stat-item.decision .stat-icon { background: linear-gradient(135deg, #e6a23c 0%, #cf9236 100%); }
.stat-item.nodecision .stat-icon { background: linear-gradient(135deg, #409eff 0%, #2c80ff 100%); }
.stat-value { font-size: 28px; font-weight: 600; color: #1a3a5f; }
.stat-label { font-size: 14px; color: #909399; }

.filter-card, .table-card, .workload-card {
  margin-bottom: 16px; border-radius: 12px; border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
.filter-form .el-form-item { margin-bottom: 0; margin-right: 16px; }
.pagination-container { display: flex; justify-content: flex-end; padding: 16px 0 0 0; }
.reviewer-tag { margin-right: 4px; margin-bottom: 4px; }
.no-assign { color: #909399; font-size: 13px; }
.assign-info { margin-bottom: 20px; }
.assign-form { margin-top: 20px; }
</style>

