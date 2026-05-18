import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { useUserStore, ROLES, ETHICS_SUB_ROLES } from '@/store/user'
import {
  getProjectList,
  getProjectProcessEngineTasks,
  getProgressMonitorList
} from '@/api/project'
import { getReimbursementList, getWarningList } from '@/api/fund'
import { getAchievementList, getPendingAchievementList } from '@/api/achievement'
import {
  getApplicationList,
  getPrecheckList,
  getAssignList,
  getMyReviewTasks,
  getDecisionList
} from '@/api/ethics'
import { getProjectStatusDisplayText } from '@/utils/ethicsGate'

const READ_STORAGE_KEY = 'notice-center-read-state'
const CACHE_STORAGE_KEY = 'notice-center-cache'
const PUBLISHED_STORAGE_KEY = 'notice-center-published'
const DAY_MS = 24 * 60 * 60 * 1000

const MODULE_LABELS = {
  project: '项目',
  fund: '经费',
  achievement: '成果',
  ethics: '伦理',
  notice: '公告'
}

const EVENT_LABELS = {
  submit_for_review: '项目提交审核',
  submit_progress_report: '进展报告提交',
  submit_midterm: '中期检查提交',
  project_change_apply: '项目变更申请',
  project_finish_apply: '项目结题申请',
  submit_reimbursement: '报销申请提交',
  reimbursement_stuck: '报销流程卡顿',
  submit_achievement: '成果提交审核',
  achievement_unreviewed: '成果超期未审',
  assign_for_review: '分配伦理评审',
  committee_decision_todo: '伦理决议待处理',
  committee_approve: '伦理审查通过',
  ethics_review_overdue: '伦理审查逾期',
  ethics_precheck_todo: '伦理形式预审',
  ethics_review_task: '伦理评审任务',
  ethics_need_revision: '伦理需修改',
  ethics_rejected: '伦理未通过',
  progress_delay: '项目进度预警',
  fund_anomaly: '经费异常预警',
  project_need_revision: '项目需修改',
  project_rejected: '项目被驳回',
  project_ethics_pending: '伦理待审查',
  project_suspended: '项目暂停',
  initiate_closing: '进入结题准备',
  final_approval: '项目结题通过',
  reimbursement_rejected: '报销被驳回',
  reimbursement_approved: '报销已通过',
  achievement_rejected: '成果被驳回',
  achievement_approved: '成果已通过',
  published_notice: '通知公告'
}

const LEVEL_WEIGHT = {
  danger: 4,
  warning: 3,
  info: 2,
  success: 1
}

const parseDateTime = (value) => {
  if (!value) return null
  if (value instanceof Date) {
    return Number.isNaN(value.getTime()) ? null : value
  }
  if (typeof value === 'number') {
    const date = new Date(value)
    return Number.isNaN(date.getTime()) ? null : date
  }
  const text = String(value).trim()
  if (!text) return null

  const directDate = new Date(text)
  if (!Number.isNaN(directDate.getTime())) {
    return directDate
  }
  const normalizedDate = new Date(text.replace(' ', 'T'))
  if (!Number.isNaN(normalizedDate.getTime())) {
    return normalizedDate
  }
  return null
}

const toDateTimeText = (value) => {
  const date = parseDateTime(value)
  if (!date) return '-'
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

const toDaysSince = (value) => {
  const date = parseDateTime(value)
  if (!date) return null
  const days = (Date.now() - date.getTime()) / DAY_MS
  return Math.floor(days)
}

const toList = (payload) => {
  if (!payload) return []
  const data = payload.data
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.list)) return data.list
  if (Array.isArray(data?.records)) return data.records
  return []
}

const toUserKey = (userStore) => {
  const role = userStore.userRole || 'unknown'
  const userInfo = userStore.userInfo || {}
  const id = userInfo.id ?? userInfo.username ?? userInfo.name ?? 'anonymous'
  return `${role}:${id}`
}

const safeParseObject = (text) => {
  if (!text) return {}
  try {
    const value = JSON.parse(text)
    return value && typeof value === 'object' ? value : {}
  } catch (error) {
    return {}
  }
}

const getStoredReadMap = () => safeParseObject(localStorage.getItem(READ_STORAGE_KEY))
const getStoredCacheMap = () => safeParseObject(localStorage.getItem(CACHE_STORAGE_KEY))
const getStoredPublishedList = () => {
  const parsed = safeParseObject(localStorage.getItem(PUBLISHED_STORAGE_KEY))
  if (Array.isArray(parsed)) {
    return parsed
  }
  return []
}

const setStoredReadMap = (value) => {
  localStorage.setItem(READ_STORAGE_KEY, JSON.stringify(value))
}

const setStoredCacheMap = (value) => {
  localStorage.setItem(CACHE_STORAGE_KEY, JSON.stringify(value))
}

const setStoredPublishedList = (value) => {
  localStorage.setItem(PUBLISHED_STORAGE_KEY, JSON.stringify(value))
}

const normalizeEthicsSubRole = (subRole) => {
  const value = String(subRole || '').trim().toLowerCase()
  if (!value) return ''
  if (value === 'chairman') return ETHICS_SUB_ROLES.CHAIRMAN
  if (value === 'vice_chairman') return ETHICS_SUB_ROLES.VICE_CHAIRMAN
  if (value === 'secretary') return ETHICS_SUB_ROLES.SECRETARY
  if (value === 'member') return ETHICS_SUB_ROLES.MEMBER
  return value
}

const normalizeRoleCode = (role) => {
  const value = String(role || '').trim().toLowerCase()
  if (!value) return ''
  if (value === 'finance') return ROLES.FINANCE_STAFF
  if (value === 'manager') return ROLES.RESEARCH_MANAGER
  if (value === 'dept_head') return ROLES.DEPARTMENT_HEAD
  return value
}

const canPublishByUserStore = (userStore) => {
  const role = userStore.userRole
  if (role === ROLES.ADMIN) return true
  if (role === ROLES.DEPARTMENT_HEAD) return true
  if (role !== ROLES.ETHICS_COMMITTEE) return false
  const subRole = normalizeEthicsSubRole(userStore.ethicsSubRole)
  return subRole === ETHICS_SUB_ROLES.CHAIRMAN || subRole === ETHICS_SUB_ROLES.VICE_CHAIRMAN
}

const canPublishToSpecificMembersByUserStore = (userStore) => {
  const role = userStore.userRole
  if (role === ROLES.DEPARTMENT_HEAD) return true
  if (role !== ROLES.ETHICS_COMMITTEE) return false
  const subRole = normalizeEthicsSubRole(userStore.ethicsSubRole)
  return subRole === ETHICS_SUB_ROLES.CHAIRMAN || subRole === ETHICS_SUB_ROLES.VICE_CHAIRMAN
}

const normalizeTargetUsers = (targetUsers) => {
  if (!Array.isArray(targetUsers)) return []
  const unique = new Map()
  targetUsers.forEach(item => {
    const rawId = item?.id ?? item?.userId ?? item?.value ?? ''
    const id = String(rawId || '').trim()
    if (!id || unique.has(id)) return
    const rawName = item?.name ?? item?.label ?? item?.username ?? ''
    const name = String(rawName || '').trim()
    unique.set(id, { id, name: name || id })
  })
  return Array.from(unique.values())
}

const extractNoticeTargetIdSet = (notice) => {
  const set = new Set()
  const userIds = Array.isArray(notice?.targetUserIds) ? notice.targetUserIds : []
  userIds.forEach(item => {
    const id = String(item || '').trim()
    if (id) set.add(id)
  })
  const users = Array.isArray(notice?.targetUsers) ? notice.targetUsers : []
  users.forEach(item => {
    const id = String(item?.id ?? item?.userId ?? item?.username ?? '').trim()
    if (id) set.add(id)
  })
  return set
}

const resolvePublishScopeByUserStore = (userStore) => {
  const role = userStore.userRole
  const department = userStore.userInfo?.department || ''
  if (role === ROLES.ADMIN) {
    return { type: 'all', label: '全员可见', department: '' }
  }
  if (role === ROLES.DEPARTMENT_HEAD) {
    return { type: 'department', label: `本科室可见（${department || '未设置科室'}）`, department }
  }
  if (role === ROLES.ETHICS_COMMITTEE && canPublishByUserStore(userStore)) {
    return { type: 'ethics', label: '伦理委员会可见', department: '' }
  }
  return { type: 'none', label: '无发布权限', department: '' }
}

const canViewPublishedNotice = (notice, userStore) => {
  const role = userStore.userRole
  const department = userStore.userInfo?.department || ''
  if (role === ROLES.ADMIN) return true

  const scopeType = notice?.scopeType || 'all'
  if (scopeType === 'all') return true
  if (scopeType === 'department') {
    if (!department || !notice.scopeDepartment) return false
    const isDepartmentMember = role === ROLES.DEPARTMENT_HEAD || role === ROLES.RESEARCHER
    return isDepartmentMember && department === notice.scopeDepartment
  }
  if (scopeType === 'ethics') {
    return role === ROLES.ETHICS_COMMITTEE
  }
  if (scopeType === 'specific') {
    const targetIdSet = extractNoticeTargetIdSet(notice)
    if (targetIdSet.size === 0) return false
    const userId = String(userStore.userInfo?.id ?? '').trim()
    const username = String(userStore.userInfo?.username ?? '').trim()
    if (userId && targetIdSet.has(userId)) return true
    if (username && targetIdSet.has(username)) return true
    const publisherId = String(notice?.publisherId || '').trim()
    return Boolean(publisherId) && publisherId === userId
  }
  return false
}

const toHomeRoute = (homeRoute, path) => {
  const base = homeRoute || ''
  if (!path) return `${base}/dashboard/notice`
  const normalized = path.startsWith('/') ? path : `/${path}`
  return `${base}${normalized}`
}

const toProjectDetailRoute = (homeRoute, projectId) => {
  if (!projectId) return toHomeRoute(homeRoute, '/project/list')
  return toHomeRoute(homeRoute, `/project/detail/${projectId}`)
}

const toNoticeId = (eventCode, sourceKey, timeText, route) =>
  `${eventCode}|${sourceKey || '-'}|${timeText || '-'}|${route || '-'}`

const createNotice = ({
  eventCode,
  title,
  content,
  time,
  level = 'info',
  module = 'project',
  route,
  sourceKey
}) => {
  const date = parseDateTime(time)
  const timeText = toDateTimeText(time)
  return {
    id: toNoticeId(eventCode, sourceKey, timeText, route),
    eventCode,
    eventLabel: EVENT_LABELS[eventCode] || eventCode,
    title,
    content,
    time: timeText,
    rawTime: time || '',
    sortTime: date ? date.getTime() : 0,
    level,
    module,
    moduleLabel: MODULE_LABELS[module] || module,
    route: route || '',
    read: false
  }
}

const buildPublishedNoticeRowsForUser = (homeRoute, userStore) => {
  const rows = getStoredPublishedList()
  if (!Array.isArray(rows) || rows.length === 0) {
    return []
  }
  return rows
    .filter(row => canViewPublishedNotice(row, userStore))
    .map(row => {
      const targetUsers = normalizeTargetUsers(row.targetUsers)
      const targetText = targetUsers.map(item => item.name).filter(Boolean)
      const targetSummary = targetText.length > 3
        ? `${targetText.slice(0, 3).join('、')}等${targetText.length}人`
        : targetText.join('、')
      const scopeLabel = row.scopeType === 'department'
        ? `科室公告（${row.scopeDepartment || '未设置'}）`
        : row.scopeType === 'ethics'
          ? '伦理公告'
          : row.scopeType === 'specific'
            ? `指定成员公告（${targetSummary || '未指定成员'}）`
            : '全员公告'
      const publisher = row.publisherName || '系统'
      return createNotice({
        eventCode: 'published_notice',
        title: row.title || '通知公告',
        content: `${row.content || ''}（${scopeLabel}，发布人：${publisher}）`,
        time: row.createdAt,
        level: row.level || 'info',
        module: 'notice',
        route: toHomeRoute(homeRoute, '/dashboard/notice'),
        sourceKey: row.id
      })
    })
}

const normalizeTaskEventCode = (nodeCode) => {
  const mapping = {
    project_review: 'submit_for_review',
    report_review: 'submit_progress_report',
    midterm_check: 'submit_midterm',
    change_approval: 'project_change_apply',
    finish_acceptance: 'project_finish_apply'
  }
  return mapping[nodeCode] || 'submit_for_review'
}

const buildProcessTaskNotices = (tasks, homeRoute) => {
  const notices = []
  tasks
    .filter(task => ['pending', 'applying'].includes(task?.status))
    .forEach(task => {
      const nodeName = task.nodeName || '流程任务'
      const projectName = task.projectName || '-'
      const route = task.actionPath
        ? toHomeRoute(homeRoute, task.actionPath)
        : toHomeRoute(homeRoute, '/project/process-engine')
      notices.push(createNotice({
        eventCode: normalizeTaskEventCode(task.nodeCode),
        title: `待处理：${nodeName}`,
        content: `项目「${projectName}」${task.title || '有新的流程任务，请尽快处理'}`,
        time: task.submittedAt,
        level: 'warning',
        module: 'project',
        route,
        sourceKey: `${task.nodeCode || ''}:${task.recordId || task.projectId || projectName}`
      }))
    })
  return notices
}

const buildPendingReimbursementNotices = (rows, homeRoute) => {
  return rows
    .filter(row => row?.status === 'pending')
    .map(row => {
      const days = toDaysSince(row.applyTime || row.createdAt)
      const isStuck = days != null && days >= 5
      const title = isStuck ? '报销流程卡顿' : '报销申请待审核'
      const content = isStuck
        ? `项目「${row.projectName || '-'}」报销已待审 ${days} 天`
        : `项目「${row.projectName || '-'}」收到新的报销申请`
      return createNotice({
        eventCode: isStuck ? 'reimbursement_stuck' : 'submit_reimbursement',
        title,
        content,
        time: row.applyTime || row.createdAt,
        level: isStuck ? 'danger' : 'warning',
        module: 'fund',
        route: toHomeRoute(homeRoute, '/fund/reimbursement'),
        sourceKey: row.id || row.code || row.projectName
      })
    })
}

const buildPendingAchievementNotices = (rows, homeRoute) => {
  return rows
    .filter(row => row?.status === 'pending')
    .map(row => {
      const days = toDaysSince(row.submitTime || row.createTime || row.createdAt)
      const isOverdue = days != null && days >= 15
      return createNotice({
        eventCode: isOverdue ? 'achievement_unreviewed' : 'submit_achievement',
        title: isOverdue ? '成果超期未审核' : '成果待审核',
        content: isOverdue
          ? `成果「${row.title || '-'}」已待审 ${days} 天`
          : `成果「${row.title || '-'}」已提交审核`,
        time: row.submitTime || row.createTime || row.createdAt,
        level: isOverdue ? 'danger' : 'warning',
        module: 'achievement',
        route: toHomeRoute(homeRoute, '/achievement/list'),
        sourceKey: row.id || row.code || row.title
      })
    })
}

const buildProgressNotices = (rows, homeRoute) => {
  return rows
    .filter(row => row?.progressStatus === 'warning' || row?.progressStatus === 'delayed')
    .map(row => {
      const isWarning = row.progressStatus === 'warning'
      return createNotice({
        eventCode: 'progress_delay',
        title: isWarning ? '项目进度红色预警' : '项目进度滞后提醒',
        content: `项目「${row.projectName || '-'}」当前进度 ${row.progress || 0}% ，请跟进处理`,
        time: row.endDate,
        level: isWarning ? 'danger' : 'warning',
        module: 'project',
        route: toProjectDetailRoute(homeRoute, row.id),
        sourceKey: row.id || row.projectCode || row.projectName
      })
    })
}

const buildFundWarningNotices = (rows, homeRoute) => {
  return rows
    .filter(row => row?.status === 'pending')
    .map(row => {
      const level = row.level === 'critical' ? 'danger' : 'warning'
      return createNotice({
        eventCode: 'fund_anomaly',
        title: row.title || '经费异常预警',
        content: row.message || `项目「${row.projectName || '-'}」存在经费预警，请尽快处理`,
        time: row.createTime,
        level,
        module: 'fund',
        route: toHomeRoute(homeRoute, '/fund/warning'),
        sourceKey: row.id || row.projectId || row.projectName
      })
    })
}

const buildEthicsOverdueNotices = (rows, homeRoute, role) => {
  const route = role === ROLES.ETHICS_COMMITTEE
    ? toHomeRoute(homeRoute, '/review/list')
    : toHomeRoute(homeRoute, '/ethics/list')
  const notices = []
  rows.forEach(row => {
    const days = toDaysSince(row.applyDate)
    if (days == null || days < 30) return

    let level = 'warning'
    let suffix = '已超过 30 天未完成审查'
    if (days >= 50) {
      level = 'danger'
      suffix = '已超过 50 天，建议科研管理部门介入'
    } else if (days >= 40) {
      suffix = '已超过 40 天，建议伦理主任关注'
    }

    notices.push(createNotice({
      eventCode: 'ethics_review_overdue',
      title: '伦理审查逾期提醒',
      content: `申请「${row.projectName || '-'}」${suffix}`,
      time: row.applyDate,
      level,
      module: 'ethics',
      route,
      sourceKey: row.id || row.applicationNo || row.projectName
    }))
  })
  return notices
}

const buildResearcherProjectNotices = (rows, homeRoute) => {
  const mapping = {
    revise: {
      eventCode: 'project_need_revision',
      title: '项目需修改',
      level: 'warning',
      content: name => `项目「${name}」已退回修改`
    },
    rejected: {
      eventCode: 'project_rejected',
      title: '项目审核未通过',
      level: 'danger',
      content: name => `项目「${name}」已被驳回`
    },
    ethics_pending: {
      eventCode: 'project_ethics_pending',
      title: '伦理审查进行中',
      level: 'info',
      content: name => `项目「${name}」正在等待伦理审查结果`
    },
    suspended: {
      eventCode: 'project_suspended',
      title: '项目已暂停',
      level: 'danger',
      content: name => `项目「${name}」因伦理状态已暂停，请尽快处理`
    },
    finishing: {
      eventCode: 'initiate_closing',
      title: '项目进入结题准备',
      level: 'info',
      content: name => `项目「${name}」已进入结题准备阶段`
    },
    completed: {
      eventCode: 'final_approval',
      title: '项目结题通过',
      level: 'success',
      content: name => `项目「${name}」已完成结题`
    }
  }

  return rows
    .map(row => {
      const config = mapping[row?.status]
      if (!config) return null
      const projectName = row.name || row.projectName || '-'
      return createNotice({
        eventCode: config.eventCode,
        title: config.title,
        content: config.content(projectName),
        time: row.endDate || row.startDate,
        level: config.level,
        module: 'project',
        route: toProjectDetailRoute(homeRoute, row.id),
        sourceKey: row.id || row.code || projectName
      })
    })
    .filter(Boolean)
}

const buildResearcherReimbursementNotices = (rows, homeRoute) => {
  const mapping = {
    pending: {
      eventCode: 'submit_reimbursement',
      title: '报销申请审核中',
      level: 'info',
      content: projectName => `项目「${projectName}」报销申请已提交，等待审核`
    },
    rejected: {
      eventCode: 'reimbursement_rejected',
      title: '报销申请被驳回',
      level: 'warning',
      content: projectName => `项目「${projectName}」报销申请被驳回，请修改后重提`
    },
    approved: {
      eventCode: 'reimbursement_approved',
      title: '报销申请已通过',
      level: 'success',
      content: projectName => `项目「${projectName}」报销申请已审核通过`
    },
    paid: {
      eventCode: 'reimbursement_approved',
      title: '报销已支付',
      level: 'success',
      content: projectName => `项目「${projectName}」报销已完成支付`
    }
  }

  return rows
    .map(row => {
      const config = mapping[row?.status]
      if (!config) return null
      const projectName = row.projectName || '-'
      return createNotice({
        eventCode: config.eventCode,
        title: config.title,
        content: config.content(projectName),
        time: row.applyTime || row.createdAt || row.approveTime,
        level: config.level,
        module: 'fund',
        route: toHomeRoute(homeRoute, '/fund/reimbursement'),
        sourceKey: row.id || row.code || projectName
      })
    })
    .filter(Boolean)
}

const buildResearcherAchievementNotices = (rows, homeRoute) => {
  const mapping = {
    pending: {
      eventCode: 'submit_achievement',
      title: '成果待审核',
      level: 'info',
      content: title => `成果「${title}」已提交审核`
    },
    rejected: {
      eventCode: 'achievement_rejected',
      title: '成果审核未通过',
      level: 'warning',
      content: title => `成果「${title}」被驳回，请补充后重提`
    },
    approved: {
      eventCode: 'achievement_approved',
      title: '成果审核通过',
      level: 'success',
      content: title => `成果「${title}」已审核通过`
    }
  }

  return rows
    .map(row => {
      const config = mapping[row?.status]
      if (!config) return null
      const title = row.title || '-'
      return createNotice({
        eventCode: config.eventCode,
        title: config.title,
        content: config.content(title),
        time: row.submitTime || row.createTime || row.reviewTime,
        level: config.level,
        module: 'achievement',
        route: toHomeRoute(homeRoute, `/achievement/detail/${row.id}`),
        sourceKey: row.id || row.code || title
      })
    })
    .filter(Boolean)
}

const buildResearcherEthicsNotices = (rows, homeRoute) => {
  return rows
    .map(row => {
      const status = row?.status
      const projectName = row?.projectName || '-'
      if (status === 'revision') {
        return createNotice({
          eventCode: 'ethics_need_revision',
          title: '伦理申请需修改',
          content: `申请「${projectName}」需修改后重新提交`,
          time: row.revisionDate || row.applyDate,
          level: 'warning',
          module: 'ethics',
          route: toProjectDetailRoute(homeRoute, row.projectId),
          sourceKey: row.id || row.applicationNo || projectName
        })
      }
      if (status === 'rejected') {
        return createNotice({
          eventCode: 'ethics_rejected',
          title: '伦理申请未通过',
          content: `申请「${projectName}」未通过，请查看原因`,
          time: row.rejectedDate || row.applyDate,
          level: 'danger',
          module: 'ethics',
          route: toProjectDetailRoute(homeRoute, row.projectId),
          sourceKey: row.id || row.applicationNo || projectName
        })
      }
      if (status === 'approved') {
        return createNotice({
          eventCode: 'committee_approve',
          title: '伦理审查已通过',
          content: `申请「${projectName}」已通过伦理审查`,
          time: row.approvedDate || row.applyDate,
          level: 'success',
          module: 'ethics',
          route: toProjectDetailRoute(homeRoute, row.projectId),
          sourceKey: row.id || row.applicationNo || projectName
        })
      }
      if (['pending', 'prechecked', 'reviewing', 'waiting'].includes(status)) {
        return createNotice({
          eventCode: 'project_ethics_pending',
          title: '伦理审查进度提醒',
          content: `申请「${projectName}」当前状态：${getProjectStatusDisplayText(status, row.statusLabel)}`,
          time: row.applyDate,
          level: 'info',
          module: 'ethics',
          route: toProjectDetailRoute(homeRoute, row.projectId),
          sourceKey: row.id || row.applicationNo || projectName
        })
      }
      return null
    })
    .filter(Boolean)
}

const dedupeAndSortNotices = (rawNotices) => {
  const unique = new Map()
  rawNotices.forEach(item => {
    if (!item?.id) return
    unique.set(item.id, item)
  })
  return Array.from(unique.values()).sort((a, b) => {
    if (b.sortTime !== a.sortTime) return b.sortTime - a.sortTime
    return (LEVEL_WEIGHT[b.level] || 0) - (LEVEL_WEIGHT[a.level] || 0)
  })
}

export const useNoticeCenterStore = defineStore('notice-center', () => {
  const userStore = useUserStore()

  const loading = ref(false)
  const notices = ref([])
  const lastSyncAt = ref('')

  const currentUserKey = ref('')
  const readIdSet = ref(new Set())

  const unreadCount = computed(() => notices.value.filter(item => !item.read).length)
  const totalCount = computed(() => notices.value.length)
  const canPublishNotice = computed(() => canPublishByUserStore(userStore))
  const canPublishToSpecificMembers = computed(() => canPublishToSpecificMembersByUserStore(userStore))
  const publishScope = computed(() => resolvePublishScopeByUserStore(userStore))
  const publishScopeLabel = computed(() => publishScope.value.label)

  const ensureUserContext = () => {
    const userKey = toUserKey(userStore)
    if (currentUserKey.value === userKey) {
      return userKey
    }
    currentUserKey.value = userKey

    const allReadMap = getStoredReadMap()
    const userReadIds = Array.isArray(allReadMap[userKey]) ? allReadMap[userKey] : []
    readIdSet.value = new Set(userReadIds)

    const allCacheMap = getStoredCacheMap()
    const cacheRows = Array.isArray(allCacheMap[userKey]) ? allCacheMap[userKey] : []
    notices.value = cacheRows.map(item => ({
      ...item,
      read: readIdSet.value.has(item.id)
    }))
    return userKey
  }

  const persistReadState = () => {
    const userKey = ensureUserContext()
    const allReadMap = getStoredReadMap()
    allReadMap[userKey] = Array.from(readIdSet.value).slice(-500)
    setStoredReadMap(allReadMap)
  }

  const persistCache = () => {
    const userKey = ensureUserContext()
    const allCacheMap = getStoredCacheMap()
    allCacheMap[userKey] = notices.value.slice(0, 200)
    setStoredCacheMap(allCacheMap)
  }

  const applyReadState = (rows) => {
    return rows.map(item => ({
      ...item,
      read: readIdSet.value.has(item.id)
    }))
  }

  const loadDepartmentHeadNotices = async (homeRoute) => {
    const settled = await Promise.allSettled([
      getProjectProcessEngineTasks({ page: 1, pageSize: 200, status: 'pending' }, { silent: true }),
      getReimbursementList({ page: 1, pageSize: 200, status: 'pending' }),
      getPendingAchievementList({ page: 1, pageSize: 200, status: 'pending' }, { silent: true }),
      getProgressMonitorList({ page: 1, pageSize: 200, progressStatus: 'delayed' }, { silent: true }),
      getProgressMonitorList({ page: 1, pageSize: 200, progressStatus: 'warning' }, { silent: true })
    ])

    const taskRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
    const reimbursementRows = settled[1].status === 'fulfilled' ? toList(settled[1].value) : []
    const achievementRows = settled[2].status === 'fulfilled' ? toList(settled[2].value) : []
    const delayedRows = settled[3].status === 'fulfilled' ? toList(settled[3].value) : []
    const warningRows = settled[4].status === 'fulfilled' ? toList(settled[4].value) : []

    return [
      ...buildProcessTaskNotices(taskRows, homeRoute),
      ...buildPendingReimbursementNotices(reimbursementRows, homeRoute),
      ...buildPendingAchievementNotices(achievementRows, homeRoute),
      ...buildProgressNotices(delayedRows, homeRoute),
      ...buildProgressNotices(warningRows, homeRoute)
    ]
  }

  const loadManagerOrAdminNotices = async (homeRoute, role) => {
    const settled = await Promise.allSettled([
      getProjectProcessEngineTasks({ page: 1, pageSize: 200, status: 'pending' }, { silent: true }),
      getReimbursementList({ page: 1, pageSize: 200, status: 'pending' }),
      getPendingAchievementList({ page: 1, pageSize: 200, status: 'pending' }, { silent: true }),
      getProgressMonitorList({ page: 1, pageSize: 200, progressStatus: 'warning' }, { silent: true }),
      getApplicationList({ page: 1, pageSize: 200, status: 'reviewing' }, { silent: true })
    ])

    const taskRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
    const reimbursementRows = settled[1].status === 'fulfilled' ? toList(settled[1].value) : []
    const achievementRows = settled[2].status === 'fulfilled' ? toList(settled[2].value) : []
    const progressRows = settled[3].status === 'fulfilled' ? toList(settled[3].value) : []
    const ethicsRows = settled[4].status === 'fulfilled' ? toList(settled[4].value) : []

    return [
      ...buildProcessTaskNotices(taskRows, homeRoute),
      ...buildPendingReimbursementNotices(reimbursementRows, homeRoute),
      ...buildPendingAchievementNotices(achievementRows, homeRoute),
      ...buildProgressNotices(progressRows, homeRoute),
      ...buildEthicsOverdueNotices(ethicsRows, homeRoute, role)
    ]
  }

  const loadFinanceNotices = async (homeRoute) => {
    const settled = await Promise.allSettled([
      getReimbursementList({ page: 1, pageSize: 200, status: 'pending' }),
      getWarningList({ page: 1, pageSize: 200, status: 'pending' })
    ])

    const reimbursementRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
    const warningRows = settled[1].status === 'fulfilled' ? toList(settled[1].value) : []

    return [
      ...buildPendingReimbursementNotices(reimbursementRows, homeRoute),
      ...buildFundWarningNotices(warningRows, homeRoute)
    ]
  }

  const loadResearcherNotices = async (homeRoute) => {
    const settled = await Promise.allSettled([
      getProjectList({ page: 1, pageSize: 200 }),
      getReimbursementList({ page: 1, pageSize: 200 }),
      getAchievementList({ page: 1, pageSize: 200 }, { silent: true }),
      getApplicationList({ page: 1, pageSize: 200 }, { silent: true })
    ])

    const projectRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
    const reimbursementRows = settled[1].status === 'fulfilled' ? toList(settled[1].value) : []
    const achievementRows = settled[2].status === 'fulfilled' ? toList(settled[2].value) : []
    const ethicsRows = settled[3].status === 'fulfilled' ? toList(settled[3].value) : []

    return [
      ...buildResearcherProjectNotices(projectRows, homeRoute),
      ...buildResearcherReimbursementNotices(reimbursementRows, homeRoute),
      ...buildResearcherAchievementNotices(achievementRows, homeRoute),
      ...buildResearcherEthicsNotices(ethicsRows, homeRoute)
    ]
  }

  const loadEthicsCommitteeQueueNotices = async (homeRoute) => {
    const settled = await Promise.allSettled([
      getPrecheckList({ page: 1, pageSize: 200, status: 'pending' }, { silent: true }),
      getAssignList({ page: 1, pageSize: 200, assignStatus: 'pending' }, { silent: true }),
      getDecisionList({ page: 1, pageSize: 200, status: 'pending' }, { silent: true })
    ])

    const precheckRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
    const assignRows = settled[1].status === 'fulfilled' ? toList(settled[1].value) : []
    const decisionRows = settled[2].status === 'fulfilled' ? toList(settled[2].value) : []
    const noticesRows = []

    precheckRows.forEach(row => {
      noticesRows.push(createNotice({
        eventCode: 'ethics_precheck_todo',
        title: '伦理形式预审待处理',
        content: `申请「${row.projectName || '-'}」待进行形式预审`,
        time: row.applyDate,
        level: 'warning',
        module: 'ethics',
        route: toHomeRoute(homeRoute, '/review/pending'),
        sourceKey: `precheck:${row.id || row.applicationNo || row.projectName}`
      }))
    })

    assignRows
      .filter(row => row?.assignStatus === 'pending')
      .forEach(row => {
        noticesRows.push(createNotice({
          eventCode: 'assign_for_review',
          title: '伦理评审任务待分配',
          content: `申请「${row.projectName || '-'}」待分配评审委员`,
          time: row.applyDate || row.precheckDate,
          level: 'warning',
          module: 'ethics',
          route: toHomeRoute(homeRoute, '/review/assign'),
          sourceKey: `assign:${row.id || row.applicationNo || row.projectName}`
        }))
      })

    decisionRows
      .filter(row => row?.status === 'pending')
      .forEach(row => {
        noticesRows.push(createNotice({
          eventCode: 'committee_decision_todo',
          title: '伦理决议待处理',
          content: `申请「${row.projectName || '-'}」待做出最终决议`,
          time: row.reviewDate || row.decisionTime,
          level: 'warning',
          module: 'ethics',
          route: toHomeRoute(homeRoute, '/review/decision'),
          sourceKey: `decision:${row.id || row.applicationNo || row.projectName}`
        }))
      })

    return noticesRows
  }

  const loadAdminAllRoleNotices = async (homeRoute) => {
    // 系统管理员只接收系统层面的通知，不接收项目/经费/成果/伦理等业务模块的工作流通知
    // 发布类通知（系统公告）已在 refreshNotices 中通过 buildPublishedNoticeRowsForUser 合并
    return []
  }

  const loadEthicsCommitteeNotices = async (homeRoute) => {
    const subRole = normalizeEthicsSubRole(userStore.ethicsSubRole)
    const noticesRows = []
    const canHandleSecretaryWork = subRole === ETHICS_SUB_ROLES.SECRETARY || subRole === ETHICS_SUB_ROLES.CHAIRMAN
    const canHandleReviewerWork = subRole === ETHICS_SUB_ROLES.MEMBER || subRole === ETHICS_SUB_ROLES.CHAIRMAN

    if (canHandleSecretaryWork) {
      const settled = await Promise.allSettled([
        getPrecheckList({ page: 1, pageSize: 200, status: 'pending' }, { silent: true }),
        getAssignList({ page: 1, pageSize: 200, assignStatus: 'pending' }, { silent: true })
      ])
      const precheckRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
      const assignRows = settled[1].status === 'fulfilled' ? toList(settled[1].value) : []

      precheckRows.forEach(row => {
        noticesRows.push(createNotice({
          eventCode: 'ethics_precheck_todo',
          title: '伦理形式预审待处理',
          content: `申请「${row.projectName || '-'}」待进行形式预审`,
          time: row.applyDate,
          level: 'warning',
          module: 'ethics',
          route: toHomeRoute(homeRoute, '/review/pending'),
          sourceKey: row.id || row.applicationNo || row.projectName
        }))
      })

      assignRows
        .filter(row => row?.assignStatus === 'pending')
        .forEach(row => {
          noticesRows.push(createNotice({
            eventCode: 'assign_for_review',
            title: '伦理评审任务待分配',
            content: `申请「${row.projectName || '-'}」待分配评审委员`,
            time: row.applyDate || row.precheckDate,
            level: 'warning',
            module: 'ethics',
            route: toHomeRoute(homeRoute, '/review/assign'),
            sourceKey: row.id || row.applicationNo || row.projectName
          }))
        })
    }

    if (canHandleReviewerWork) {
      const settled = await Promise.allSettled([
        getMyReviewTasks({ page: 1, pageSize: 200, status: 'pending' }, { silent: true })
      ])
      const reviewRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
      reviewRows.forEach(row => {
        noticesRows.push(createNotice({
          eventCode: 'ethics_review_task',
          title: '伦理评审任务待处理',
          content: `申请「${row.projectName || '-'}」分配给您进行评审`,
          time: row.deadline || row.createdAt,
          level: 'warning',
          module: 'ethics',
          route: toHomeRoute(homeRoute, '/review/review'),
          sourceKey: row.id || row.applicationNo || row.projectName
        }))
      })
    } else {
      const settled = await Promise.allSettled([
        getDecisionList({ page: 1, pageSize: 200, status: 'pending' }, { silent: true })
      ])
      const decisionRows = settled[0].status === 'fulfilled' ? toList(settled[0].value) : []
      decisionRows
        .filter(row => row?.status === 'pending')
        .forEach(row => {
          noticesRows.push(createNotice({
            eventCode: 'committee_decision_todo',
            title: '伦理决议待处理',
            content: `申请「${row.projectName || '-'}」待做出最终决议`,
            time: row.reviewDate || row.decisionTime,
            level: 'warning',
            module: 'ethics',
            route: toHomeRoute(homeRoute, '/review/decision'),
            sourceKey: row.id || row.applicationNo || row.projectName
          }))
      })
    }

    return noticesRows
  }

  const buildNoticeListByRole = async () => {
    const role = normalizeRoleCode(userStore.userRole)
    const homeRoute = userStore.homeRoute
    if (!role || !homeRoute) return []

    if (role === ROLES.FINANCE_STAFF || homeRoute === '/finance') {
      return loadFinanceNotices(homeRoute || '/finance')
    }

    if (role === ROLES.ADMIN) {
      return loadAdminAllRoleNotices(homeRoute)
    }
    if (role === ROLES.DEPARTMENT_HEAD) {
      return loadDepartmentHeadNotices(homeRoute)
    }
    if (role === ROLES.RESEARCH_MANAGER) {
      return loadManagerOrAdminNotices(homeRoute, role)
    }
    if (role === ROLES.RESEARCHER) {
      return loadResearcherNotices(homeRoute)
    }
    if (role === ROLES.ETHICS_COMMITTEE) {
      return loadEthicsCommitteeNotices(homeRoute)
    }
    return []
  }

  const refreshNotices = async ({ background = false } = {}) => {
    if (!userStore.isLoggedIn) {
      notices.value = []
      return
    }
    ensureUserContext()
    if (!background) {
      loading.value = true
    }
    try {
      const homeRoute = userStore.homeRoute
      const roleRows = await buildNoticeListByRole()
      const publishedRows = buildPublishedNoticeRowsForUser(homeRoute, userStore)
      const sortedRows = dedupeAndSortNotices([...roleRows, ...publishedRows])
      notices.value = applyReadState(sortedRows)
      lastSyncAt.value = toDateTimeText(new Date())
      persistCache()
    } finally {
      loading.value = false
    }
  }

  const publishNotice = async (payload = {}) => {
    ensureUserContext()
    if (!canPublishNotice.value) {
      throw new Error('当前角色无发布通知权限')
    }

    const title = String(payload.title || '').trim()
    const content = String(payload.content || '').trim()
    const level = ['danger', 'warning', 'info', 'success'].includes(payload.level)
      ? payload.level
      : 'info'
    if (!title) {
      throw new Error('通知标题不能为空')
    }
    if (!content) {
      throw new Error('通知内容不能为空')
    }

    const scope = publishScope.value
    const publishMode = payload.publishMode === 'specific' ? 'specific' : 'scope'
    const targetUsers = normalizeTargetUsers(payload.targetUsers)

    if (publishMode === 'specific') {
      if (!canPublishToSpecificMembers.value) {
        throw new Error('当前角色不能指定成员发布通知')
      }
      if (targetUsers.length === 0) {
        throw new Error('请至少选择一个接收成员')
      }
    }

    if (publishMode !== 'specific' && scope.type === 'department' && !scope.department) {
      throw new Error('当前用户未配置所属科室，无法发布科室通知')
    }

    const scopeType = publishMode === 'specific' ? 'specific' : scope.type
    const noticeRow = {
      id: `manual_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`,
      title,
      content,
      level,
      createdAt: new Date().toISOString(),
      publisherId: String(userStore.userInfo?.id ?? ''),
      publisherRole: userStore.userRole || '',
      publisherName: userStore.userName || userStore.userInfo?.name || '系统',
      publisherDepartment: userStore.userInfo?.department || '',
      scopeType,
      scopeDepartment: scopeType === 'department' ? scope.department : '',
      targetUsers: scopeType === 'specific' ? targetUsers : [],
      targetUserIds: scopeType === 'specific' ? targetUsers.map(item => item.id) : []
    }

    const rows = getStoredPublishedList()
    rows.unshift(noticeRow)
    setStoredPublishedList(rows.slice(0, 500))
    await refreshNotices({ background: false })
    return noticeRow
  }

  const markAsRead = (noticeId) => {
    if (!noticeId) return
    ensureUserContext()
    if (!readIdSet.value.has(noticeId)) {
      readIdSet.value.add(noticeId)
      persistReadState()
    }
    notices.value = notices.value.map(item => (
      item.id === noticeId ? { ...item, read: true } : item
    ))
    persistCache()
  }

  const markAllAsRead = () => {
    ensureUserContext()
    const next = new Set(readIdSet.value)
    notices.value.forEach(item => {
      next.add(item.id)
    })
    readIdSet.value = next
    notices.value = notices.value.map(item => ({ ...item, read: true }))
    persistReadState()
    persistCache()
  }

  const clearReadState = () => {
    ensureUserContext()
    readIdSet.value = new Set()
    notices.value = notices.value.map(item => ({ ...item, read: false }))
    persistReadState()
    persistCache()
  }

  return {
    loading,
    notices,
    unreadCount,
    totalCount,
    canPublishNotice,
    canPublishToSpecificMembers,
    publishScope,
    publishScopeLabel,
    lastSyncAt,
    refreshNotices,
    publishNotice,
    markAsRead,
    markAllAsRead,
    clearReadState
  }
})
