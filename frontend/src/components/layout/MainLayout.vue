<template>
  <el-container class="main-layout">
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <img src="@/assets/logo.svg" alt="logo" class="logo-img" />
          <span class="logo-text" v-show="!isCollapse">医院科研项目管理系统</span>
        </div>
      </div>
      <div class="header-right">
        <el-badge :value="notificationCount" :hidden="notificationCount === 0" class="notification-badge">
          <el-button :icon="Bell" circle class="header-btn" @click="openNoticePage" />
        </el-badge>
        <el-dropdown @command="handleCommand" class="user-dropdown">
          <span class="user-info">
            <el-avatar :size="36" class="avatar">
              {{ userStore.userName?.charAt(0) }}
            </el-avatar>
            <div class="user-detail">
              <span class="user-name">{{ userStore.userName }}</span>
              <span class="user-role">{{ userStore.userRoleName }}</span>
            </div>
            <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="password">
                <el-icon><Lock /></el-icon>修改密码
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container class="main-container">
      <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
        <el-scrollbar class="sidebar-scrollbar">
          <el-menu
            :default-active="activeMenu"
            :default-openeds="defaultOpeneds"
            :collapse="isCollapse"
            :collapse-transition="false"
            class="sidebar-menu"
            @select="handleMenuSelect"
          >
            <template v-for="key in topMenuKeys" :key="key">
              <el-sub-menu :index="key" v-if="hasChildren(key)">
                <template #title>
                  <el-icon><component :is="getGroupIcon(key)" /></el-icon>
                  <span>{{ getGroupName(key) }}</span>
                </template>
                <el-menu-item
                  v-for="item in getChildren(key)"
                  :key="item.index"
                  :index="key + '-' + item.index"
                >
                  <el-icon><component :is="item.icon" /></el-icon>
                  <span>{{ item.title }}</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </el-scrollbar>

        <div class="sidebar-toggle" @click="toggleSidebar">
          <el-icon :size="18">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <span v-show="!isCollapse">收起菜单</span>
        </div>
      </el-aside>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, markRaw } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled, Folder, Money, Trophy, Document, Setting,
  Bell, User, Lock, SwitchButton, ArrowDown, Fold, Expand,
  DataAnalysis, List, Plus, Search, Edit, Checked, View,
  UserFilled, Files, Stamp, Calendar, Wallet, Finished,
  Monitor, Key, DataLine, OfficeBuilding, Download, Warning, Clock
} from '@element-plus/icons-vue'
import { useUserStore, ROLES } from '@/store/user'
import { useNoticeCenterStore } from '@/store/noticeCenter'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const noticeCenterStore = useNoticeCenterStore()

const isCollapse = ref(false)
const notificationCount = computed(() => noticeCenterStore.unreadCount)
const activeMenu = ref('dashboard-overview')
const defaultOpeneds = ref(['dashboard'])
let noticeTimer = null

const iconMap = {
  HomeFilled: markRaw(HomeFilled), Folder: markRaw(Folder),
  Money: markRaw(Money), Trophy: markRaw(Trophy),
  Document: markRaw(Document), Setting: markRaw(Setting),
  Bell: markRaw(Bell), User: markRaw(User),
  DataAnalysis: markRaw(DataAnalysis), List: markRaw(List),
  Plus: markRaw(Plus), Search: markRaw(Search),
  Edit: markRaw(Edit), Checked: markRaw(Checked),
  View: markRaw(View), UserFilled: markRaw(UserFilled),
  Files: markRaw(Files), Stamp: markRaw(Stamp),
  Calendar: markRaw(Calendar), Wallet: markRaw(Wallet),
  Finished: markRaw(Finished), Monitor: markRaw(Monitor),
  Key: markRaw(Key), DataLine: markRaw(DataLine),
  OfficeBuilding: markRaw(OfficeBuilding), Download: markRaw(Download),
  Warning: markRaw(Warning), Clock: markRaw(Clock),
  Lock: markRaw(Lock)
}

const resolveIcon = (iconName) => {
  if (!iconName) return markRaw(Folder)
  return iconMap[iconName] || markRaw(Folder)
}

const normalizePath = (p) => {
  if (!p) return ''
  return p.replace(/^\/+/, '')
}

const projectMenuOrder = {
  list: 1,
  apply: 2,
  'process-engine': 3,
  'progress-monitor': 4,
  monitor: 4,
  archive: 5
}

const projectLifecycleMenuIndexes = [
  'review',
  'report-review',
  'midterm-list',
  'midterm',
  'change-approval',
  'change',
  'finish-acceptance',
  'finish'
]

const sortMenuChildren = (key, children) => {
  if (key !== 'project') return children
  const getOrder = (item) => projectMenuOrder[item.index] ?? 999
  return [...children].sort((a, b) => getOrder(a) - getOrder(b))
}

const dedupeChildren = (children) => {
  const map = new Map()
  children.forEach((item) => {
    if (item?.index && !map.has(item.index)) {
      map.set(item.index, item)
    }
  })
  return Array.from(map.values())
}

const transformMenuChildren = (key, children) => {
  let next = dedupeChildren(children)

  if (key === 'fund') {
    const reimbursementEntry = next.find(item =>
      ['reimbursement', 'reimbursement-apply', 'reimbursement-approval'].includes(item.index)
    )
    const budgetReviewEntry = next.find(item => item.index === 'budget-review')
    next = next.filter(item => !['reimbursement', 'reimbursement-apply', 'reimbursement-approval'].includes(item.index))
    next = next.filter(item => item.index !== 'budget-review')
    if (reimbursementEntry) {
      next.push({
        ...reimbursementEntry,
        index: 'reimbursement',
        title: userStore.userRole === ROLES.FINANCE_STAFF ? '报销审批' : '报销管理',
        icon: reimbursementEntry.icon || resolveIcon('Edit')
      })
    }
    if (budgetReviewEntry || userStore.userRole === ROLES.FINANCE_STAFF) {
      next.push({
        ...(budgetReviewEntry || {}),
        index: 'budget-review',
        title: '预算审核',
        icon: (budgetReviewEntry && budgetReviewEntry.icon) || resolveIcon('Checked')
      })
    }
  }

  if (key === 'ethics') {
    const listEntry = next.find(item => item.index === 'list') || next.find(item => item.index === 'pending')
    const reviewEntry = next.find(item => item.index === 'review')
    next = next.filter(item => !['review', 'list', 'pending'].includes(item.index))
    if (listEntry) {
      next.push({
        ...listEntry,
        index: 'list',
        title: '审查申请',
        icon: listEntry.icon || resolveIcon('Document')
      })
    }
    if (reviewEntry) {
      next.push({
        ...reviewEntry,
        index: 'review',
        title: '伦理评审',
        icon: reviewEntry.icon || resolveIcon('List')
      })
    }
  }

  if (key === 'project') {
    const processEngineEntry = next.find(item => item.index === 'process-engine')
    const hasLifecycle = next.some(item => projectLifecycleMenuIndexes.includes(item.index))

    next = next.filter(item => !projectLifecycleMenuIndexes.includes(item.index))
    next = next.filter(item => item.index !== 'process-engine')

    if (processEngineEntry || hasLifecycle) {
      next.push({
        ...(processEngineEntry || {}),
        index: 'process-engine',
        title: '项目流程引擎',
        icon: (processEngineEntry && processEngineEntry.icon) || resolveIcon('Setting')
      })
    }

    if (userStore.userRole === ROLES.RESEARCHER) {
      next = next.map(item => (
        ['progress-monitor', 'monitor'].includes(item.index)
          ? { ...item, title: '进度查看' }
          : item
      ))
    }
  }

  return sortMenuChildren(key, next)
}

const dynamicMenuGroups = computed(() => {
  const tree = userStore.menuTree || []
  const groups = {}
  for (const menu of tree) {
    const key = normalizePath(menu.path) || menu.name
    const children = (menu.children || []).map(child => ({
      index: normalizePath(child.path) || '',
      title: child.name,
      icon: resolveIcon(child.icon)
    }))
    groups[key] = {
      name: menu.name,
      icon: resolveIcon(menu.icon),
      children: transformMenuChildren(key, children)
    }
  }
  return groups
})

const topMenuKeys = computed(() => {
  return (userStore.menuTree || []).map(m => normalizePath(m.path) || m.name)
})

const hasChildren = (key) => {
  const group = dynamicMenuGroups.value[key]
  return group && group.children && group.children.length > 0
}

const getChildren = (key) => {
  const group = dynamicMenuGroups.value[key]
  return group ? group.children : []
}

const getGroupIcon = (key) => {
  const group = dynamicMenuGroups.value[key]
  return group ? group.icon : markRaw(Folder)
}

const getGroupName = (key) => {
  const group = dynamicMenuGroups.value[key]
  return group ? group.name : key
}

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

const getMenuRoute = (module, page) => {
  const basePath = userStore.homeRoute
  if (userStore.userRole === ROLES.ETHICS_COMMITTEE && module === 'ethics') {
    if (page === 'committee') {
      return `${basePath}/manage/committee`
    }
    return `${basePath}/review/${page}`
  }
  if (module === 'fund' && page === 'budget-review') {
    return `${basePath}/fund/budget-review`
  }
  if (module === 'fund' && page === 'reimbursement' && userStore.userRole === ROLES.FINANCE_STAFF) {
    return `${basePath}/fund/reimbursement-approval`
  }
  return `${basePath}/${module}/${page}`
}

const handleMenuSelect = (index) => {
  const [module, ...rest] = index.split('-')
  const page = rest.join('-')
  const targetPath = getMenuRoute(module, page)
  activeMenu.value = index
  router.push(targetPath).catch(err => {
    console.error('路由跳转失败:', err)
  })
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'password') {
    router.push('/password')
  }
}

const refreshNoticeCount = async (background = true) => {
  if (!userStore.isLoggedIn) {
    return
  }
  await noticeCenterStore.refreshNotices({ background })
}

const openNoticePage = async () => {
  await refreshNoticeCount(true)
  router.push(`${userStore.homeRoute}/dashboard/notice`).catch(() => {})
}

const normalizeActiveMenu = (path) => {
  const parts = path.split('/').filter(Boolean)
  if (parts.length < 3) {
    return null
  }

  let module = parts[1]
  let page = parts.slice(2).join('-')

  if (parts[0] === 'ethics' && module === 'review') {
    module = 'ethics'
    page = parts.slice(2).join('-')
  } else if (parts[0] === 'ethics' && module === 'manage' && parts[2] === 'committee') {
    module = 'ethics'
    page = 'committee'
  }

  if (module === 'fund' && (page === 'reimbursement-apply' || page === 'reimbursement-approval')) {
    page = 'reimbursement'
  }
  if (module === 'fund' && page === 'budget-review') {
    page = 'budget-review'
  }

  if (module === 'ethics' && page === 'pending') {
    page = 'list'
  }

  if (module === 'project') {
    const hitLifecyclePage = page === 'process-engine' || projectLifecycleMenuIndexes.some(prefix => (
      page === prefix || page.startsWith(`${prefix}-`)
    ))
    if (hitLifecyclePage) {
      page = 'process-engine'
    }
  }

  return { module, page }
}

watch(() => route.path, (path) => {
  const normalized = normalizeActiveMenu(path)
  if (!normalized) {
    return
  }
  activeMenu.value = `${normalized.module}-${normalized.page}`
  if (!defaultOpeneds.value.includes(normalized.module)) {
    defaultOpeneds.value = [...defaultOpeneds.value, normalized.module]
  }
}, { immediate: true })

onMounted(async () => {
  if (userStore.isLoggedIn && !userStore.menusLoaded) {
    await userStore.fetchMenus()
  }

  await refreshNoticeCount(false)
  noticeTimer = window.setInterval(() => {
    refreshNoticeCount(true).catch(() => {})
  }, 60000)
})

onUnmounted(() => {
  if (noticeTimer) {
    window.clearInterval(noticeTimer)
    noticeTimer = null
  }
})

watch(
  () => [userStore.userRole, userStore.userInfo?.id],
  () => {
    refreshNoticeCount(true).catch(() => {})
  }
)
</script>

<style scoped>
.main-layout {
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.header {
  height: 60px;
  background: linear-gradient(135deg, #1a3a5f 0%, #2c5282 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-img {
  width: 36px;
  height: 36px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  white-space: nowrap;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-btn {
  background: rgba(255, 255, 255, 0.1);
  border: none;
  color: #fff;
}

.header-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.notification-badge :deep(.el-badge__content) {
  background-color: #f56c6c;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
}

.avatar {
  background: linear-gradient(135deg, #2c80ff 0%, #667eea 100%);
  color: #fff;
  font-weight: 600;
}

.user-detail {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  line-height: 1.2;
}

.user-role {
  font-size: 12px;
  opacity: 0.8;
  line-height: 1.2;
}

.dropdown-icon {
  margin-left: 4px;
  font-size: 12px;
}

.main-container {
  height: calc(100vh - 60px);
  overflow: hidden;
}

.sidebar {
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-scrollbar {
  flex: 1;
  overflow: hidden;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 240px;
}

.sidebar-menu :deep(.el-sub-menu__title) {
  height: 54px;
  line-height: 54px;
  font-size: 14px;
  font-weight: 500;
  color: #1a3a5f;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: #f0f7ff;
  color: #2c80ff;
}

.sidebar-menu :deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
  color: #2c80ff;
}

.sidebar-menu :deep(.el-sub-menu__title .el-icon) {
  font-size: 18px;
  margin-right: 8px;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 46px;
  line-height: 46px;
  font-size: 13px;
  color: #606266;
  padding-left: 50px !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background-color: #f0f7ff;
  color: #2c80ff;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #e6f0ff 0%, #f0f7ff 100%);
  color: #2c80ff;
  border-right: 3px solid #2c80ff;
}

.sidebar-menu :deep(.el-menu-item .el-icon) {
  font-size: 16px;
  margin-right: 8px;
}

.sidebar-menu.el-menu--collapse :deep(.el-sub-menu__title) {
  padding: 0 20px;
}

.sidebar-menu.el-menu--collapse :deep(.el-menu-item) {
  padding-left: 20px !important;
}

.sidebar-toggle {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  border-top: 1px solid #f0f0f0;
  color: #909399;
  font-size: 13px;
  transition: all 0.3s;
  flex-shrink: 0;
}

.sidebar-toggle:hover {
  background-color: #f5f7fa;
  color: #2c80ff;
}

.main-content {
  background-color: #ffffff;
  padding: 20px;
  overflow-y: auto;
  overflow-x: hidden;
}

.sidebar-scrollbar :deep(.el-scrollbar__wrap) {
  overflow-x: hidden;
}

.main-content::-webkit-scrollbar {
  width: 6px;
}

.main-content::-webkit-scrollbar-thumb {
  background-color: #c0c4cc;
  border-radius: 3px;
}

.main-content::-webkit-scrollbar-track {
  background-color: transparent;
}
</style>
