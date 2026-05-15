import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import request from '@/utils/request'
import { usePermissionStore } from '@/store/permission'

export const ROLES = {
  ADMIN: 'admin',
  RESEARCH_MANAGER: 'research_manager',
  DEPARTMENT_HEAD: 'department_head',
  RESEARCHER: 'researcher',
  ETHICS_COMMITTEE: 'ethics_committee',
  FINANCE_STAFF: 'finance_staff'
}

export const ETHICS_SUB_ROLES = {
  SECRETARY: 'ethics_secretary',
  CHAIRMAN: 'ethics_chairman',
  VICE_CHAIRMAN: 'ethics_vice_chairman',
  MEMBER: 'ethics_member'
}

export const ROLE_NAMES = {
  [ROLES.ADMIN]: '系统管理员',
  [ROLES.RESEARCH_MANAGER]: '科研管理人员',
  [ROLES.DEPARTMENT_HEAD]: '科室主任',
  [ROLES.RESEARCHER]: '科研人员',
  [ROLES.ETHICS_COMMITTEE]: '伦理委员会',
  [ROLES.FINANCE_STAFF]: '财务人员'
}

export const ETHICS_SUB_ROLE_NAMES = {
  [ETHICS_SUB_ROLES.SECRETARY]: '伦理秘书',
  [ETHICS_SUB_ROLES.CHAIRMAN]: '主任委员',
  [ETHICS_SUB_ROLES.VICE_CHAIRMAN]: '副主任委员',
  [ETHICS_SUB_ROLES.MEMBER]: '委员'
}

export const ROLE_HOME_ROUTES = {
  [ROLES.ADMIN]: '/admin',
  [ROLES.RESEARCH_MANAGER]: '/research-manager',
  [ROLES.DEPARTMENT_HEAD]: '/department',
  [ROLES.RESEARCHER]: '/researcher',
  [ROLES.ETHICS_COMMITTEE]: '/ethics',
  [ROLES.FINANCE_STAFF]: '/finance'
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const menuTree = ref(JSON.parse(localStorage.getItem('menuTree') || '[]'))
  const perms = ref(JSON.parse(localStorage.getItem('perms') || '[]'))
  const menusLoaded = ref(false)

  const isLoggedIn = computed(() => !!token.value)
  const userRole = computed(() => userInfo.value?.role || '')
  const userName = computed(() => userInfo.value?.name || '')
  const userRoleName = computed(() => {
    if (userRole.value === ROLES.ETHICS_COMMITTEE && userInfo.value?.ethicsSubRole) {
      return ETHICS_SUB_ROLE_NAMES[userInfo.value.ethicsSubRole] || '伦理委员会'
    }
    return ROLE_NAMES[userRole.value] || ''
  })
  const homeRoute = computed(() => ROLE_HOME_ROUTES[userRole.value] || '/login')
  const ethicsSubRole = computed(() => userInfo.value?.ethicsSubRole || '')

  const saveUserInfo = (info) => {
    userInfo.value = {
      id: info.id,
      username: info.username,
      name: info.name,
      role: info.role,
      department: info.department,
      ethicsSubRole: info.ethicsSubRole || ''
    }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  const clearAuthState = () => {
    token.value = ''
    userInfo.value = null
    menuTree.value = []
    perms.value = []
    menusLoaded.value = false
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('menuTree')
    localStorage.removeItem('perms')
    const permStore = usePermissionStore()
    permStore.clear()
  }

  const login = async (username, password, captcha, captchaId) => {
    const res = await request.post('/auth/login', { username, password, captcha, captchaId })
    const { token: newToken, userInfo: newUserInfo } = res.data || {}

    if (!newToken) {
      throw new Error('Token为空')
    }

    token.value = newToken
    localStorage.setItem('token', newToken)
    saveUserInfo(newUserInfo)

    try {
      await fetchMenus(newToken)
    } catch (error) {
      console.warn('[菜单] 登录后加载菜单失败，将在导航时重试:', error)
    }

    try {
      const permStore = usePermissionStore()
      await permStore.fetchPermissions()
    } catch (error) {
      console.warn('[权限] 登录后加载权限失败:', error)
    }

    return userInfo.value
  }

  const logout = () => {
    request.post('/auth/logout', null, { skipTokenRefresh: true }).catch(() => {})
    clearAuthState()
  }

  const fetchUserInfo = async () => {
    const res = await request.get('/auth/info')
    saveUserInfo(res.data)
    return userInfo.value
  }

  const fetchMenus = async (tokenOverride = '') => {
    try {
      const config = {}
      if (tokenOverride) {
        config.headers = { Authorization: `Bearer ${tokenOverride}` }
      }

      const res = await request.get('/auth/menus', config)
      menuTree.value = res.data?.menus || []
      perms.value = res.data?.perms || []
      menusLoaded.value = true
      localStorage.setItem('menuTree', JSON.stringify(menuTree.value))
      localStorage.setItem('perms', JSON.stringify(perms.value))
    } catch (error) {
      const cachedMenus = JSON.parse(localStorage.getItem('menuTree') || '[]')
      if (cachedMenus.length > 0) {
        menuTree.value = cachedMenus
        perms.value = JSON.parse(localStorage.getItem('perms') || '[]')
        menusLoaded.value = true
        return
      }

      menuTree.value = []
      perms.value = []
      menusLoaded.value = false
      throw error
    }
  }

  const hasRole = (role) => {
    return userRole.value === role
  }

  const hasAnyRole = (roles) => {
    return roles.includes(userRole.value)
  }

  const hasEthicsSubRole = (subRole) => {
    return userRole.value === ROLES.ETHICS_COMMITTEE && ethicsSubRole.value === subRole
  }

  const hasPerm = (perm) => {
    if (perms.value.includes('*:*:*')) return true
    return perms.value.includes(perm)
  }

  const hasMenuAccess = (menuPath) => {
    if (userRole.value === ROLES.ADMIN) return true
    if (!menusLoaded.value || menuTree.value.length === 0) return false
    return findMenuByPath(menuTree.value, menuPath)
  }

  const findMenuByPath = (menus, path) => {
    for (const menu of menus) {
      if (menu.path === path) return true
      if (menu.children && menu.children.length > 0) {
        if (findMenuByPath(menu.children, path)) return true
      }
    }
    return false
  }

  return {
    token,
    userInfo,
    menuTree,
    perms,
    menusLoaded,
    isLoggedIn,
    userRole,
    userName,
    userRoleName,
    homeRoute,
    ethicsSubRole,
    login,
    logout,
    fetchUserInfo,
    fetchMenus,
    hasRole,
    hasAnyRole,
    hasEthicsSubRole,
    hasPerm,
    hasMenuAccess
  }
})
