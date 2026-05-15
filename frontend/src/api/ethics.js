import request from '@/utils/request'

// ==================== 伦理审查申请相关 ====================

/**
 * 提交伦理审查申请
 * @param {Object} data 申请数据
 */
export function submitEthicsApplication(data) {
  return request({
    url: '/ethics/applications',
    method: 'post',
    data
  })
}

/**
 * 保存伦理审查申请草稿
 * @param {Object} data 申请数据
 */
export function saveDraft(data) {
  return request({
    url: '/ethics/applications/draft',
    method: 'post',
    data
  })
}

/**
 * 获取伦理审查申请列表
 * @param {Object} params 查询参数
 */
export function getApplicationList(params, options = {}) {
  return request({
    url: '/ethics/applications',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 获取伦理审查申请详情
 * @param {String} id 申请ID
 */
export function getApplicationDetail(id) {
  return request({
    url: `/ethics/applications/${id}`,
    method: 'get'
  })
}

/**
 * 更新伦理审查申请
 * @param {String} id 申请ID
 * @param {Object} data 更新数据
 */
export function updateApplication(id, data) {
  return request({
    url: `/ethics/applications/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除伦理审查申请
 * @param {String} id 申请ID
 */
export function deleteApplication(id) {
  return request({
    url: `/ethics/applications/${id}`,
    method: 'delete'
  })
}

/**
 * 上传申请材料
 * @param {FormData} formData 文件数据
 */
export function uploadApplicationFile(formData) {
  return request({
    url: '/ethics/applications/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// ==================== 形式预审相关 ====================

/**
 * 获取待预审申请列表
 * @param {Object} params 查询参数
 */
export function getPrecheckList(params, options = {}) {
  return request({
    url: '/ethics/precheck/list',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 提交预审结果
 * @param {String} id 申请ID
 * @param {Object} data 预审数据
 */
export function submitPrecheck(id, data) {
  return request({
    url: `/ethics/precheck/${id}`,
    method: 'post',
    data
  })
}

/**
 * 获取预审历史记录
 * @param {String} id 申请ID
 */
export function getPrecheckHistory(id) {
  return request({
    url: `/ethics/precheck/${id}/history`,
    method: 'get'
  })
}

// ==================== 任务分配相关 ====================

/**
 * 获取待分配任务列表
 * @param {Object} params 查询参数
 */
export function getAssignList(params, options = {}) {
  return request({
    url: '/ethics/assign/list',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 分配审查任务
 * @param {String} id 申请ID
 * @param {Object} data 分配数据
 */
export function assignReviewTask(id, data) {
  return request({
    url: `/ethics/assign/${id}`,
    method: 'post',
    data
  })
}

/**
 * 批量分配审查任务
 * @param {Object} data 批量分配数据
 */
export function batchAssignTasks(data) {
  return request({
    url: '/ethics/assign/batch',
    method: 'post',
    data
  })
}

/**
 * 获取委员工作量统计
 */
export function getReviewerWorkload() {
  return request({
    url: '/ethics/assign/workload',
    method: 'get'
  })
}

// ==================== 伦理评审相关 ====================

/**
 * 获取我的审查任务列表
 * @param {Object} params 查询参数
 */
export function getMyReviewTasks(params, options = {}) {
  return request({
    url: '/ethics/review/my-tasks',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 获取审查任务详情
 * @param {String} id 任务ID
 */
export function getReviewTaskDetail(id) {
  return request({
    url: `/ethics/review/tasks/${id}`,
    method: 'get'
  })
}

/**
 * 保存审查意见草稿
 * @param {String} id 任务ID
 * @param {Object} data 审查数据
 */
export function saveReviewDraft(id, data) {
  return request({
    url: `/ethics/review/tasks/${id}/draft`,
    method: 'post',
    data
  })
}

/**
 * 提交审查意见
 * @param {String} id 任务ID
 * @param {Object} data 审查数据
 */
export function submitReview(id, data) {
  return request({
    url: `/ethics/review/tasks/${id}/submit`,
    method: 'post',
    data
  })
}

/**
 * 下载审查材料
 * @param {String} id 任务ID
 */
export function downloadReviewMaterials(id) {
  return request({
    url: `/ethics/review/tasks/${id}/materials`,
    method: 'get',
    responseType: 'blob'
  })
}

// ==================== 审查决议相关 ====================

/**
 * 获取决议列表
 * @param {Object} params 查询参数
 */
export function getDecisionList(params, options = {}) {
  return request({
    url: '/ethics/decisions',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 获取决议详情
 * @param {String} id 决议ID
 */
export function getDecisionDetail(id) {
  return request({
    url: `/ethics/decisions/${id}`,
    method: 'get'
  })
}

/**
 * 做出审查决议
 * @param {String} id 申请ID
 * @param {Object} data 决议数据
 */
export function makeDecision(id, data) {
  return request({
    url: `/ethics/decisions/${id}`,
    method: 'post',
    data
  })
}

/**
 * 获取审查意见汇总
 * @param {String} id 申请ID
 */
export function getReviewOpinionsSummary(id) {
  return request({
    url: `/ethics/decisions/${id}/opinions`,
    method: 'get'
  })
}

/**
 * 获取决议统计数据
 */
export function getDecisionStats() {
  return request({
    url: '/ethics/decisions/stats',
    method: 'get'
  })
}

// ==================== 伦理批件相关 ====================

/**
 * 获取批件列表
 * @param {Object} params 查询参数
 */
export function getCertificateList(params) {
  return request({
    url: '/ethics/certificates',
    method: 'get',
    params
  })
}

/**
 * 获取批件详情
 * @param {String} id 批件ID
 */
export function getCertificateDetail(id) {
  return request({
    url: `/ethics/certificates/${id}`,
    method: 'get'
  })
}

/**
 * 生成伦理批件
 * @param {String} id 决议ID
 * @param {Object} data 批件数据
 */
export function generateCertificate(id, data) {
  return request({
    url: `/ethics/certificates/generate/${id}`,
    method: 'post',
    data
  })
}

/**
 * 下载批件
 * @param {String} id 批件ID
 */
export function downloadCertificate(id) {
  return request({
    url: `/ethics/certificates/${id}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 打印批件
 * @param {String} id 批件ID
 */
export function printCertificate(id) {
  return request({
    url: `/ethics/certificates/${id}/print`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 撤销批件
 * @param {String} id 批件ID
 * @param {Object} data 撤销原因
 */
export function revokeCertificate(id, data) {
  return request({
    url: `/ethics/certificates/${id}/revoke`,
    method: 'post',
    data
  })
}

/**
 * 批量导出批件
 * @param {Array} ids 批件ID列表
 */
export function batchExportCertificates(ids) {
  return request({
    url: '/ethics/certificates/batch-export',
    method: 'post',
    data: { ids },
    responseType: 'blob'
  })
}

/**
 * 获取批件统计数据
 */
export function getCertificateStats() {
  return request({
    url: '/ethics/certificates/stats',
    method: 'get'
  })
}

// ==================== 伦理委员会管理相关 ====================

/**
 * 获取委员列表（从系统用户中获取伦理委员会角色用户）
 * @param {Object} params 查询参数
 */
export function getCommitteeMembers(params) {
  return request({
    url: '/ethics/committee/members',
    method: 'get',
    params
  })
}

/**
 * 获取委员详情
 * @param {String} id 用户ID
 */
export function getMemberDetail(id) {
  return request({
    url: `/ethics/committee/members/${id}`,
    method: 'get'
  })
}

/**
 * 变更委员职务（更新ethicsSubRole）
 * @param {String} id 用户ID
 * @param {Object} data { ethicsSubRole, reason }
 */
export function changeMemberRole(id, data) {
  return request({
    url: `/ethics/committee/members/${id}/role`,
    method: 'put',
    data
  })
}

/**
 * 新增委员
 * @param {Object} data 委员数据
 */
export function addMember(data) {
  return request({
    url: '/ethics/committee/members',
    method: 'post',
    data
  })
}

/**
 * 删除委员
 * @param {String} id 用户ID
 */
export function deleteMember(id) {
  return request({
    url: `/ethics/committee/members/${id}`,
    method: 'delete'
  })
}

/**
 * 更新委员基本信息
 * @param {String} id 用户ID
 * @param {Object} data 更新数据
 */
export function updateMember(id, data) {
  return request({
    url: `/ethics/committee/members/${id}`,
    method: 'put',
    data
  })
}

/**
 * 导出委员名单
 */
export function exportMemberList() {
  return request({
    url: '/ethics/committee/members/export',
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 获取委员会统计数据
 */
export function getCommitteeStats() {
  return request({
    url: '/ethics/committee/stats',
    method: 'get'
  })
}

// ==================== 审查档案相关 ====================

/**
 * 获取档案列表
 * @param {Object} params 查询参数
 */
export function getArchiveList(params) {
  return request({
    url: '/ethics/archives',
    method: 'get',
    params
  })
}

/**
 * 获取档案详情
 * @param {String} id 档案ID
 */
export function getArchiveDetail(id) {
  return request({
    url: `/ethics/archives/${id}`,
    method: 'get'
  })
}

/**
 * 归档项目
 * @param {String} id 项目ID
 * @param {Object} data 归档数据
 */
export function archiveProject(id, data) {
  return request({
    url: `/ethics/archives/${id}`,
    method: 'post',
    data
  })
}

/**
 * 下载档案材料
 * @param {String} id 档案ID
 */
export function downloadArchive(id) {
  return request({
    url: `/ethics/archives/${id}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 批量导出档案
 * @param {Array} ids 档案ID列表
 */
export function batchExportArchives(ids) {
  return request({
    url: '/ethics/archives/batch-export',
    method: 'post',
    data: { ids },
    responseType: 'blob'
  })
}

/**
 * 获取档案统计数据
 */
export function getArchiveStats() {
  return request({
    url: '/ethics/archives/stats',
    method: 'get'
  })
}

// ==================== 统计分析相关 ====================

/**
 * 获取伦理审查统计数据
 * @param {Object} params 查询参数
 */
export function getEthicsStats(params) {
  return request({
    url: '/ethics/stats',
    method: 'get',
    params
  })
}

/**
 * 获取审查趋势数据
 * @param {Object} params 查询参数
 */
export function getReviewTrend(params) {
  return request({
    url: '/ethics/stats/trend',
    method: 'get',
    params
  })
}

/**
 * 获取审查类型分布
 */
export function getReviewTypeDistribution() {
  return request({
    url: '/ethics/stats/type-distribution',
    method: 'get'
  })
}

/**
 * 获取审查结果分布
 */
export function getReviewResultDistribution() {
  return request({
    url: '/ethics/stats/result-distribution',
    method: 'get'
  })
}

/**
 * 获取科室审查统计
 */
export function getDepartmentStats() {
  return request({
    url: '/ethics/stats/department',
    method: 'get'
  })
}
