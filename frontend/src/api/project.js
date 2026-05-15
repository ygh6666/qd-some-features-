import request from '@/utils/request'

/**
 * 项目管理API
 */

// 获取项目列表
export function getProjectList(params) {
  return request({
    url: '/project/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取项目详情
export function getProjectDetail(id) {
  return request({
    url: `/project/${id}`,
    method: 'get'
  })
}

// 获取项目伦理门禁状态
export function getProjectGateStatus(id) {
  return request({
    url: `/project/${id}/gate-status`,
    method: 'get'
  })
}

// 创建项目申报
export function createProject(data) {
  return request({
    url: '/project/create',
    method: 'post',
    data
  })
}

// 更新项目信息
export function updateProject(id, data) {
  return request({
    url: `/project/${id}`,
    method: 'put',
    data
  })
}

// 删除项目
export function deleteProject(id) {
  return request({
    url: `/project/${id}`,
    method: 'delete'
  })
}

// 保存项目草稿
export function saveProjectDraft(data) {
  return request({
    url: '/project/draft',
    method: 'post',
    data
  })
}

// 删除项目草稿
export function deleteProjectDraft(id) {
  return request({
    url: `/project/draft/${id}`,
    method: 'delete'
  })
}

// 提交项目申报
export function submitProject(id) {
  return request({
    url: `/project/${id}/submit`,
    method: 'post'
  })
}

// 项目审核
export function reviewProject(id, data) {
  return request({
    url: `/project/${id}/review`,
    method: 'post',
    data
  })
}

// 获取项目审核记录
export function getProjectReviewHistory(id) {
  return request({
    url: `/project/${id}/review-history`,
    method: 'get'
  })
}

// 项目变更申请
export function createProjectChange(data) {
  return request({
    url: '/project/change/create',
    method: 'post',
    data
  })
}

// 获取项目变更列表
export function getProjectChangeList(projectId) {
  return request({
    url: `/project/${projectId}/changes`,
    method: 'get'
  })
}

// 获取项目变更详情
export function getProjectChangeDetail(id) {
  return request({
    url: `/project/change/${id}`,
    method: 'get'
  })
}

// 审核项目变更
export function reviewProjectChange(id, data) {
  return request({
    url: `/project/change/${id}/review`,
    method: 'post',
    data
  })
}

// 提交中期检查
export function submitMidtermCheck(data) {
  return request({
    url: '/project/midterm/create',
    method: 'post',
    data
  })
}

// 获取中期检查列表
export function getMidtermCheckList(projectId) {
  return request({
    url: `/project/${projectId}/midterm`,
    method: 'get'
  })
}

// 获取中期检查详情
export function getMidtermCheckDetail(id) {
  return request({
    url: `/project/midterm/${id}`,
    method: 'get'
  })
}

// 审核中期检查
export function reviewMidtermCheck(id, data) {
  return request({
    url: `/project/midterm/${id}/review`,
    method: 'post',
    data
  })
}

// 提交结题申请
export function submitProjectFinish(data) {
  return request({
    url: '/project/finish/create',
    method: 'post',
    data
  })
}

// 获取结题申请详情
export function getProjectFinishDetail(id) {
  return request({
    url: `/project/finish/${id}`,
    method: 'get'
  })
}

// 审核结题申请
export function reviewProjectFinish(id, data) {
  return request({
    url: `/project/finish/${id}/review`,
    method: 'post',
    data
  })
}

// 终止项目
export function terminateProject(id, data) {
  return request({
    url: `/project/${id}/terminate`,
    method: 'post',
    data
  })
}

// 获取项目进展报告列表
export function getProjectReportList(projectId) {
  return request({
    url: `/project/${projectId}/reports`,
    method: 'get'
  })
}

// 创建进展报告
export function createProjectReport(data) {
  return request({
    url: '/project/report/create',
    method: 'post',
    data
  })
}

// 获取进展报告详情
export function getProjectReportDetail(id) {
  return request({
    url: `/project/report/${id}`,
    method: 'get'
  })
}

// 更新进展报告
export function updateProjectReport(id, data) {
  return request({
    url: `/project/report/${id}`,
    method: 'put',
    data
  })
}

// 提交进展报告
export function submitProjectReport(id) {
  return request({
    url: `/project/report/${id}/submit`,
    method: 'post'
  })
}

// 获取进展报告审核列表
export function getProjectReportReviewList(params) {
  return request({
    url: '/project/report/review/list',
    method: 'get',
    params
  })
}

// 审核进展报告
export function reviewProjectReport(id, data) {
  return request({
    url: `/project/report/${id}/review`,
    method: 'post',
    data
  })
}

// 获取项目文档列表
export function getProjectDocuments(projectId) {
  return request({
    url: `/project/${projectId}/documents`,
    method: 'get'
  })
}

// 上传项目文档
export function uploadProjectDocument(data) {
  return request({
    url: '/project/document/upload',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除项目文档
export function deleteProjectDocument(id) {
  return request({
    url: `/project/document/${id}`,
    method: 'delete'
  })
}

// 下载项目文档
export function downloadProjectDocument(id) {
  return request({
    url: `/project/document/${id}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

// 获取项目统计数据
export function getProjectStatistics(params) {
  return request({
    url: '/project/statistics',
    method: 'get',
    params
  })
}

// 导出项目列表
export function exportProjectList(params) {
  return request({
    url: '/project/export',
    method: 'get',
    params
  })
}

// 获取项目类型字典
export function getProjectTypes() {
  return request({
    url: '/project/types',
    method: 'get'
  })
}

// 获取项目级别字典
export function getProjectLevels() {
  return request({
    url: '/project/levels',
    method: 'get'
  })
}

// 获取项目申报用户列表
export function listProjectUsers(params) {
  return request({
    url: '/project/user/list',
    method: 'get',
    params
  })
}

// 获取科室列表
export function getDepartmentList() {
  return request({
    url: '/project/departments',
    method: 'get'
  })
}

// 获取项目成员列表
export function getProjectMembers(projectId) {
  return request({
    url: `/project/${projectId}/members`,
    method: 'get'
  })
}

// 添加项目成员
export function addProjectMember(projectId, data) {
  return request({
    url: `/project/${projectId}/member`,
    method: 'post',
    data
  })
}

// 移除项目成员
export function removeProjectMember(projectId, memberId) {
  return request({
    url: `/project/${projectId}/member/${memberId}`,
    method: 'delete'
  })
}

// 获取项目时间线
export function getProjectTimeline(projectId) {
  return request({
    url: `/project/${projectId}/timeline`,
    method: 'get'
  })
}

// 获取待审核项目列表
export function getPendingReviewProjects(params) {
  return request({
    url: '/project/pending-review',
    method: 'get',
    params
  })
}

// 批量审核项目
export function batchReviewProjects(data) {
  return request({
    url: '/project/batch-review',
    method: 'post',
    data
  })
}

// 获取变更审批列表(全局)
export function getChangeApprovalList(params) {
  return request({
    url: '/project/change/list',
    method: 'get',
    params,
    silent: true
  })
}

// 获取中期检查列表(全局)
export function getMidtermCheckListAll(params) {
  return request({
    url: '/project/midterm/list',
    method: 'get',
    params
  })
}

// 获取结题验收列表(全局)
export function getFinishAcceptanceList(params) {
  return request({
    url: '/project/finish/list',
    method: 'get',
    params
  })
}

// 获取项目归档列表
export function getProjectArchiveList(params) {
  return request({
    url: '/project/archive/list',
    method: 'get',
    params
  })
}

// 归档项目
export function archiveProject(id) {
  return request({
    url: `/project/${id}/archive`,
    method: 'post'
  })
}

// 批量归档项目
export function batchArchiveProjects(ids) {
  return request({
    url: '/project/batch-archive',
    method: 'post',
    data: { ids }
  })
}

// 下载项目归档文件
export function downloadProjectArchive(id) {
  return request({
    url: `/project/${id}/archive/download`,
    method: 'get',
    responseType: 'blob'
  })
}

// 获取项目进度监控列表
export function getProgressMonitorList(params, options = {}) {
  return request({
    url: '/project/progress/list',
    method: 'get',
    params,
    ...options
  })
}

// 获取项目进度统计
export function getProgressStats() {
  return request({
    url: '/project/progress/stats',
    method: 'get'
  })
}

// 发送催办通知
export function sendRemindNotice(id) {
  return request({
    url: `/project/${id}/remind`,
    method: 'post'
  })
}

// 获取项目审核列表(全局)
export function getProjectReviewList(params) {
  return request({
    url: '/project/review/list',
    method: 'get',
    params
  })
}

// 获取项目流程引擎节点
export function getProjectProcessEngineNodes(params, options = {}) {
  return request({
    url: '/project/process-engine/nodes',
    method: 'get',
    params,
    ...options
  })
}

// 获取项目流程引擎任务列表
export function getProjectProcessEngineTasks(params, options = {}) {
  return request({
    url: '/project/process-engine/tasks',
    method: 'get',
    params,
    ...options
  })
}

// 导出进度监控Excel
export function exportProgressMonitor(params = {}) {
  return request({
    url: '/project/progress/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 导出项目归档Excel
export function exportProjectArchiveList(params = {}) {
  return request({
    url: '/project/archive/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
