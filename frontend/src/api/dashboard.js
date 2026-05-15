import request from '@/utils/request'

// ==================== 统计数据 ====================

// 获取工作台统计概览
export function getDashboardOverview() {
  return request({
    url: '/dashboard/overview',
    method: 'get'
  })
}

// 获取统计卡片数据
export function getStatisticsCards() {
  return request({
    url: '/dashboard/statistics/cards',
    method: 'get'
  })
}

// 获取科室项目分布
export function getDeptProjectDistribution() {
  return request({
    url: '/dashboard/statistics/dept-project',
    method: 'get'
  })
}

// 获取经费使用情况
export function getFundUsageStatistics() {
  return request({
    url: '/dashboard/statistics/fund-usage',
    method: 'get'
  })
}

// 获取项目趋势数据
export function getProjectTrend(params) {
  return request({
    url: '/dashboard/statistics/project-trend',
    method: 'get',
    params
  })
}

// 获取成果类型分布
export function getAchievementTypeDistribution() {
  return request({
    url: '/dashboard/statistics/achievement-type',
    method: 'get'
  })
}

// 获取项目状态统计
export function getProjectStatusStatistics() {
  return request({
    url: '/dashboard/statistics/project-status',
    method: 'get'
  })
}

// 获取科室详细数据
export function getDeptDetailData(params) {
  return request({
    url: '/dashboard/statistics/dept-detail',
    method: 'get',
    params
  })
}

// 导出统计报表
export function exportStatisticsReport(params) {
  return request({
    url: '/dashboard/statistics/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 待办事项 ====================

// 获取待办事项列表
export function getTodoList(params) {
  return request({
    url: '/dashboard/todo/list',
    method: 'get',
    params
  })
}

// 获取待办事项统计
export function getTodoStatistics() {
  return request({
    url: '/dashboard/todo/statistics',
    method: 'get'
  })
}

// 处理待办事项
export function processTodo(id, data) {
  return request({
    url: `/dashboard/todo/${id}/process`,
    method: 'post',
    data
  })
}

// 忽略待办事项
export function ignoreTodo(id) {
  return request({
    url: `/dashboard/todo/${id}/ignore`,
    method: 'post'
  })
}

// 批量完成待办事项
export function batchCompleteTodos(ids) {
  return request({
    url: '/dashboard/todo/batch-complete',
    method: 'post',
    data: { ids }
  })
}

// 获取待办事项详情
export function getTodoDetail(id) {
  return request({
    url: `/dashboard/todo/${id}`,
    method: 'get'
  })
}

// ==================== 通知公告 ====================

// 获取通知公告列表
export function getNoticeList(params) {
  return request({
    url: '/dashboard/notice/list',
    method: 'get',
    params
  })
}

// 获取通知公告统计
export function getNoticeStatistics() {
  return request({
    url: '/dashboard/notice/statistics',
    method: 'get'
  })
}

// 获取通知公告详情
export function getNoticeDetail(id) {
  return request({
    url: `/dashboard/notice/${id}`,
    method: 'get'
  })
}

// 发布通知公告
export function publishNotice(data) {
  return request({
    url: '/dashboard/notice/publish',
    method: 'post',
    data
  })
}

// 更新通知公告
export function updateNotice(id, data) {
  return request({
    url: `/dashboard/notice/${id}`,
    method: 'put',
    data
  })
}

// 删除通知公告
export function deleteNotice(id) {
  return request({
    url: `/dashboard/notice/${id}`,
    method: 'delete'
  })
}

// 标记通知为已读
export function markNoticeRead(id) {
  return request({
    url: `/dashboard/notice/${id}/read`,
    method: 'post'
  })
}

// 批量标记通知为已读
export function batchMarkNoticeRead(ids) {
  return request({
    url: '/dashboard/notice/batch-read',
    method: 'post',
    data: { ids }
  })
}

// 全部标记为已读
export function markAllNoticeRead() {
  return request({
    url: '/dashboard/notice/read-all',
    method: 'post'
  })
}

// ==================== 会议日程 ====================

// 获取会议列表
export function getMeetingList(params) {
  return request({
    url: '/dashboard/meeting/list',
    method: 'get',
    params
  })
}

// 获取会议统计
export function getMeetingStatistics() {
  return request({
    url: '/dashboard/meeting/statistics',
    method: 'get'
  })
}

// 获取指定日期的会议
export function getMeetingsByDate(date) {
  return request({
    url: '/dashboard/meeting/by-date',
    method: 'get',
    params: { date }
  })
}

// 获取会议详情
export function getMeetingDetail(id) {
  return request({
    url: `/dashboard/meeting/${id}`,
    method: 'get'
  })
}

// 创建会议
export function createMeeting(data) {
  return request({
    url: '/dashboard/meeting/create',
    method: 'post',
    data
  })
}

// 更新会议
export function updateMeeting(id, data) {
  return request({
    url: `/dashboard/meeting/${id}`,
    method: 'put',
    data
  })
}

// 删除会议
export function deleteMeeting(id) {
  return request({
    url: `/dashboard/meeting/${id}`,
    method: 'delete'
  })
}

// 取消会议
export function cancelMeeting(id) {
  return request({
    url: `/dashboard/meeting/${id}/cancel`,
    method: 'post'
  })
}

// ==================== 团队人员 ====================

// 获取团队成员列表
export function getTeamList(params) {
  return request({
    url: '/dashboard/team/list',
    method: 'get',
    params
  })
}

// 获取团队统计
export function getTeamStatistics() {
  return request({
    url: '/dashboard/team/statistics',
    method: 'get'
  })
}

// 获取成员详情
export function getTeamMemberDetail(id) {
  return request({
    url: `/dashboard/team/${id}`,
    method: 'get'
  })
}

// 添加团队成员
export function addTeamMember(data) {
  return request({
    url: '/dashboard/team/add',
    method: 'post',
    data
  })
}

// 更新团队成员
export function updateTeamMember(id, data) {
  return request({
    url: `/dashboard/team/${id}`,
    method: 'put',
    data
  })
}

// 删除团队成员
export function deleteTeamMember(id) {
  return request({
    url: `/dashboard/team/${id}`,
    method: 'delete'
  })
}

// ==================== 项目动态 ====================

// 获取项目动态列表
export function getProjectTimeline(params) {
  return request({
    url: '/dashboard/timeline/list',
    method: 'get',
    params
  })
}

// ==================== 快捷操作 ====================

// 获取快捷操作列表
export function getQuickActions() {
  return request({
    url: '/dashboard/quick-actions',
    method: 'get'
  })
}

// 获取最近使用记录
export function getRecentActions() {
  return request({
    url: '/dashboard/recent-actions',
    method: 'get'
  })
}

// 保存最近使用记录
export function saveRecentAction(actionId) {
  return request({
    url: '/dashboard/recent-actions',
    method: 'post',
    data: { actionId }
  })
}

// 清空最近使用记录
export function clearRecentActions() {
  return request({
    url: '/dashboard/recent-actions',
    method: 'delete'
  })
}

// 获取常用链接
export function getCommonLinks() {
  return request({
    url: '/dashboard/common-links',
    method: 'get'
  })
}

// 添加常用链接
export function addCommonLink(data) {
  return request({
    url: '/dashboard/common-links',
    method: 'post',
    data
  })
}

// 更新常用链接
export function updateCommonLink(id, data) {
  return request({
    url: `/dashboard/common-links/${id}`,
    method: 'put',
    data
  })
}

// 删除常用链接
export function deleteCommonLink(id) {
  return request({
    url: `/dashboard/common-links/${id}`,
    method: 'delete'
  })
}
