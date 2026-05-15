export const FUND_ALLOWED_PROJECT_STATUS = new Set(['processing', 'midterm', 'finishing'])
const REVIEW_PENDING_PROJECT_STATUS = new Set(['applying', 'pending', 'reviewing', 'ethics_pending', 'suspended'])
const EXECUTION_BLOCKED_PROJECT_STATUS = new Set([
  'applying',
  'pending',
  'reviewing',
  'ethics_pending',
  'suspended',
  'completed',
  'terminated',
  'archived'
])
const BUDGET_ALLOWED_PROJECT_STATUS = new Set([
  'pending',
  'reviewing',
  'ethics_pending',
  'suspended',
  'processing',
  'midterm',
  'finishing'
])

const GATE_STATUS_TEXT_MAP = {
  none: '无需伦理门禁',
  pending: '待伦理放行',
  passed: '已放行',
  blocked: '已阻断'
}

const GATE_STATUS_TAG_MAP = {
  none: 'info',
  pending: 'warning',
  passed: 'success',
  blocked: 'danger'
}

const GATE_REASON_TEXT_MAP = {
  ETHICS_NOT_SUBMITTED: '未提交伦理审查申请',
  ETHICS_NOT_APPROVED: '伦理审查尚未通过',
  ETHICS_REJECTED: '伦理审查已驳回',
  CERT_REVOKED: '伦理批件已撤销',
  CERT_EXPIRED: '伦理批件已过期'
}

const PROJECT_STATUS_TEXT_MAP = {
  draft: '草稿',
  applying: '待科室主任初审',
  pending: '待科研管理人员审核',
  ethics_pending: '待伦理放行',
  processing: '进行中',
  midterm: '中期检查',
  finishing: '结题中',
  completed: '已完成',
  archived: '已归档',
  suspended: '已冻结',
  terminated: '已终止',
  rejected: '已驳回',
  revise: '待修改'
}


export const normalizeStatusLabel = (statusLabel) => {
  const value = String(statusLabel || '').trim()
  if (!value) {
    return ''
  }
  if (/^[??]+$/.test(value)) {
    return ''
  }
  return value
}

export const getProjectStatusDisplayText = (status, statusLabel) => {
  const normalizedLabel = normalizeStatusLabel(statusLabel)
  if (normalizedLabel) {
    return normalizedLabel
  }
  const fallback = normalizeStatusLabel(getProjectStatusText(status))
  if (fallback) {
    return fallback
  }
  return normalizeStatusLabel(status) || '-'
}

export const normalizeEthicsGateStatus = (status, needsEthics = false) => {
  if (!needsEthics) {
    return 'none'
  }
  const normalized = String(status || '')
    .trim()
    .toLowerCase()
  if (!normalized || normalized === 'none') {
    return 'pending'
  }
  if (normalized === 'approved' || normalized === 'pass' || normalized === 'valid') {
    return 'passed'
  }
  if (['reject', 'rejected', 'revoked', 'expired'].includes(normalized)) {
    return 'blocked'
  }
  if (['waiting', 'wait'].includes(normalized)) {
    return 'pending'
  }
  return normalized
}

export const getEthicsGateStatusText = (status, needsEthics = false) => {
  const normalized = normalizeEthicsGateStatus(status, needsEthics)
  return GATE_STATUS_TEXT_MAP[normalized] || normalized || '-'
}

export const getEthicsGateStatusTag = (status, needsEthics = false) => {
  const normalized = normalizeEthicsGateStatus(status, needsEthics)
  return GATE_STATUS_TAG_MAP[normalized] || 'info'
}

export const getEthicsGateReasonText = (reasonCode) => {
  if (!reasonCode) {
    return ''
  }
  return GATE_REASON_TEXT_MAP[reasonCode] || reasonCode
}

export const getProjectStatusText = (status) => {
  const normalized = String(status || '')
    .trim()
    .toLowerCase()
  return PROJECT_STATUS_TEXT_MAP[normalized] || status || '-'
}

export const isProjectReviewPending = (status) => {
  const normalized = String(status || '')
    .trim()
    .toLowerCase()
  return REVIEW_PENDING_PROJECT_STATUS.has(normalized)
}

export const isProjectExecutionBlocked = (status) => {
  const normalized = String(status || '')
    .trim()
    .toLowerCase()
  return EXECUTION_BLOCKED_PROJECT_STATUS.has(normalized)
}

export const isFundGateOpen = (gateData = {}) => {
  const reviewGatePassed = typeof gateData.reviewGatePassed === 'boolean'
    ? gateData.reviewGatePassed
    : true
  const canSubmitFund = typeof gateData.canSubmitFund === 'boolean'
    ? gateData.canSubmitFund
    : reviewGatePassed

  const projectStatus = String(gateData.projectStatus || '')
    .trim()
    .toLowerCase()
  const projectStatusPassed = projectStatus ? FUND_ALLOWED_PROJECT_STATUS.has(projectStatus) : true

  return canSubmitFund && projectStatusPassed
}

export const isBudgetGateOpen = (gateData = {}) => {
  const projectStatus = String(gateData.projectStatus || '')
    .trim()
    .toLowerCase()
  return projectStatus ? BUDGET_ALLOWED_PROJECT_STATUS.has(projectStatus) : true
}

export const buildFundGateBlockMessage = (gateData = {}, actionLabel = '执行该操作') => {
  const projectName = gateData.projectName || ''
  const needsEthics = Boolean(gateData.needsEthics)
  const gateStatus = normalizeEthicsGateStatus(gateData.ethicsGateStatus, needsEthics)
  const gateStatusText = getEthicsGateStatusText(gateStatus, needsEthics)
  const reviewGatePassed = typeof gateData.reviewGatePassed === 'boolean'
    ? gateData.reviewGatePassed
    : true
  const reasonCode = gateData.ethicsGateReason || ''
  const reasonText = getEthicsGateReasonText(reasonCode)
  const projectStatus = String(gateData.projectStatus || '')
    .trim()
    .toLowerCase()
  const projectStatusText = getProjectStatusDisplayText(projectStatus, gateData.statusLabel)
  const prefix = projectName ? `项目“${projectName}”` : '当前项目'

  if (projectStatus && !FUND_ALLOWED_PROJECT_STATUS.has(projectStatus)) {
    return `${prefix}当前状态为“${projectStatusText}”，不允许${actionLabel}。`
  }

  if (!reviewGatePassed) {
    return `${prefix}项目评审门禁未通过，暂不允许${actionLabel}。`
  }

  if (needsEthics && gateStatus !== 'passed') {
    if (reasonText) {
      return `${prefix}伦理门禁未通过（${gateStatusText}）：${reasonText}，暂不允许${actionLabel}。`
    }
    return `${prefix}伦理门禁未通过（${gateStatusText}），暂不允许${actionLabel}。`
  }

  return `${prefix}当前不满足经费门禁条件，暂不允许${actionLabel}。`
}

export const buildBudgetGateBlockMessage = (gateData = {}, actionLabel = '执行该操作') => {
  const projectName = gateData.projectName || ''
  const projectStatus = String(gateData.projectStatus || '')
    .trim()
    .toLowerCase()
  const projectStatusText = getProjectStatusDisplayText(projectStatus, gateData.statusLabel)
  const prefix = projectName ? `项目“${projectName}”` : '当前项目'

  if (projectStatus && !BUDGET_ALLOWED_PROJECT_STATUS.has(projectStatus)) {
    return `${prefix}当前状态为“${projectStatusText}”，不允许${actionLabel}。`
  }

  return `${prefix}当前不满足预算门禁条件，暂不允许${actionLabel}。`
}
