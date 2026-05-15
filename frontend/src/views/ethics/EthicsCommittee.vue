<template>
  <div class="ethics-committee-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">伦理委员会管理</h2>
      <p class="page-desc">管理伦理委员会成员的职务信息。委员来源于系统用户管理中分配了"伦理委员会"角色的用户（当前登录角色：{{ currentRoleText }}）</p>
    </div>

    <!-- 委员会概况 - 可点击筛选 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4">
        <div class="stat-item total" :class="{ active: activeStatFilter === 'total' }" @click="handleStatClick('total')">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">委员总数</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item online" :class="{ active: activeStatFilter === 'active' }" @click="handleStatClick('active')">
          <div class="stat-value">{{ stats.active }}</div>
          <div class="stat-label">在任委员</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item chairman" :class="{ active: activeStatFilter === 'chairman' }" @click="handleStatClick('chairman')">
          <div class="stat-value">{{ stats.chairman }}</div>
          <div class="stat-label">主任委员</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item vice" :class="{ active: activeStatFilter === 'vice_chairman' }" @click="handleStatClick('vice_chairman')">
          <div class="stat-value">{{ stats.viceChairman }}</div>
          <div class="stat-label">副主任委员</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item member-stat" :class="{ active: activeStatFilter === 'member' }" @click="handleStatClick('member')">
          <div class="stat-value">{{ stats.member }}</div>
          <div class="stat-label">委员</div>
        </div>
      </el-col>
      <el-col :span="4">
        <div class="stat-item secretary" :class="{ active: activeStatFilter === 'secretary' }" @click="handleStatClick('secretary')">
          <div class="stat-value">{{ stats.secretary }}</div>
          <div class="stat-label">秘书</div>
        </div>
      </el-col>
    </el-row>

    <!-- 委员列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-input v-model="searchKeyword" placeholder="搜索委员姓名" clearable style="width: 200px" :prefix-icon="Search" @clear="loadMemberList" @keyup.enter="loadMemberList" />
            <el-select v-model="filterRole" placeholder="全部职务" clearable style="width: 120px; margin-left: 12px" @change="loadMemberList">
              <el-option label="主任委员" value="chairman" />
              <el-option label="副主任委员" value="vice_chairman" />
              <el-option label="委员" value="member" />
              <el-option label="秘书" value="secretary" />
            </el-select>
            <el-tag v-if="activeStatFilter" closable @close="clearStatFilter" type="primary" style="margin-left: 12px">
              筛选：{{ getStatFilterText(activeStatFilter) }}
            </el-tag>
          </div>
          <div class="header-right">
            <el-button type="success" :icon="Download" @click="handleExport">导出名单</el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredMemberList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="姓名" width="120">
          <template #default="{ row }">
            <div class="member-name">
              <el-avatar :size="32">{{ row.name ? row.name.charAt(0) : '' }}</el-avatar>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" width="110" />
        <el-table-column prop="role" label="职务" width="110">
          <template #default="{ row }">
            <el-tag :type="getRoleTag(row.role)" size="small">{{ getRoleText(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="所属科室" width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="email" label="电子邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small" effect="dark">
              {{ row.status === 'active' ? '在任' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="warning" link size="small" @click="handleEdit(row)" v-if="canManage(row)">编辑</el-button>
            <el-button type="success" link size="small" @click="handleChangeRole(row)" v-if="canManageRole(row)">职务管理</el-button>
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
          @current-change="loadMemberList"
          @size-change="loadMemberList"
        />
      </div>
    </el-card>

    <!-- 查看/编辑委员对话框 -->
    <el-dialog v-model="memberDialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="memberForm" ref="memberFormRef" label-width="100px" :disabled="dialogMode === 'view'">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名"><el-input :value="memberForm.name" disabled /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户名"><el-input :value="memberForm.username" disabled /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职务">
              <el-tag :type="getRoleTag(memberForm.role)" size="small">{{ getRoleText(memberForm.role) }}</el-tag>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属科室"><el-input :value="memberForm.department" disabled /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话"><el-input v-model="memberForm.phone" placeholder="请输入联系电话" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="电子邮箱"><el-input v-model="memberForm.email" placeholder="请输入电子邮箱" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-tag :type="memberForm.status === 'active' ? 'success' : 'info'" size="small">
            {{ memberForm.status === 'active' ? '在任' : '停用' }}
          </el-tag>
          <span style="margin-left: 8px; font-size: 12px; color: #909399;">（用户状态请在系统管理-用户管理中修改）</span>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="memberForm.remark" type="textarea" :rows="2" placeholder="请输入备注信息" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memberDialogVisible = false">{{ dialogMode === 'view' ? '关闭' : '取消' }}</el-button>
        <el-button type="primary" @click="handleSaveMember" v-if="dialogMode === 'edit'">保存</el-button>
      </template>
    </el-dialog>

    <!-- 职务管理对话框 -->
    <el-dialog v-model="roleDialogVisible" title="职务管理" width="500px">
      <div v-if="currentMember">
        <el-descriptions :column="1" border size="small" style="margin-bottom: 20px">
          <el-descriptions-item label="委员姓名">{{ currentMember.name }}</el-descriptions-item>
          <el-descriptions-item label="当前职务">
            <el-tag :type="getRoleTag(currentMember.role)" size="small">{{ getRoleText(currentMember.role) }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-alert
          :title="roleChangeHint"
          type="info" :closable="false" show-icon style="margin-bottom: 20px"
        />
        <el-form label-width="100px">
          <el-form-item label="变更为">
            <el-select v-model="newRole" placeholder="请选择新职务" style="width: 100%">
              <el-option v-for="r in allowedRoles" :key="r.value" :label="r.label" :value="r.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="变更原因">
            <el-input v-model="roleChangeReason" type="textarea" :rows="2" placeholder="请输入变更原因" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmRoleChange">确认变更</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Download } from '@element-plus/icons-vue'
import { useUserStore, ROLES } from '@/store/user'
import { getCommitteeMembers, changeMemberRole, updateMember, exportMemberList } from '@/api/ethics'

// 职务层级：admin(5) > 主任委员(4) > 副主任委员(3) > 委员(2) > 秘书(1)
const ROLE_LEVEL = { admin: 5, chairman: 4, vice_chairman: 3, member: 2, secretary: 1 }

// 从用户store获取当前登录用户角色
const userStore = useUserStore()
const currentUserRole = computed(() => {
  if (userStore.userRole === ROLES.ADMIN) return 'admin'
  if (userStore.userRole === ROLES.ETHICS_COMMITTEE) {
    const subRole = userStore.userInfo?.ethicsSubRole
    if (subRole === 'ethics_chairman') return 'chairman'
    if (subRole === 'ethics_vice_chairman') return 'vice_chairman'
    if (subRole === 'ethics_secretary') return 'secretary'
    return 'member'
  }
  return 'member'
})
const currentRoleText = computed(() => {
  if (currentUserRole.value === 'admin') return '系统管理员'
  return getRoleText(currentUserRole.value)
})

const memberDialogVisible = ref(false)
const roleDialogVisible = ref(false)
const dialogMode = ref('view')
const dialogTitle = computed(() => ({ edit: '编辑委员信息', view: '查看委员信息' })[dialogMode.value])
const memberFormRef = ref(null)
const searchKeyword = ref('')
const filterRole = ref('')
const activeStatFilter = ref('')
const currentMember = ref(null)
const newRole = ref('')
const roleChangeReason = ref('')
const loading = ref(false)

const pagination = reactive({ page: 1, pageSize: 10, total: 0 })
const stats = reactive({ total: 0, active: 0, chairman: 0, viceChairman: 0, member: 0, secretary: 0 })

const memberForm = reactive({
  id: null, name: '', username: '', role: '', department: '',
  phone: '', email: '', status: '', remark: ''
})

// 委员列表 - 从后端API获取（sys_user中role=ethics_committee的用户）
const memberList = ref([])

// 从后端加载委员列表
const loadMemberList = async () => {
  loading.value = true
  try {
    const params = {
      keyword: searchKeyword.value,
      ethicsSubRole: filterRole.value ? `ethics_${filterRole.value}` : undefined,
      status: activeStatFilter.value === 'active' ? 'active' : undefined,
      page: pagination.page,
      pageSize: pagination.pageSize
    }
    const res = await getCommitteeMembers(params)
    const data = res.data || res
    memberList.value = data.list || []
    pagination.total = data.total || 0
    updateStats()
  } catch (error) {
    console.error('加载委员列表失败:', error)
    memberList.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 权限判断：管理员可管理所有人，高职务可管理低职务
const canManage = (row) => {
  if (currentUserRole.value === 'admin') return true
  return ROLE_LEVEL[currentUserRole.value] > ROLE_LEVEL[row.role]
}
const canManageRole = (row) => {
  if (currentUserRole.value === 'admin') return true
  return ROLE_LEVEL[currentUserRole.value] > ROLE_LEVEL[row.role]
}

// 职务变更时可选的职务列表
const allowedRoles = computed(() => {
  const allRoles = [
    { label: '主任委员', value: 'ethics_chairman', displayRole: 'chairman', level: 4 },
    { label: '副主任委员', value: 'ethics_vice_chairman', displayRole: 'vice_chairman', level: 3 },
    { label: '委员', value: 'ethics_member', displayRole: 'member', level: 2 },
    { label: '秘书', value: 'ethics_secretary', displayRole: 'secretary', level: 1 }
  ]
  if (currentUserRole.value === 'admin') {
    return allRoles.filter(r => r.displayRole !== currentMember.value?.role)
  }
  const myLevel = ROLE_LEVEL[currentUserRole.value]
  return allRoles.filter(r => r.level < myLevel && r.displayRole !== currentMember.value?.role)
})

const roleChangeHint = computed(() => {
  if (currentUserRole.value === 'admin') {
    return '您当前为系统管理员，可以将该委员变更为任意职务'
  }
  const myRoleText = getRoleText(currentUserRole.value)
  return `您当前职务为"${myRoleText}"，只能将该委员变更为比您级别低的职务`
})

// 统计卡片点击筛选
const handleStatClick = (type) => {
  if (activeStatFilter.value === type) {
    activeStatFilter.value = ''
    filterRole.value = ''
  } else {
    activeStatFilter.value = type
    // 按职务筛选
    if (['chairman', 'vice_chairman', 'member', 'secretary'].includes(type)) {
      filterRole.value = type
    } else {
      filterRole.value = ''
    }
  }
  loadMemberList()
}
const clearStatFilter = () => {
  activeStatFilter.value = ''
  filterRole.value = ''
  loadMemberList()
}
const getStatFilterText = (type) => ({
  total: '全部委员', active: '在任委员',
  chairman: '主任委员', vice_chairman: '副主任委员',
  member: '委员', secretary: '秘书'
})[type] || type

const filteredMemberList = computed(() => {
  return memberList.value
})

const updateStats = () => {
  const list = memberList.value
  stats.total = list.length
  stats.active = list.filter(m => m.status === 'active').length
  stats.chairman = list.filter(m => m.role === 'chairman').length
  stats.viceChairman = list.filter(m => m.role === 'vice_chairman').length
  stats.member = list.filter(m => m.role === 'member').length
  stats.secretary = list.filter(m => m.role === 'secretary').length
}

const getRoleTag = (role) => ({ chairman: 'danger', vice_chairman: 'warning', member: '', secretary: 'success' })[role] || 'info'
const getRoleText = (role) => ({ chairman: '主任委员', vice_chairman: '副主任委员', member: '委员', secretary: '秘书' })[role] || '未分配职务'

const handleView = (row) => {
  dialogMode.value = 'view'
  Object.assign(memberForm, row)
  memberDialogVisible.value = true
}

const handleEdit = (row) => {
  if (!canManage(row)) { ElMessage.warning('您无权编辑该委员，只能管理比您职务级别低的委员'); return }
  dialogMode.value = 'edit'
  Object.assign(memberForm, row)
  memberDialogVisible.value = true
}

const handleSaveMember = async () => {
  try {
    await updateMember(memberForm.id, {
      phone: memberForm.phone,
      email: memberForm.email,
      remark: memberForm.remark
    })
    ElMessage.success('保存成功')
    memberDialogVisible.value = false
    loadMemberList()
  } catch (error) {
    ElMessage.error('保存失败：' + (error.message || '未知错误'))
  }
}

const handleChangeRole = (row) => {
  if (!canManageRole(row)) { ElMessage.warning('您无权管理该委员的职务级别'); return }
  currentMember.value = row
  newRole.value = ''
  roleChangeReason.value = ''
  roleDialogVisible.value = true
}

const handleConfirmRoleChange = async () => {
  if (!newRole.value) { ElMessage.warning('请选择新职务'); return }
  if (!roleChangeReason.value) { ElMessage.warning('请输入变更原因'); return }

  const newRoleLabel = allowedRoles.value.find(r => r.value === newRole.value)?.label || newRole.value
  ElMessageBox.confirm(
    `确认将"${currentMember.value.name}"的职务从"${getRoleText(currentMember.value.role)}"变更为"${newRoleLabel}"？`,
    '职务变更确认', { confirmButtonText: '确认', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      await changeMemberRole(currentMember.value.id, {
        ethicsSubRole: newRole.value,
        reason: roleChangeReason.value
      })
      ElMessage.success('职务变更成功')
      roleDialogVisible.value = false
      loadMemberList()
    } catch (error) {
      ElMessage.error('职务变更失败：' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const handleExport = async () => {
  try {
    const res = await exportMemberList()
    const blob = new Blob([res], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '伦理委员会名单.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('正在导出委员名单')
  } catch (error) {
    ElMessage.error('导出失败：' + (error.message || '未知错误'))
  }
}

onMounted(() => { loadMemberList() })
</script>

<style scoped>
.ethics-committee-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }
.stat-row { margin-bottom: 16px; }
.stat-item {
  text-align: center; padding: 20px; border-radius: 12px; background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); cursor: pointer; transition: all 0.3s;
  border: 2px solid transparent;
}
.stat-item:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12); }
.stat-item.active { border-color: #409eff; background: #ecf5ff; }
.stat-value { font-size: 28px; font-weight: 600; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
.stat-item.total .stat-value { color: #1a3a5f; }
.stat-item.online .stat-value { color: #67c23a; }
.stat-item.chairman .stat-value { color: #f56c6c; }
.stat-item.vice .stat-value { color: #e6a23c; }
.stat-item.member-stat .stat-value { color: #409eff; }
.stat-item.secretary .stat-value { color: #67c23a; }
.table-card { border-radius: 12px; border: none; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left { display: flex; align-items: center; }
.header-right { display: flex; gap: 12px; }
.pagination-container { display: flex; justify-content: flex-end; padding: 16px 0 0 0; }
.member-name { display: flex; align-items: center; gap: 8px; }
</style>
