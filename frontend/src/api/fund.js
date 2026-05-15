import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { getProjectGateStatus } from './project'
import {
  buildBudgetGateBlockMessage,
  buildFundGateBlockMessage,
  isBudgetGateOpen,
  isFundGateOpen
} from '@/utils/ethicsGate'

/**
 * 经费管理API
 */

const buildGateBlockedError = (message) => {
  const error = new Error(message)
  error.isGateBlocked = true
  return error
}

const assertFundGateByProjectId = async (projectId, actionLabel) => {
  const parsedProjectId = Number(projectId)
  if (!parsedProjectId) {
    return
  }

  const gateResponse = await getProjectGateStatus(parsedProjectId)
  const gateData = gateResponse?.data || {}
  if (isFundGateOpen(gateData)) {
    return
  }

  const message = buildFundGateBlockMessage(gateData, actionLabel)
  ElMessage.error(message)
  throw buildGateBlockedError(message)
}

const assertBudgetGateByProjectId = async (projectId, actionLabel) => {
  const parsedProjectId = Number(projectId)
  if (!parsedProjectId) {
    return
  }

  const gateResponse = await getProjectGateStatus(parsedProjectId)
  const gateData = gateResponse?.data || {}
  if (isBudgetGateOpen(gateData)) {
    return
  }

  const message = buildBudgetGateBlockMessage(gateData, actionLabel)
  ElMessage.error(message)
  throw buildGateBlockedError(message)
}

const assertBudgetGateById = async (budgetId, actionLabel) => {
  const budgetResponse = await getBudgetDetail(budgetId)
  await assertBudgetGateByProjectId(budgetResponse?.data?.projectId, actionLabel)
}

const assertReimbursementGateById = async (reimbursementId, actionLabel) => {
  const reimbursementResponse = await getReimbursementDetail(reimbursementId)
  await assertFundGateByProjectId(reimbursementResponse?.data?.projectId, actionLabel)
}

// ==================== 经费概览 ====================

// 获取经费概览统计
export function getFundOverview(params) {
  return request({
    url: '/fund/overview',
    method: 'get',
    params,
    silent: true
  })
}

// 获取经费趋势数据
export function getFundTrend(params) {
  return request({
    url: '/fund/trend',
    method: 'get',
    params,
    silent: true
  })
}

// 获取各科室经费分布
export function getFundByDepartment(params) {
  return request({
    url: '/fund/by-department',
    method: 'get',
    params,
    silent: true
  })
}

// 获取各项目类型经费分布
export function getFundByProjectType(params) {
  return request({
    url: '/fund/by-project-type',
    method: 'get',
    params,
    silent: true
  })
}

// ==================== 预算管理 ====================

// 获取预算列表
export function getBudgetList(params) {
  return request({
    url: '/fund/budget/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取预算审核列表
export function getBudgetReviewList(params) {
  return request({
    url: '/fund/budget/review/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取预算详情
export function getBudgetDetail(id) {
  return request({
    url: `/fund/budget/${id}`,
    method: 'get',
    silent: true
  })
}

// 获取预算审核详情
export function getBudgetReviewDetail(id) {
  return request({
    url: `/fund/budget/review/${id}`,
    method: 'get',
    silent: true
  })
}

// 创建预算
export function createBudget(data) {
  return assertBudgetGateByProjectId(data?.projectId, '新建预算').then(() => request({
    url: '/fund/budget/create',
    method: 'post',
    data
  }))
}

// 更新预算
export function updateBudget(id, data) {
  if (data?.projectId) {
    return assertBudgetGateByProjectId(data.projectId, '更新预算').then(() => request({
      url: `/fund/budget/${id}`,
      method: 'put',
      data
    }))
  }
  return assertBudgetGateById(id, '更新预算').then(() => request({
    url: `/fund/budget/${id}`,
    method: 'put',
    data
  }))
}

// 删除预算
export function deleteBudget(id) {
  return request({
    url: `/fund/budget/${id}`,
    method: 'delete'
  })
}

// 提交预算审核
export function submitBudget(id) {
  return assertBudgetGateById(id, '提交预算').then(() => request({
    url: `/fund/budget/${id}/submit`,
    method: 'post'
  }))
}

// 审核预算
export function reviewBudget(id, data) {
  return assertBudgetGateById(id, '审批预算').then(() => request({
    url: `/fund/budget/${id}/review`,
    method: 'post',
    data
  }))
}

// 提交预算审核
export function submitBudgetReview(id, data) {
  return assertBudgetGateById(id, '审批预算').then(() => request({
    url: `/fund/budget/review/${id}`,
    method: 'post',
    data
  }))
}

// 获取预算明细
export function getBudgetItems(budgetId) {
  return request({
    url: `/fund/budget/${budgetId}/items`,
    method: 'get'
  })
}

// 预算调整申请
export function applyBudgetAdjustment(data) {
  return request({
    url: '/fund/budget/adjustment',
    method: 'post',
    data
  })
}

// 获取预算调整记录
export function getBudgetAdjustmentHistory(budgetId) {
  return request({
    url: `/fund/budget/${budgetId}/adjustments`,
    method: 'get'
  })
}

// ==================== 到账登记 ====================

// 获取到账记录列表
export function getArrivalList(params) {
  return request({
    url: '/fund/arrival/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取到账记录详情
export function getArrivalDetail(id) {
  return request({
    url: `/fund/arrival/${id}`,
    method: 'get',
    silent: true
  })
}

// 创建到账登记
export function createArrival(data) {
  return request({
    url: '/fund/arrival/create',
    method: 'post',
    data
  })
}

// 更新到账记录
export function updateArrival(id, data) {
  return request({
    url: `/fund/arrival/${id}`,
    method: 'put',
    data
  })
}

// 删除到账记录
export function deleteArrival(id) {
  return request({
    url: `/fund/arrival/${id}`,
    method: 'delete'
  })
}

// 确认到账
export function confirmArrival(id, data) {
  return request({
    url: `/fund/arrival/${id}/confirm`,
    method: 'post',
    data
  })
}

// 获取项目到账记录
export function getProjectArrivals(projectId) {
  return request({
    url: `/fund/arrival/project/${projectId}`,
    method: 'get'
  })
}

// ==================== 报销管理 ====================

// 获取报销申请列表
export function getReimbursementList(params) {
  return request({
    url: '/fund/reimbursement/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取报销申请详情
export function getReimbursementDetail(id) {
  return request({
    url: `/fund/reimbursement/${id}`,
    method: 'get',
    silent: true
  })
}

// 创建报销申请
export function createReimbursement(data) {
  return assertFundGateByProjectId(data?.projectId, '提交报销').then(() => request({
    url: '/fund/reimbursement/create',
    method: 'post',
    data
  }))
}

// 更新报销申请
export function updateReimbursement(id, data) {
  if (data?.projectId) {
    return assertFundGateByProjectId(data.projectId, '更新报销').then(() => request({
      url: `/fund/reimbursement/${id}`,
      method: 'put',
      data
    }))
  }
  return assertReimbursementGateById(id, '更新报销').then(() => request({
    url: `/fund/reimbursement/${id}`,
    method: 'put',
    data
  }))
}

// 删除报销申请
export function deleteReimbursement(id) {
  return request({
    url: `/fund/reimbursement/${id}`,
    method: 'delete'
  })
}

// 提交报销申请
export function submitReimbursement(id) {
  return assertReimbursementGateById(id, '提交报销').then(() => request({
    url: `/fund/reimbursement/${id}/submit`,
    method: 'post'
  }))
}

// 审核报销申请
export function reviewReimbursement(id, data) {
  return assertReimbursementGateById(id, '审批报销').then(() => request({
    url: `/fund/reimbursement/${id}/review`,
    method: 'post',
    data
  }))
}

// 获取待审批报销列表
export function getPendingReimbursements(params) {
  return request({
    url: '/fund/reimbursement/pending',
    method: 'get',
    params
  })
}

// 批量审批报销
export function batchReviewReimbursements(data) {
  return request({
    url: '/fund/reimbursement/batch-review',
    method: 'post',
    data
  })
}

// 获取报销明细
export function getReimbursementItems(reimbursementId) {
  return request({
    url: `/fund/reimbursement/${reimbursementId}/items`,
    method: 'get'
  })
}

// 上传报销附件
export function uploadReimbursementAttachment(data) {
  return request({
    url: '/fund/reimbursement/attachment/upload',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除报销附件
export function deleteReimbursementAttachment(id) {
  return request({
    url: `/fund/reimbursement/attachment/${id}`,
    method: 'delete'
  })
}

// ==================== 预警管理 ====================

// 获取预警列表
export function getWarningList(params) {
  return request({
    url: '/fund/warning/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取预警详情
export function getWarningDetail(id) {
  return request({
    url: `/fund/warning/${id}`,
    method: 'get',
    silent: true
  })
}

// 处理预警
export function handleWarning(id, data) {
  return request({
    url: `/fund/warning/${id}/handle`,
    method: 'post',
    data
  })
}

// 忽略预警
export function ignoreWarning(id, data) {
  return request({
    url: `/fund/warning/${id}/ignore`,
    method: 'post',
    data
  })
}

// 获取预警规则列表
export function getWarningRules() {
  return request({
    url: '/fund/warning/rules',
    method: 'get',
    silent: true
  })
}

// 更新预警规则
export function updateWarningRule(id, data) {
  return request({
    url: `/fund/warning/rule/${id}`,
    method: 'put',
    data
  })
}

// 获取预警统计
export function getWarningStatistics(params) {
  return request({
    url: '/fund/warning/statistics',
    method: 'get',
    params,
    silent: true
  })
}

// ==================== 经费统计 ====================

// 获取经费统计数据
export function getFundStatistics(params) {
  return request({
    url: '/fund/statistics',
    method: 'get',
    params,
    silent: true
  })
}

// 获取科室经费统计
export function getDepartmentFundStatistics(params) {
  return request({
    url: '/fund/statistics/department',
    method: 'get',
    params,
    silent: true
  })
}

// 获取人员经费统计
export function getPersonFundStatistics(params) {
  return request({
    url: '/fund/statistics/person',
    method: 'get',
    params,
    silent: true
  })
}

// 获取项目经费统计
export function getProjectFundStatistics(params) {
  return request({
    url: '/fund/statistics/project',
    method: 'get',
    params,
    silent: true
  })
}

// 获取年度经费统计
export function getYearlyFundStatistics(params) {
  return request({
    url: '/fund/statistics/yearly',
    method: 'get',
    params,
    silent: true
  })
}

// 导出经费报表
export function exportFundReport(params) {
  return request({
    url: '/fund/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出预算Excel
export function exportBudgetExcel(params) {
  return request({
    url: '/fund/budget/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出报销数据
export function exportReimbursement(params) {
  return request({
    url: '/fund/reimbursement/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 支出类别 ====================

// 获取支出类别列表
export function getExpenseCategories() {
  return request({
    url: '/fund/expense-categories',
    method: 'get'
  })
}

// 获取经费来源列表
export function getFundSources() {
  return request({
    url: '/fund/sources',
    method: 'get'
  })
}

// 鑾峰彇鍚勯」鐩骇鍒粡璐瑰垎甯?
export function getFundByProjectLevel(params) {
  return request({
    url: '/fund/by-project-level',
    method: 'get',
    params,
    silent: true
  })
}
