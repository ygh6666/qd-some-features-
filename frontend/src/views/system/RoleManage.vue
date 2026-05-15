<template>
  <div class="role-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">角色权限管理</h2>
      <p class="page-desc">配置系统角色及功能权限分配</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧角色列表 -->
      <el-col :span="8">
        <el-card class="role-card">
          <template #header>
            <div class="card-header">
              <span>角色列表</span>
              <el-button type="primary" size="small" :icon="Plus" @click="handleAddRole">
                新增角色
              </el-button>
            </div>
          </template>
          <div class="role-list">
            <div
              v-for="role in roleList"
              :key="role.id"
              class="role-item"
              :class="{ active: currentRole?.id === role.id }"
              @click="handleSelectRole(role)"
            >
              <div class="role-info">
                <el-icon class="role-icon" :style="{ color: role.color }">
                  <UserFilled />
                </el-icon>
                <div class="role-detail">
                  <span class="role-name">{{ role.name }}</span>
                  <span class="role-code">{{ role.code }}</span>
                </div>
              </div>
              <div class="role-meta">
                <el-tag :type="role.status === 1 ? 'success' : 'info'" size="small">
                  {{ role.status === 1 ? '启用' : '停用' }}
                </el-tag>
                <span class="user-count">{{ role.userCount }}人</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧权限配置 -->
      <el-col :span="16">
        <el-card class="perm-card" v-if="currentRole">
          <template #header>
            <div class="card-header">
              <span>
                <el-tag :color="currentRole.color" effect="dark" style="margin-right: 8px">
                  {{ currentRole.name }}
                </el-tag>
                权限配置
              </span>
              <div class="header-actions">
                <el-button type="primary" size="small" :icon="Edit" @click="handleEditRole">
                  编辑角色
                </el-button>
                <el-button type="danger" size="small" :icon="Delete" @click="handleDeleteRole" :disabled="currentRole.isSystem">
                  删除角色
                </el-button>
              </div>
            </div>
          </template>

          <el-tabs v-model="activeTab">
            <el-tab-pane label="功能权限" name="menu">
              <div class="perm-section">
                <div class="section-header">
                  <span>菜单权限</span>
                  <div class="section-actions">
                    <el-checkbox v-model="expandAll" @change="handleExpandAll">展开/折叠</el-checkbox>
                    <el-checkbox v-model="checkAll" @change="handleCheckAll">全选/全不选</el-checkbox>
                  </div>
                </div>
                <el-tree
                  ref="menuTreeRef"
                  :data="menuTree"
                  :props="{ label: 'name', children: 'children' }"
                  show-checkbox
                  node-key="id"
                  :default-expand-all="expandAll"
                >
                  <template #default="{ node, data }">
                    <div class="tree-node">
                      <el-icon class="node-icon">
                        <component :is="data.icon" />
                      </el-icon>
                      <span>{{ node.label }}</span>
                    </div>
                  </template>
                </el-tree>
              </div>
            </el-tab-pane>

            <el-tab-pane label="数据权限" name="data">
              <div class="perm-section">
                <el-form label-width="120px">
                  <el-form-item label="数据范围">
                    <el-radio-group v-model="currentRole.dataScope">
                      <el-radio :value="1">全部数据</el-radio>
                      <el-radio :value="2">本科室数据</el-radio>
                      <el-radio :value="3">本科室及下级</el-radio>
                      <el-radio :value="4">仅本人数据</el-radio>
                      <el-radio :value="5">自定义</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="自定义科室" v-if="currentRole.dataScope === 5">
                    <el-tree-select
                      v-model="currentRole.deptIds"
                      :data="deptTree"
                      multiple
                      :render-after-expand="false"
                      show-checkbox
                      check-strictly
                      style="width: 400px"
                    />
                  </el-form-item>
                </el-form>
              </div>
            </el-tab-pane>

            <el-tab-pane label="角色成员" name="user">
              <div class="perm-section">
                <div class="section-header">
                  <span>已分配用户 ({{ currentRole.userCount }}人)</span>
                  <el-button type="primary" size="small" :icon="Plus" @click="handleAddUser">
                    添加用户
                  </el-button>
                </div>
                <el-table :data="roleUsers" stripe style="width: 100%">
                  <el-table-column prop="name" label="姓名" width="100" />
                  <el-table-column prop="username" label="用户名" width="120" />
                  <el-table-column prop="department" label="所属科室" width="120" />
                  <el-table-column prop="phone" label="手机号" width="130" />
                  <el-table-column label="操作" width="100">
                    <template #default="{ row }">
                      <el-button type="warning" link size="small" @click="handleTransferUser(row)">
                        调整角色
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>
          </el-tabs>

          <div class="form-footer">
            <el-button type="primary" @click="handleSavePermission">保存权限</el-button>
            <el-button @click="handleResetPermission">重置</el-button>
          </div>
        </el-card>

        <el-card v-else class="perm-card">
          <el-empty description="请在左侧选择一个角色" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 新增/编辑角色对话框 -->
    <el-dialog v-model="roleDialogVisible" :title="roleDialogTitle" width="500px">
      <el-form :model="roleForm" :rules="roleRules" ref="roleFormRef" label-width="100px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="roleForm.code" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="角色颜色" prop="color">
          <el-color-picker v-model="roleForm.color" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="roleForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="roleForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRole">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="memberDialogVisible"
      :title="`添加角色成员 - ${currentRole?.name || ''}`"
      width="560px"
      destroy-on-close
    >
      <el-form ref="memberFormRef" :model="memberForm" label-width="100px">
        <el-form-item label="选择用户" required>
          <el-select
            v-model="memberForm.userId"
            placeholder="请输入姓名或用户名搜索"
            filterable
            remote
            reserve-keyword
            clearable
            :remote-method="searchAssignableUsers"
            :loading="memberUserLoading"
            style="width: 100%"
          >
            <el-option
              v-for="user in memberUserOptions"
              :key="user.id"
              :label="user.label"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <el-alert
        title="添加到当前角色后，将覆盖该用户当前角色。"
        type="warning"
        :closable="false"
        show-icon
      />
      <template #footer>
        <el-button @click="memberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAddUser">确认添加</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="transferDialogVisible"
      title="调整角色"
      width="520px"
      destroy-on-close
    >
      <el-form :model="transferForm" label-width="100px">
        <el-form-item label="当前用户">
          <div>{{ transferUserSummary }}</div>
        </el-form-item>
        <el-form-item label="目标角色" required>
          <el-select v-model="transferForm.roleId" placeholder="请选择目标角色" style="width: 100%">
            <el-option
              v-for="role in transferRoleOptions"
              :key="role.id"
              :label="role.name"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <el-alert
        title="当前系统采用单角色模型，调整后该用户将不再属于当前角色。"
        type="info"
        :closable="false"
        show-icon
      />
      <template #footer>
        <el-button @click="transferDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmTransferUser">确认调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, markRaw, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Edit, Delete, UserFilled,
  HomeFilled, Folder, Money, Trophy, Document, Setting,
  DataAnalysis, List, Checked, Search, Files, Stamp,
  User, Key, Monitor, OfficeBuilding, Bell
} from '@element-plus/icons-vue'
import {
  listRoles,
  createRole,
  updateRole,
  deleteRole,
  saveRolePermission,
  getMenuTree,
  listRoleUsers,
  addRoleUser,
  getDeptTree,
  listUsers
} from '@/api/system'

const menuTreeRef = ref(null)
const roleFormRef = ref(null)
const memberFormRef = ref(null)
const activeTab = ref('menu')
const expandAll = ref(true)
const checkAll = ref(false)
const currentRole = ref(null)
const currentRoleSnapshot = ref(null)
const roleDialogVisible = ref(false)
const memberDialogVisible = ref(false)
const transferDialogVisible = ref(false)
const isEditRole = ref(false)
const memberUserLoading = ref(false)
const transferTargetUser = ref(null)

const roleDialogTitle = computed(() => isEditRole.value ? '编辑角色' : '新增角色')
const transferRoleOptions = computed(() => (
  roleList.value.filter(role => role.id !== currentRole.value?.id && role.status === 1)
))
const transferUserSummary = computed(() => {
  if (!transferTargetUser.value) {
    return '-'
  }
  const { name, username, department } = transferTargetUser.value
  return `${name || '-'} / ${username || '-'} / ${department || '-'}`
})

const roleList = ref([])
const menuTree = ref([])
const rawMenuTree = ref([])
const deptTree = ref([])
const roleUsers = ref([])
const memberUserOptions = ref([])

const memberForm = reactive({
  userId: null
})

const transferForm = reactive({
  roleId: null
})

const iconMap = {
  HomeFilled: markRaw(HomeFilled), Folder: markRaw(Folder), Money: markRaw(Money),
  Document: markRaw(Document), Setting: markRaw(Setting), DataAnalysis: markRaw(DataAnalysis),
  List: markRaw(List), Checked: markRaw(Checked), Search: markRaw(Search),
  Files: markRaw(Files), Stamp: markRaw(Stamp), User: markRaw(User),
  Key: markRaw(Key), Monitor: markRaw(Monitor), OfficeBuilding: markRaw(OfficeBuilding),
  Bell: markRaw(Bell), Edit: markRaw(Edit)
}

const mapMenuIcon = (menus) => {
  return menus.map(m => ({
    ...m,
    icon: iconMap[m.icon] || markRaw(Folder),
    children: m.children ? mapMenuIcon(m.children) : []
  }))
}

const normalizePath = (path) => String(path || '').trim()
const dedupeById = (ids = []) => Array.from(new Set(ids.map(id => Number(id)).filter(id => Number.isFinite(id))))

const cloneMenus = (menus = []) => menus.map(item => ({
  ...item,
  children: cloneMenus(item.children || [])
}))

const findFirstByPaths = (nodes, paths) => {
  const pathSet = new Set(paths)
  return nodes.find(node => pathSet.has(normalizePath(node.path)))
}

const collectIdsByPaths = (nodes, paths) => {
  const pathSet = new Set(paths)
  return nodes
    .filter(node => pathSet.has(normalizePath(node.path)))
    .map(node => node.id)
}

const removeByPaths = (nodes, paths) => {
  const pathSet = new Set(paths)
  return nodes.filter(node => !pathSet.has(normalizePath(node.path)))
}

const sortProjectChildren = (children) => {
  const order = {
    '/list': 1,
    '/statistics': 2,
    '/apply': 3,
    '/process-engine': 4,
    '/progress-monitor': 5,
    '/archive': 6
  }
  return [...children].sort((a, b) => {
    const aOrder = order[normalizePath(a.path)] ?? 999
    const bOrder = order[normalizePath(b.path)] ?? 999
    return aOrder - bOrder
  })
}

const transformRoleMenuChildren = (modulePath, children) => {
  let next = [...children]

  if (modulePath === '/fund') {
    const reimbursementPaths = ['/reimbursement', '/reimbursement-apply', '/reimbursement-approval']
    const mergedEntry = findFirstByPaths(next, reimbursementPaths)
    const sourceIds = collectIdsByPaths(next, reimbursementPaths)
    next = removeByPaths(next, reimbursementPaths)
    if (mergedEntry) {
      next.push({
        ...mergedEntry,
        name: '报销管理（申请/审批/支付/冲销）',
        path: '/reimbursement',
        sourceIds: dedupeById(sourceIds)
      })
    }
  }

  if (modulePath === '/ethics') {
    const listEntry = findFirstByPaths(next, ['/list', '/pending'])
    const reviewEntry = findFirstByPaths(next, ['/review'])
    const listSourceIds = collectIdsByPaths(next, ['/list', '/pending'])
    next = removeByPaths(next, ['/list', '/pending', '/review'])
    if (listEntry) {
      next.push({
        ...listEntry,
        name: '审查申请',
        path: '/list',
        sourceIds: dedupeById(listSourceIds)
      })
    }
    if (reviewEntry) {
      next.push({
        ...reviewEntry,
        name: '伦理评审',
        path: '/review',
        sourceIds: dedupeById([reviewEntry.id])
      })
    }
  }

  if (modulePath === '/project') {
    const lifecyclePaths = [
      '/review',
      '/report-review',
      '/midterm-list',
      '/midterm',
      '/change-approval',
      '/change',
      '/finish-acceptance',
      '/finish'
    ]
    const processEngineEntry = findFirstByPaths(next, ['/process-engine'])
    const fallbackLifecycleEntry = findFirstByPaths(next, lifecyclePaths)
    const sourceIds = dedupeById([
      ...collectIdsByPaths(next, ['/process-engine']),
      ...collectIdsByPaths(next, lifecyclePaths)
    ])
    next = removeByPaths(next, ['/process-engine', ...lifecyclePaths])
    if (processEngineEntry || fallbackLifecycleEntry) {
      const baseEntry = processEngineEntry || fallbackLifecycleEntry
      next.push({
        ...baseEntry,
        name: '项目流程引擎',
        path: '/process-engine',
        sourceIds
      })
    }
    next = sortProjectChildren(next)
  }

  return next
}

const buildDisplayMenuTree = (menus = []) => {
  const cloned = cloneMenus(menus)
  return cloned.map(moduleNode => ({
    ...moduleNode,
    sourceIds: dedupeById([moduleNode.id]),
    children: transformRoleMenuChildren(normalizePath(moduleNode.path), moduleNode.children || [])
      .map(child => ({
        ...child,
        sourceIds: dedupeById(child.sourceIds && child.sourceIds.length ? child.sourceIds : [child.id])
      }))
  }))
}

const buildNodeMap = (nodes, map = new Map()) => {
  nodes.forEach(node => {
    map.set(node.id, node)
    if (Array.isArray(node.children) && node.children.length > 0) {
      buildNodeMap(node.children, map)
    }
  })
  return map
}

const nodeMatchedByMenuIds = (node, menuIdSet) => {
  const sourceIds = Array.isArray(node.sourceIds) && node.sourceIds.length > 0 ? node.sourceIds : [node.id]
  return sourceIds.some(id => menuIdSet.has(Number(id)))
}

const flattenDeptForSelect = (tree) => {
  return tree.map(node => ({
    value: node.id, label: node.name,
    children: node.children?.length ? flattenDeptForSelect(node.children) : undefined
  }))
}

const cloneRoleState = (role) => {
  if (!role) {
    return null
  }
  return {
    ...role,
    menuIds: Array.isArray(role.menuIds) ? [...role.menuIds] : [],
    deptIds: Array.isArray(role.deptIds) ? [...role.deptIds] : []
  }
}

const getRoleText = (roleCode) => ({
  admin: '系统管理员',
  research_manager: '科研管理人员',
  finance_staff: '财务人员',
  department_head: '科室主任',
  researcher: '科研人员',
  ethics_committee: '伦理委员会'
})[roleCode] || roleCode

const formatUserOptionLabel = (user) => {
  const name = user?.name || '-'
  const username = user?.username || '-'
  const department = user?.department || '-'
  return `${name} (${username}) / ${department} / ${getRoleText(user?.role)}`
}

const normalizeAssignableUsers = (users = []) => {
  const currentRoleUserIds = new Set((roleUsers.value || []).map(user => Number(user.id)))
  const deduped = new Map()
  users.forEach((user) => {
    const userId = Number(user?.id)
    if (!Number.isFinite(userId) || userId <= 0 || currentRoleUserIds.has(userId)) {
      return
    }
    if (deduped.has(userId)) {
      return
    }
    deduped.set(userId, {
      ...user,
      label: formatUserOptionLabel(user)
    })
  })
  return Array.from(deduped.values())
}

const syncTreeCheckedState = async (menuIds = []) => {
  await nextTick()
  if (!menuTreeRef.value) {
    return
  }
  const leafIds = getLeafMenuIds(menuIds, menuTree.value)
  menuTreeRef.value.setCheckedKeys(leafIds)
}

const refreshCurrentRole = async () => {
  if (!currentRole.value?.id) {
    return
  }
  await loadRoleList()
  const updated = roleList.value.find(role => role.id === currentRole.value.id)
  if (!updated) {
    currentRole.value = null
    currentRoleSnapshot.value = null
    roleUsers.value = []
    return
  }
  currentRole.value = cloneRoleState(updated)
  currentRoleSnapshot.value = cloneRoleState(updated)
}

const loadRoleList = async () => {
  try { const res = await listRoles(); roleList.value = res.data || [] } catch (e) { console.error(e) }
}

const loadMenuTree = async () => {
  try {
    const res = await getMenuTree()
    rawMenuTree.value = mapMenuIcon(res.data || [])
    menuTree.value = buildDisplayMenuTree(rawMenuTree.value)
  } catch (e) { console.error(e) }
}

const loadDeptTree = async () => {
  try { const res = await getDeptTree(); deptTree.value = flattenDeptForSelect(res.data || []) } catch (e) { console.error(e) }
}

const loadRoleUsers = async (roleId) => {
  try { const res = await listRoleUsers(roleId); roleUsers.value = res.data || [] } catch (e) { console.error(e) }
}

/** 从menuIds中筛选出叶子节点ID（el-tree只需设置叶子节点，父节点会自动半选/全选） */
const getLeafMenuIds = (menuIds, treeData) => {
  const menuIdSet = new Set((menuIds || []).map(id => Number(id)))
  const leafIds = []
  const walk = (nodes) => {
    for (const node of nodes) {
      if (!node.children || node.children.length === 0) {
        if (nodeMatchedByMenuIds(node, menuIdSet)) leafIds.push(node.id)
      } else {
        walk(node.children)
      }
    }
  }
  walk(treeData)
  return leafIds
}

const roleForm = reactive({ id: null, name: '', code: '', color: '#409eff', sort: 0, status: 1, remark: '' })
const roleRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const handleSelectRole = async (role) => {
  currentRole.value = cloneRoleState(role)
  currentRoleSnapshot.value = cloneRoleState(role)
  activeTab.value = 'menu'
  await loadRoleUsers(role.id)
  await syncTreeCheckedState(role.menuIds || [])
}

const handleAddRole = () => {
  isEditRole.value = false
  Object.assign(roleForm, { id: null, name: '', code: '', color: '#409eff', sort: 0, status: 1, remark: '' })
  roleDialogVisible.value = true
}

const handleEditRole = () => {
  isEditRole.value = true
  Object.assign(roleForm, currentRole.value)
  roleDialogVisible.value = true
}

const handleSaveRole = async () => {
  if (!roleFormRef.value) return
  await roleFormRef.value.validate()
  try {
    if (isEditRole.value) {
      await updateRole({ ...roleForm })
      ElMessage.success('编辑成功')
    } else {
      await createRole({ ...roleForm })
      ElMessage.success('新增成功')
    }
    roleDialogVisible.value = false
    loadRoleList()
  } catch (e) { console.error(e) }
}

const handleDeleteRole = () => {
  ElMessageBox.confirm('确定要删除该角色吗？', '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await deleteRole(currentRole.value.id); ElMessage.success('删除成功'); currentRole.value = null; loadRoleList() } catch (e) { console.error(e) }
    }).catch(() => {})
}

const handleExpandAll = (val) => {
  const nodes = menuTreeRef.value?.store?.nodesMap
  if (nodes) { Object.values(nodes).forEach(node => { node.expanded = val }) }
}

const handleCheckAll = (val) => {
  if (val) { menuTreeRef.value?.setCheckedNodes(menuTree.value) } else { menuTreeRef.value?.setCheckedKeys([]) }
}

const searchAssignableUsers = async (keyword = '') => {
  memberUserLoading.value = true
  try {
    const searchText = typeof keyword === 'string' ? keyword.trim() : ''
    const baseParams = { page: 1, pageSize: 100, status: 1 }
    let users = []

    if (!searchText) {
      const res = await listUsers(baseParams)
      users = res.data?.list || []
    } else {
      const [nameRes, usernameRes] = await Promise.all([
        listUsers({ ...baseParams, name: searchText }),
        listUsers({ ...baseParams, username: searchText })
      ])
      users = [
        ...(nameRes.data?.list || []),
        ...(usernameRes.data?.list || [])
      ]
    }

    memberUserOptions.value = normalizeAssignableUsers(users)
  } catch (e) {
    console.error('加载可分配用户失败:', e)
    ElMessage.error('加载可分配用户失败')
  } finally {
    memberUserLoading.value = false
  }
}

const handleAddUser = async () => {
  if (!currentRole.value) {
    return
  }
  memberForm.userId = null
  memberUserOptions.value = []
  memberDialogVisible.value = true
  await searchAssignableUsers('')
}

const handleConfirmAddUser = async () => {
  if (!currentRole.value) {
    return
  }
  if (!memberForm.userId) {
    ElMessage.warning('请选择要添加的用户')
    return
  }
  try {
    await addRoleUser(currentRole.value.id, { userId: memberForm.userId })
    ElMessage.success('成员添加成功，目标用户需重新登录后生效')
    memberDialogVisible.value = false
    await loadRoleUsers(currentRole.value.id)
    await refreshCurrentRole()
  } catch (e) {
    console.error('添加角色成员失败:', e)
  }
}

const handleTransferUser = (row) => {
  transferTargetUser.value = row
  transferForm.roleId = null
  transferDialogVisible.value = true
}

const handleConfirmTransferUser = async () => {
  if (!transferTargetUser.value) {
    return
  }
  if (!transferForm.roleId) {
    ElMessage.warning('请选择目标角色')
    return
  }
  try {
    await addRoleUser(transferForm.roleId, { userId: transferTargetUser.value.id })
    ElMessage.success('角色调整成功，目标用户需重新登录后生效')
    transferDialogVisible.value = false
    await loadRoleUsers(currentRole.value.id)
    await refreshCurrentRole()
  } catch (e) {
    console.error('调整角色失败:', e)
  }
}

const handleSavePermission = async () => {
  if (!currentRole.value) return
  try {
    const deptIds = currentRole.value.dataScope === 5 ? (currentRole.value.deptIds || []) : []
    if (currentRole.value.dataScope === 5 && deptIds.length === 0) {
      ElMessage.warning('自定义数据权限必须至少选择一个科室')
      return
    }
    // getCheckedKeys只返回全选节点，getHalfCheckedKeys返回半选的父节点，两者合并才是完整权限
    const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
    const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys() || []
    const selectedKeys = [...checkedKeys, ...halfCheckedKeys]
    const nodeMap = buildNodeMap(menuTree.value)
    const menuIdSet = new Set()
    selectedKeys.forEach(key => {
      const node = nodeMap.get(key)
      const sourceIds = Array.isArray(node?.sourceIds) && node.sourceIds.length > 0
        ? node.sourceIds
        : [key]
      sourceIds.forEach(id => {
        const numId = Number(id)
        if (Number.isFinite(numId)) {
          menuIdSet.add(numId)
        }
      })
    })
    const menuIds = Array.from(menuIdSet)
    await saveRolePermission({ id: currentRole.value.id, menuIds, dataScope: currentRole.value.dataScope, deptIds })
    await refreshCurrentRole()
    await syncTreeCheckedState(currentRole.value?.menuIds || [])
    ElMessage.success('权限保存成功，相关用户需重新登录后生效')
  } catch (e) { console.error(e) }
}

const handleResetPermission = async () => {
  if (!currentRoleSnapshot.value) {
    return
  }
  currentRole.value = cloneRoleState(currentRoleSnapshot.value)
  await syncTreeCheckedState(currentRole.value?.menuIds || [])
  ElMessage.info('已重置')
}

onMounted(() => { loadRoleList(); loadMenuTree(); loadDeptTree() })
</script>

<style scoped>
.role-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.role-card, .perm-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  height: calc(100vh - 220px);
  display: flex;
  flex-direction: column;
}

.role-card :deep(.el-card__body),
.perm-card :deep(.el-card__body) {
  flex: 1;
  overflow: auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1a3a5f;
}

.header-actions { display: flex; gap: 8px; }

.role-list { display: flex; flex-direction: column; gap: 8px; }

.role-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background: #f8fafc;
}

.role-item:hover { background: #f0f7ff; }
.role-item.active { background: #e6f0ff; border: 1px solid #2c80ff; }

.role-info { display: flex; align-items: center; gap: 12px; }
.role-icon { font-size: 24px; }
.role-detail { display: flex; flex-direction: column; }
.role-name { font-size: 14px; font-weight: 500; color: #303133; }
.role-code { font-size: 12px; color: #909399; }
.role-meta { display: flex; align-items: center; gap: 12px; }
.user-count { font-size: 12px; color: #909399; }

.perm-section { padding: 16px 0; }
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-weight: 500;
  color: #303133;
}

.section-actions { display: flex; gap: 16px; }

.tree-node { display: flex; align-items: center; gap: 6px; }
.node-icon { color: #2c80ff; }

.form-footer {
  padding: 16px 0 0 0;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
}

:deep(.el-tree-node__content) { height: 36px; }
:deep(.el-tree-node__content:hover) { background-color: #f0f7ff; }
</style>

