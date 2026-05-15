import request from '@/utils/request'

// ==================== 成果列表 ====================

/**
 * 获取成果列表
 * @param {Object} params - 查询参数
 * @param {string} params.type - 成果类型：paper/patent/book/award/transformation
 * @param {string} params.status - 状态：draft/pending/approved/rejected/archived
 * @param {string} params.keyword - 关键词搜索
 * @param {string} params.department - 科室
 * @param {string} params.researcher - 研究人员
 * @param {string} params.startDate - 开始日期
 * @param {string} params.endDate - 结束日期
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页数量
 */
export function getAchievementList(params, options = {}) {
  return request({
    url: '/achievement/list',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 获取成果详情
 * @param {string} id - 成果ID
 */
export function getAchievementDetail(id) {
  return request({
    url: `/achievement/${id}`,
    method: 'get'
  })
}

/**
 * 创建成果
 * @param {Object} data - 成果数据
 */
export function createAchievement(data) {
  return request({
    url: '/achievement/create',
    method: 'post',
    data
  })
}

/**
 * 更新成果
 * @param {string} id - 成果ID
 * @param {Object} data - 成果数据
 */
export function updateAchievement(id, data) {
  return request({
    url: `/achievement/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除成果
 * @param {string} id - 成果ID
 */
export function deleteAchievement(id) {
  return request({
    url: `/achievement/${id}`,
    method: 'delete'
  })
}

/**
 * 提交成果（提交审核）
 * @param {string} id - 成果ID
 */
export function submitAchievement(id) {
  return request({
    url: `/achievement/${id}/submit`,
    method: 'post'
  })
}

/**
 * 批量删除成果
 * @param {Array} ids - 成果ID数组
 */
export function batchDeleteAchievement(ids) {
  return request({
    url: '/achievement/batch-delete',
    method: 'post',
    data: { ids }
  })
}

/**
 * 导出成果列表
 * @param {Object} params - 查询参数
 */
export function exportAchievementList(params) {
  return request({
    url: '/achievement/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 论文相关 ====================

/**
 * 获取论文列表
 * @param {Object} params - 查询参数
 */
export function getPaperList(params) {
  return request({
    url: '/achievement/paper/list',
    method: 'get',
    params
  })
}

/**
 * 创建论文
 * @param {Object} data - 论文数据
 */
export function createPaper(data) {
  return request({
    url: '/achievement/paper/create',
    method: 'post',
    data
  })
}

/**
 * 更新论文
 * @param {string} id - 论文ID
 * @param {Object} data - 论文数据
 */
export function updatePaper(id, data) {
  return request({
    url: `/achievement/paper/${id}`,
    method: 'put',
    data
  })
}

// ==================== 专利相关 ====================

/**
 * 获取专利列表
 * @param {Object} params - 查询参数
 */
export function getPatentList(params) {
  return request({
    url: '/achievement/patent/list',
    method: 'get',
    params
  })
}

/**
 * 创建专利
 * @param {Object} data - 专利数据
 */
export function createPatent(data) {
  return request({
    url: '/achievement/patent/create',
    method: 'post',
    data
  })
}

/**
 * 更新专利
 * @param {string} id - 专利ID
 * @param {Object} data - 专利数据
 */
export function updatePatent(id, data) {
  return request({
    url: `/achievement/patent/${id}`,
    method: 'put',
    data
  })
}

// ==================== 著作相关 ====================

/**
 * 获取著作列表
 * @param {Object} params - 查询参数
 */
export function getBookList(params) {
  return request({
    url: '/achievement/book/list',
    method: 'get',
    params
  })
}

/**
 * 创建著作
 * @param {Object} data - 著作数据
 */
export function createBook(data) {
  return request({
    url: '/achievement/book/create',
    method: 'post',
    data
  })
}

/**
 * 更新著作
 * @param {string} id - 著作ID
 * @param {Object} data - 著作数据
 */
export function updateBook(id, data) {
  return request({
    url: `/achievement/book/${id}`,
    method: 'put',
    data
  })
}

// ==================== 获奖相关 ====================

/**
 * 获取获奖列表
 * @param {Object} params - 查询参数
 */
export function getAwardList(params) {
  return request({
    url: '/achievement/award/list',
    method: 'get',
    params
  })
}

/**
 * 创建获奖
 * @param {Object} data - 获奖数据
 */
export function createAward(data) {
  return request({
    url: '/achievement/award/create',
    method: 'post',
    data
  })
}

/**
 * 更新获奖
 * @param {string} id - 获奖ID
 * @param {Object} data - 获奖数据
 */
export function updateAward(id, data) {
  return request({
    url: `/achievement/award/${id}`,
    method: 'put',
    data
  })
}

// ==================== 成果转化相关 ====================

/**
 * 获取成果转化列表
 * @param {Object} params - 查询参数
 */
export function getTransformationList(params) {
  return request({
    url: '/achievement/transformation/list',
    method: 'get',
    params
  })
}

/**
 * 创建成果转化
 * @param {Object} data - 成果转化数据
 */
export function createTransformation(data) {
  return request({
    url: '/achievement/transformation/create',
    method: 'post',
    data
  })
}

/**
 * 更新成果转化
 * @param {string} id - 成果转化ID
 * @param {Object} data - 成果转化数据
 */
export function updateTransformation(id, data) {
  return request({
    url: `/achievement/transformation/${id}`,
    method: 'put',
    data
  })
}

// ==================== 审核相关 ====================

/**
 * 获取待审核成果列表
 * @param {Object} params - 查询参数
 */
export function getPendingAchievementList(params, options = {}) {
  return request({
    url: '/achievement/pending/list',
    method: 'get',
    params,
    ...options
  })
}

/**
 * 审核成果
 * @param {string} id - 成果ID
 * @param {Object} data - 审核数据
 * @param {string} data.status - 审核结果：approved/rejected
 * @param {string} data.comment - 审核意见
 */
export function reviewAchievement(id, data) {
  return request({
    url: `/achievement/${id}/review`,
    method: 'post',
    data
  })
}

/**
 * 获取审核历史
 * @param {string} id - 成果ID
 */
export function getAchievementReviewHistory(id) {
  return request({
    url: `/achievement/${id}/review-history`,
    method: 'get'
  })
}

/**
 * 批量审核成果
 * @param {Object} data - 审核数据
 * @param {Array} data.ids - 成果ID数组
 * @param {string} data.status - 审核结果
 * @param {string} data.comment - 审核意见
 */
export function batchReviewAchievement(data) {
  return request({
    url: '/achievement/batch-review',
    method: 'post',
    data
  })
}

// ==================== 归档相关 ====================

/**
 * 获取已归档成果列表
 * @param {Object} params - 查询参数
 */
export function getArchivedAchievementList(params) {
  return request({
    url: '/achievement/archived/list',
    method: 'get',
    params
  })
}

/**
 * 归档成果
 * @param {string} id - 成果ID
 */
export function archiveAchievement(id) {
  return request({
    url: `/achievement/${id}/archive`,
    method: 'post'
  })
}

/**
 * 批量归档成果
 * @param {Array} ids - 成果ID数组
 */
export function batchArchiveAchievement(ids) {
  return request({
    url: '/achievement/batch-archive',
    method: 'post',
    data: { ids }
  })
}

/**
 * 导出已归档成果Excel
 * @param {Object} params - 查询参数
 */
export function exportArchivedAchievementList(params = {}) {
  return request({
    url: '/achievement/archived/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// ==================== 统计相关 ====================

/**
 * 获取成果统计概览
 */
export function getAchievementStatistics() {
  return request({
    url: '/achievement/statistics/overview',
    method: 'get'
  })
}

/**
 * 按类型统计成果
 */
export function getAchievementByType() {
  return request({
    url: '/achievement/statistics/by-type',
    method: 'get'
  })
}

/**
 * 按科室统计成果
 */
export function getAchievementByDepartment() {
  return request({
    url: '/achievement/statistics/by-department',
    method: 'get'
  })
}

/**
 * 按人员统计成果
 * @param {Object} params - 查询参数
 */
export function getAchievementByResearcher(params) {
  return request({
    url: '/achievement/statistics/by-researcher',
    method: 'get',
    params
  })
}

/**
 * 按年度统计成果
 * @param {Object} params - 查询参数
 */
export function getAchievementByYear(params) {
  return request({
    url: '/achievement/statistics/by-year',
    method: 'get',
    params
  })
}

/**
 * 获取成果趋势
 * @param {Object} params - 查询参数
 */
export function getAchievementTrend(params) {
  return request({
    url: '/achievement/statistics/trend',
    method: 'get',
    params
  })
}

// ==================== 附件相关 ====================

/**
 * 上传成果附件
 * @param {string} id - 成果ID
 * @param {FormData} formData - 文件数据
 */
export function uploadAchievementAttachment(id, formData) {
  return request({
    url: `/achievement/${id}/attachment`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 删除成果附件
 * @param {string} id - 成果ID
 * @param {string} attachmentId - 附件ID
 */
export function deleteAchievementAttachment(id, attachmentId) {
  return request({
    url: `/achievement/${id}/attachment/${attachmentId}`,
    method: 'delete'
  })
}

/**
 * 下载成果附件
 * @param {string} id - 成果ID
 * @param {string} attachmentId - 附件ID
 */
export function downloadAchievementAttachment(id, attachmentId) {
  return request({
    url: `/achievement/${id}/attachment/${attachmentId}/download`,
    method: 'get',
    responseType: 'blob'
  })
}

// ==================== 关联项目 ====================

/**
 * 获取成果关联的项目列表
 * @param {string} id - 成果ID
 */
export function getAchievementProjects(id) {
  return request({
    url: `/achievement/${id}/projects`,
    method: 'get'
  })
}

/**
 * 关联项目到成果
 * @param {string} id - 成果ID
 * @param {Array} projectIds - 项目ID数组
 */
export function linkAchievementProjects(id, projectIds) {
  return request({
    url: `/achievement/${id}/projects`,
    method: 'post',
    data: { projectIds }
  })
}

/**
 * 取消关联项目
 * @param {string} id - 成果ID
 * @param {string} projectId - 项目ID
 */
export function unlinkAchievementProject(id, projectId) {
  return request({
    url: `/achievement/${id}/projects/${projectId}`,
    method: 'delete'
  })
}
