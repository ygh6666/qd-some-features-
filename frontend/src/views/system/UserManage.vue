<template>
  <div class="user-container">
    <div class="page-header">
      <h2 class="page-title">用户管理</h2>
      <p class="page-desc">管理系统用户账号、角色与状态</p>
    </div>

    <el-card class="filter-card">
      <el-form :model="filterForm" inline class="filter-form">
        <el-form-item label="用户名">
          <el-input v-model="filterForm.username" placeholder="请输入用户名" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="filterForm.name" placeholder="请输入姓名" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="所属科室">
          <el-select v-model="filterForm.department" placeholder="全部科室" clearable style="width: 160px">
            <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="filterForm.role" placeholder="全部角色" clearable style="width: 160px">
            <el-option v-for="role in roleOptions" :key="role.code" :label="role.name" :value="role.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="全部状态" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="action-bar">
      <div class="action-left">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
        <el-button :icon="Download" @click="handleExport">导出</el-button>
        <el-button :icon="Upload" @click="handleImport">导入</el-button>
        <input ref="importFileInput" type="file" accept=".xlsx,.xls" style="display:none" @change="handleImportFileChange" />
      </div>
      <div class="action-right">
        <span class="total-text">共 {{ pagination.total }} 条记录</span>
      </div>
    </div>

    <el-card class="table-card">
      <el-table :data="userList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="department" label="所属科室" width="120" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)" size="small">{{ getRoleText(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="lastLogin" label="最后登录" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link size="small" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="userForm" :rules="userRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="userForm.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row v-if="!isEdit" :gutter="20">
          <el-col :span="12">
            <el-form-item label="密码" prop="password">
              <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="userForm.confirmPassword" type="password" placeholder="请确认密码" show-password />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属科室" prop="department">
              <el-select
                v-model="userForm.department"
                placeholder="请选择科室"
                style="width: 100%"
                :disabled="!userForm.role"
                @change="handleDepartmentChange"
              >
                <el-option v-for="dept in availableDeptOptions" :key="dept.id" :label="dept.name" :value="dept.name" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色" prop="role">
              <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
                <el-option
                  v-for="role in formRoleOptions"
                  :key="role.code"
                  :label="role.status === 1 ? role.name : `${role.name}（已停用）`"
                  :value="role.code"
                  :disabled="role.status !== 1"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="userForm.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="userForm.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注" prop="remark">
          <el-input v-model="userForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, Upload } from '@element-plus/icons-vue'
import { listUsers, createUser, updateUser, deleteUser, resetUserPwd, updateUserStatus, exportUsers, importUsers } from '@/api/system'
import * as XLSX from 'xlsx'
import { useDictStore } from '@/store/dict'

const loading = ref(false)
const formRef = ref(null)
const dialogVisible = ref(false)
const isEdit = ref(false)
const originalRole = ref('')
const dictStore = useDictStore()

const deptOptions = computed(() => dictStore.deptList)
const roleOptions = computed(() => dictStore.roleList)
const formRoleOptions = computed(() => (
  roleOptions.value.filter(role => role.status === 1 || role.code === userForm.role)
))

const ADMIN_DEPARTMENT_NAME = '系统管理员'
const ETHICS_DEPARTMENT_NAME = '伦理委员会'
const ETHICS_DEPARTMENT_CODE = 'ETHICS_COMMITTEE'
const FINANCE_DEPARTMENT_NAME = '财务部'
const FINANCE_DEPARTMENT_CODE = 'FINANCE_OFFICE'
const adminDeptOption = Object.freeze({
  id: 0,
  name: ADMIN_DEPARTMENT_NAME,
  code: 'SYSTEM_ADMIN',
  type: 'system'
})

const dialogTitle = computed(() => (isEdit.value ? '编辑用户' : '新增用户'))

const filterForm = reactive({
  username: '',
  name: '',
  department: '',
  role: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const userForm = reactive({
  id: null,
  username: '',
  name: '',
  password: '',
  confirmPassword: '',
  department: '',
  deptId: null,
  role: '',
  phone: '',
  email: '',
  status: 1,
  remark: ''
})

const isEthicsDepartment = (dept) => dept?.code === ETHICS_DEPARTMENT_CODE || dept?.name === ETHICS_DEPARTMENT_NAME
const isFinanceDepartment = (dept) => dept?.code === FINANCE_DEPARTMENT_CODE || dept?.name === FINANCE_DEPARTMENT_NAME

const resolveDeptByName = (deptName) => {
  if (!deptName) {
    return null
  }
  if (deptName === ADMIN_DEPARTMENT_NAME) {
    return adminDeptOption
  }
  return deptOptions.value.find(item => item.name === deptName) || null
}

const availableDeptOptions = computed(() => {
  const role = userForm.role
  if (role === 'admin') {
    return [adminDeptOption]
  }
  if (role === 'department_head' || role === 'researcher') {
    return deptOptions.value.filter(item => item.type === 'department')
  }
  if (role === 'ethics_committee') {
    return deptOptions.value.filter(item => isEthicsDepartment(item))
  }
  if (role === 'finance_staff') {
    return deptOptions.value.filter(item => isFinanceDepartment(item))
  }
  return deptOptions.value
})

const isDepartmentAllowedForRole = (role, dept) => {
  if (!dept) {
    return false
  }
  if (role === 'admin') {
    return dept.name === ADMIN_DEPARTMENT_NAME
  }
  if (role === 'department_head' || role === 'researcher') {
    return dept.type === 'department'
  }
  if (role === 'ethics_committee') {
    return isEthicsDepartment(dept)
  }
  if (role === 'finance_staff') {
    return isFinanceDepartment(dept)
  }
  return true
}

const syncDepartmentForRole = () => {
  if (!userForm.role) {
    userForm.department = ''
    userForm.deptId = null
    return
  }

  if (userForm.role === 'admin') {
    userForm.department = ADMIN_DEPARTMENT_NAME
    userForm.deptId = 0
    return
  }

  const currentDept = resolveDeptByName(userForm.department)
  if (isDepartmentAllowedForRole(userForm.role, currentDept)) {
    userForm.deptId = currentDept?.id ?? null
    return
  }

  if (availableDeptOptions.value.length === 1) {
    userForm.department = availableDeptOptions.value[0].name
    userForm.deptId = availableDeptOptions.value[0].id ?? null
    return
  }

  userForm.department = ''
  userForm.deptId = null
}

const handleDepartmentChange = (departmentName) => {
  const dept = resolveDeptByName(departmentName)
  if (!isDepartmentAllowedForRole(userForm.role, dept)) {
    userForm.department = ''
    userForm.deptId = null
    return
  }
  userForm.deptId = dept?.id ?? null
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== userForm.password) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  callback()
}

const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符', trigger: 'blur' }
  ],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  department: [{ required: true, message: '请选择所属科室', trigger: 'change' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const userList = ref([])

const getRoleTagType = (role) => ({
  admin: 'danger',
  research_manager: 'warning',
  finance_staff: 'warning',
  department_head: '',
  researcher: 'success',
  ethics_committee: 'info'
})[role] || 'info'

const getRoleText = (role) => ({
  admin: '系统管理员',
  research_manager: '科研管理人员',
  finance_staff: '财务人员',
  department_head: '科室主任',
  researcher: '科研人员',
  ethics_committee: '伦理委员会'
})[role] || role

const loadUserList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      username: filterForm.username || undefined,
      name: filterForm.name || undefined,
      department: filterForm.department || undefined,
      role: filterForm.role || undefined,
      status: filterForm.status !== '' ? filterForm.status : undefined
    }
    const res = await listUsers(params)
    userList.value = res.data?.list || []
    pagination.total = res.data?.total || 0
  } catch (e) {
    console.error('加载用户列表失败:', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadUserList()
}

const handleReset = () => {
  Object.assign(filterForm, { username: '', name: '', department: '', role: '', status: '' })
  pagination.page = 1
  loadUserList()
}

const handleAdd = () => {
  isEdit.value = false
  originalRole.value = ''
  Object.assign(userForm, {
    id: null,
    username: '',
    name: '',
    password: '',
    confirmPassword: '',
    department: '',
    deptId: null,
    role: '',
    phone: '',
    email: '',
    status: 1,
    remark: ''
  })
  syncDepartmentForRole()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  originalRole.value = row.role || ''
  Object.assign(userForm, { ...row, password: '', confirmPassword: '' })
  syncDepartmentForRole()
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) {
    return
  }
  syncDepartmentForRole()
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      const roleChanged = userForm.role !== originalRole.value
      await updateUser({
        id: userForm.id,
        name: userForm.name,
        department: userForm.department,
        deptId: userForm.deptId,
        role: userForm.role,
        phone: userForm.phone,
        email: userForm.email,
        status: userForm.status,
        remark: userForm.remark
      })
      ElMessage.success(roleChanged ? '编辑成功，目标用户需重新登录后生效' : '编辑成功')
    } else {
      await createUser({
        username: userForm.username,
        name: userForm.name,
        password: userForm.password,
        department: userForm.department,
        deptId: userForm.deptId,
        role: userForm.role,
        phone: userForm.phone,
        email: userForm.email,
        status: userForm.status,
        remark: userForm.remark
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadUserList()
  } catch (e) {
    console.error('保存失败:', e)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除用户 "${row.name}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      loadUserList()
    })
    .catch(() => {})
}

const handleResetPwd = (row) => {
  ElMessageBox.confirm(`确定要重置用户 "${row.name}" 的密码吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      await resetUserPwd(row.id)
      ElMessage.success('密码已重置为：123456')
    })
    .catch(() => {})
}

const handleStatusChange = async (row) => {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success(`用户 "${row.name}" 已${row.status === 1 ? '启用' : '停用'}`)
  } catch (e) {
    row.status = row.status === 1 ? 0 : 1
    console.error(e)
  }
}

const handleExport = async () => {
  try {
    const params = {
      username: filterForm.username || undefined,
      name: filterForm.name || undefined,
      department: filterForm.department || undefined,
      role: filterForm.role || undefined,
      status: filterForm.status !== '' ? filterForm.status : undefined
    }
    const res = await exportUsers(params)
    const data = (res.data || []).map(row => ({
      '用户名': row.username,
      '姓名': row.name,
      '所属科室': row.department,
      '角色': getRoleText(row.role),
      '手机号': row.phone,
      '邮箱': row.email,
      '状态': row.status === 1 ? '启用' : '停用',
      '备注': row.remark || ''
    }))
    const ws = XLSX.utils.json_to_sheet(data)
    ws['!cols'] = [{ wch: 16 }, { wch: 10 }, { wch: 14 }, { wch: 14 }, { wch: 16 }, { wch: 24 }, { wch: 8 }, { wch: 20 }]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '用户列表')
    XLSX.writeFile(wb, `用户列表_${new Date().toISOString().slice(0, 10)}.xlsx`)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

const importFileInput = ref(null)
const handleImport = () => { importFileInput.value?.click() }
const handleImportFileChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  try {
    const data = await new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = (e) => {
        try {
          const wb = XLSX.read(e.target.result, { type: 'array' })
          const ws = wb.Sheets[wb.SheetNames[0]]
          resolve(XLSX.utils.sheet_to_json(ws))
        } catch (err) { reject(err) }
      }
      reader.onerror = reject
      reader.readAsArrayBuffer(file)
    })
    if (!data || data.length === 0) {
      ElMessage.warning('文件中无数据')
      return
    }
    // 角色中文名 -> role code 映射
    const roleReverseMap = {
      '系统管理员': 'admin',
      '科研管理人员': 'research_manager',
      '财务人员': 'finance_staff',
      '科室主任': 'department_head',
      '科研人员': 'researcher',
      '伦理委员会': 'ethics_committee'
    }
    const statusMap = { '启用': 1, '停用': 0, '是': 1, '否': 0, '1': 1, '0': 0 }
    const userList = data.map(row => ({
      username: String(row['用户名'] || '').trim(),
      name: String(row['姓名'] || '').trim(),
      password: String(row['密码'] || '123456').trim(),
      department: String(row['所属科室'] || '').trim(),
      role: roleReverseMap[String(row['角色'] || '').trim()] || 'researcher',
      phone: String(row['手机号'] || '').trim(),
      email: String(row['邮箱'] || '').trim(),
      status: statusMap[String(row['状态'] || '').trim()] ?? 1,
      remark: String(row['备注'] || '').trim()
    })).filter(row => row.username)

    if (userList.length === 0) {
      ElMessage.warning('未解析到有效用户数据')
      return
    }

    const res = await importUsers(userList)
    const result = res.data
    if (result.failure > 0) {
      const errorMsgs = (result.errors || []).map(e => `第${e.row}行(${e.username}): ${e.reason}`).join('\n')
      ElMessageBox.alert(`导入完成：成功 ${result.success} 条，失败 ${result.failure} 条\n\n${errorMsgs}`, '导入结果', { confirmButtonText: '确定', type: 'warning' })
    } else {
      ElMessage.success(`成功导入 ${result.success} 条用户`)
    }
    loadUserList()
  } catch (e) {
    console.error(e)
    ElMessage.error('导入失败：文件格式错误')
  } finally {
    event.target.value = ''
  }
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  loadUserList()
}

const handlePageChange = (page) => {
  pagination.page = page
  loadUserList()
}

watch(() => userForm.role, () => {
  if (dialogVisible.value) {
    syncDepartmentForRole()
  }
})

watch(deptOptions, () => {
  if (dialogVisible.value) {
    syncDepartmentForRole()
  }
}, { deep: true })

onMounted(() => {
  loadUserList()
  dictStore.loadDeptList()
  dictStore.loadRoleList()
})
</script>

<style scoped>
.user-container {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a3a5f;
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-form .el-form-item {
  margin-bottom: 0;
  margin-right: 16px;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.action-left {
  display: flex;
  gap: 12px;
}

.total-text {
  font-size: 14px;
  color: #909399;
}

.table-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 0 0;
}
</style>

