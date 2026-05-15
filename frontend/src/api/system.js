import request from '@/utils/request'

// ==================== 认证权限 ====================

/** 获取当前用户的菜单权限（动态菜单） */
export function getUserMenus() {
  return request({ url: '/auth/menus', method: 'get' })
}

/** 当前登录用户修改密码 */
export function changeSelfPassword(data) {
  return request({ url: '/auth/password', method: 'put', data, skipTokenRefresh: true })
}

// ==================== 用户管理 ====================

/** 分页查询用户列表 */
export function listUsers(params) {
  return request({ url: '/system/user/list', method: 'get', params })
}

/** 根据ID查询用户详情 */
export function getUser(id) {
  return request({ url: `/system/user/${id}`, method: 'get' })
}

/** 新增用户 */
export function createUser(data) {
  return request({ url: '/system/user', method: 'post', data })
}

/** 更新用户 */
export function updateUser(data) {
  return request({ url: '/system/user', method: 'put', data })
}

/** 删除用户 */
export function deleteUser(id) {
  return request({ url: `/system/user/${id}`, method: 'delete' })
}

/** 重置密码 */
export function resetUserPwd(id) {
  return request({ url: `/system/user/${id}/resetPwd`, method: 'put' })
}

/** 修改用户状态 */
export function updateUserStatus(id, status) {
  return request({ url: `/system/user/${id}/status/${status}`, method: 'put' })
}

/** 导出用户列表 */
export function exportUsers(params) {
  return request({ url: '/system/user/export', method: 'get', params })
}

/** 批量导入用户 */
export function importUsers(userList) {
  return request({ url: '/system/user/import', method: 'post', data: userList })
}

// ==================== 组织机构管理 ====================

/** 获取组织机构树 */
export function getDeptTree() {
  return request({ url: '/system/dept/tree', method: 'get' })
}

/** 根据ID查询部门详情 */
export function getDept(id) {
  return request({ url: `/system/dept/${id}`, method: 'get' })
}

/** 新增部门 */
export function createDept(data) {
  return request({ url: '/system/dept', method: 'post', data })
}

/** 更新部门 */
export function updateDept(data) {
  return request({ url: '/system/dept', method: 'put', data })
}

/** 删除部门 */
export function deleteDept(id) {
  return request({ url: `/system/dept/${id}`, method: 'delete' })
}

// ==================== 角色权限管理 ====================

/** 查询所有角色列表 */
export function listRoles() {
  return request({ url: '/system/role/list', method: 'get' })
}

/** 根据ID查询角色详情 */
export function getRole(id) {
  return request({ url: `/system/role/${id}`, method: 'get' })
}

/** 新增角色 */
export function createRole(data) {
  return request({ url: '/system/role', method: 'post', data })
}

/** 更新角色 */
export function updateRole(data) {
  return request({ url: '/system/role', method: 'put', data })
}

/** 删除角色 */
export function deleteRole(id) {
  return request({ url: `/system/role/${id}`, method: 'delete' })
}

/** 保存角色权限 */
export function saveRolePermission(data) {
  return request({ url: '/system/role/permission', method: 'put', data })
}

/** 获取菜单树 */
export function getMenuTree() {
  return request({ url: '/system/role/menuTree', method: 'get' })
}

/** 查询角色下的用户列表 */
export function listRoleUsers(roleId) {
  return request({ url: `/system/role/${roleId}/users`, method: 'get' })
}

/** 分配角色成员 */
export function addRoleUser(roleId, data) {
  return request({ url: `/system/role/${roleId}/users`, method: 'post', data })
}

/** 从角色中移除用户 */
export function removeRoleUser(roleId, userId) {
  return request({ url: `/system/role/${roleId}/users/${userId}`, method: 'delete' })
}

// ==================== 数据字典管理 ====================

/** 查询所有字典类型 */
export function listDictTypes() {
  return request({ url: '/system/dict/type/list', method: 'get' })
}

/** 根据ID查询字典类型 */
export function getDictType(id) {
  return request({ url: `/system/dict/type/${id}`, method: 'get' })
}

/** 新增字典类型 */
export function createDictType(data) {
  return request({ url: '/system/dict/type', method: 'post', data })
}

/** 更新字典类型 */
export function updateDictType(data) {
  return request({ url: '/system/dict/type', method: 'put', data })
}

/** 删除字典类型 */
export function deleteDictType(id) {
  return request({ url: `/system/dict/type/${id}`, method: 'delete' })
}

/** 根据字典类型ID查询字典数据列表 */
export function listDictData(dictTypeId) {
  return request({ url: `/system/dict/data/list/${dictTypeId}`, method: 'get' })
}

/** 新增字典数据 */
export function createDictData(data) {
  return request({ url: '/system/dict/data', method: 'post', data })
}

/** 更新字典数据 */
export function updateDictData(data) {
  return request({ url: '/system/dict/data', method: 'put', data })
}

/** 删除字典数据 */
export function deleteDictData(id) {
  return request({ url: `/system/dict/data/${id}`, method: 'delete' })
}

// ==================== 系统日志管理 ====================

/** 分页查询操作日志 */
export function listOperLogs(params) {
  return request({ url: '/system/log/oper/list', method: 'get', params })
}

/** 查询操作日志详情 */
export function getOperLog(id) {
  return request({ url: `/system/log/oper/${id}`, method: 'get' })
}

/** 清空操作日志 */
export function clearOperLogs() {
  return request({ url: '/system/log/oper/clean', method: 'delete' })
}

/** 分页查询登录日志 */
export function listLoginLogs(params) {
  return request({ url: '/system/log/login/list', method: 'get', params })
}

/** 清空登录日志 */
export function clearLoginLogs() {
  return request({ url: '/system/log/login/clean', method: 'delete' })
}

/** 导出操作日志 */
export function exportOperLogs(params) {
  return request({ url: '/system/log/oper/export', method: 'get', params })
}

/** 导出登录日志 */
export function exportLoginLogs(params) {
  return request({ url: '/system/log/login/export', method: 'get', params })
}

// ==================== 系统监控 ====================

/** 获取服务器信息 */
export function getServerInfo() {
  return request({ url: '/system/monitor/server', method: 'get' })
}

/** 获取JVM信息 */
export function getJvmInfo() {
  return request({ url: '/system/monitor/jvm', method: 'get' })
}

/** 获取缓存信息 */
export function getCacheInfo() {
  return request({ url: '/system/monitor/cache', method: 'get' })
}

/** 获取缓存键名列表 */
export function getCacheKeys(pattern) {
  return request({ url: '/system/monitor/cache/keys', method: 'get', params: { pattern } })
}

/** 删除指定缓存键 */
export function deleteCacheKey(key) {
  return request({ url: '/system/monitor/cache/key', method: 'delete', params: { key } })
}

/** 清空所有缓存 */
export function clearCache() {
  return request({ url: '/system/monitor/cache/clean', method: 'delete' })
}

/** 获取在线用户列表 */
export function getOnlineUsers() {
  return request({ url: '/system/monitor/online/users', method: 'get' })
}

/** 强制用户下线 */
export function forceLogout(tokenId) {
  return request({ url: '/system/monitor/online/force-logout', method: 'delete', params: { tokenId } })
}

/** 强制所有用户下线 */
export function forceLogoutAll() {
  return request({ url: '/system/monitor/online/force-logout-all', method: 'delete' })
}
