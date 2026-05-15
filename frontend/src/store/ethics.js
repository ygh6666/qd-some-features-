import { defineStore } from 'pinia'
import {
  getApplicationList,
  getApplicationDetail,
  submitEthicsApplication,
  saveDraft,
  updateApplication,
  deleteApplication,
  getPrecheckList,
  submitPrecheck,
  getAssignList,
  assignReviewTask,
  getReviewerWorkload,
  getMyReviewTasks,
  submitReview,
  getDecisionList,
  getDecisionDetail,
  makeDecision,
  getCertificateList,
  getCertificateDetail,
  generateCertificate,
  revokeCertificate,
  getCommitteeMembers,
  addMember,
  updateMember,
  deleteMember,
  getArchiveList,
  getArchiveDetail,
  archiveProject,
  getEthicsStats,
  getCommitteeStats,
  getCertificateStats,
  getArchiveStats
} from '@/api/ethics'

export const useEthicsStore = defineStore('ethics', {
  state: () => ({
    // 申请列表
    applicationList: [],
    applicationTotal: 0,
    currentApplication: null,

    // 预审列表
    precheckList: [],
    precheckTotal: 0,

    // 分配列表
    assignList: [],
    assignTotal: 0,
    reviewerWorkload: [],

    // 审查任务
    myReviewTasks: [],
    reviewTasksTotal: 0,
    currentReviewTask: null,

    // 决议列表
    decisionList: [],
    decisionTotal: 0,
    currentDecision: null,

    // 批件列表
    certificateList: [],
    certificateTotal: 0,
    currentCertificate: null,

    // 委员会成员
    committeeMembers: [],
    membersTotal: 0,
    currentMember: null,

    // 档案列表
    archiveList: [],
    archiveTotal: 0,
    currentArchive: null,

    // 统计数据
    stats: {
      applications: {},
      decisions: {},
      certificates: {},
      archives: {},
      committee: {}
    },

    // 加载状态
    loading: {
      applications: false,
      precheck: false,
      assign: false,
      review: false,
      decision: false,
      certificate: false,
      committee: false,
      archive: false
    }
  }),

  getters: {
    // 获取待审申请数量
    pendingApplicationsCount: (state) => {
      return state.applicationList.filter(app => app.status === 'pending').length
    },

    // 获取待预审数量
    pendingPrecheckCount: (state) => {
      return state.precheckList.filter(item => item.status === 'pending').length
    },

    // 获取待分配数量
    pendingAssignCount: (state) => {
      return state.assignList.filter(item => item.assignStatus === 'pending').length
    },

    // 获取我的待审任务数量
    myPendingTasksCount: (state) => {
      return state.myReviewTasks.filter(task => task.status === 'pending').length
    },

    // 获取待决议数量
    pendingDecisionCount: (state) => {
      return state.decisionList.filter(item => item.status === 'pending').length
    },

    // 获取有效批件数量
    validCertificatesCount: (state) => {
      return state.certificateList.filter(cert => cert.status === 'valid').length
    },

    // 获取在任委员数量
    activeMembersCount: (state) => {
      return state.committeeMembers.filter(member => member.status === 'active').length
    }
  },

  actions: {
    // ==================== 申请管理 ====================

    /**
     * 获取申请列表
     */
    async fetchApplicationList(params) {
      this.loading.applications = true
      try {
        const res = await getApplicationList(params)
        // 兼容不同的响应格式
        if (res.data) {
          this.applicationList = res.data.list || []
          this.applicationTotal = res.data.total || 0
        } else if (res.list) {
          this.applicationList = res.list || []
          this.applicationTotal = res.total || 0
        } else {
          this.applicationList = []
          this.applicationTotal = 0
        }
        return res
      } catch (error) {
        console.error('获取申请列表失败:', error)
        this.applicationList = []
        this.applicationTotal = 0
        throw error
      } finally {
        this.loading.applications = false
      }
    },

    /**
     * 获取申请详情
     */
    async fetchApplicationDetail(id) {
      try {
        const res = await getApplicationDetail(id)
        this.currentApplication = res.data
        return res
      } catch (error) {
        console.error('获取申请详情失败:', error)
        throw error
      }
    },

    /**
     * 提交申请
     */
    async submitApplication(data) {
      try {
        const res = await submitEthicsApplication(data)
        return res
      } catch (error) {
        console.error('提交申请失败:', error)
        throw error
      }
    },

    /**
     * 保存草稿
     */
    async saveApplicationDraft(data) {
      try {
        const res = await saveDraft(data)
        return res
      } catch (error) {
        console.error('保存草稿失败:', error)
        throw error
      }
    },

    /**
     * 更新申请
     */
    async updateApplication(id, data) {
      try {
        const res = await updateApplication(id, data)
        return res
      } catch (error) {
        console.error('更新申请失败:', error)
        throw error
      }
    },

    /**
     * 删除申请
     */
    async deleteApplication(id) {
      try {
        const res = await deleteApplication(id)
        // 从列表中移除
        this.applicationList = this.applicationList.filter(app => app.id !== id)
        this.applicationTotal--
        return res
      } catch (error) {
        console.error('删除申请失败:', error)
        throw error
      }
    },

    // ==================== 预审管理 ====================

    /**
     * 获取预审列表
     */
    async fetchPrecheckList(params) {
      this.loading.precheck = true
      try {
        const res = await getPrecheckList(params)
        this.precheckList = res.data.list || []
        this.precheckTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取预审列表失败:', error)
        throw error
      } finally {
        this.loading.precheck = false
      }
    },

    /**
     * 提交预审结果
     */
    async submitPrecheckResult(id, data) {
      try {
        const res = await submitPrecheck(id, data)
        return res
      } catch (error) {
        console.error('提交预审结果失败:', error)
        throw error
      }
    },

    // ==================== 任务分配 ====================

    /**
     * 获取待分配列表
     */
    async fetchAssignList(params) {
      this.loading.assign = true
      try {
        const res = await getAssignList(params)
        this.assignList = res.data.list || []
        this.assignTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取待分配列表失败:', error)
        throw error
      } finally {
        this.loading.assign = false
      }
    },

    /**
     * 分配审查任务
     */
    async assignTask(id, data) {
      try {
        const res = await assignReviewTask(id, data)
        return res
      } catch (error) {
        console.error('分配任务失败:', error)
        throw error
      }
    },

    /**
     * 获取委员工作量
     */
    async fetchReviewerWorkload() {
      try {
        const res = await getReviewerWorkload()
        this.reviewerWorkload = res.data || []
        return res
      } catch (error) {
        console.error('获取委员工作量失败:', error)
        throw error
      }
    },

    // ==================== 伦理评审 ====================

    /**
     * 获取我的审查任务
     */
    async fetchMyReviewTasks(params) {
      this.loading.review = true
      try {
        const res = await getMyReviewTasks(params)
        this.myReviewTasks = res.data.list || []
        this.reviewTasksTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取审查任务失败:', error)
        throw error
      } finally {
        this.loading.review = false
      }
    },

    /**
     * 提交审查意见
     */
    async submitReviewOpinion(id, data) {
      try {
        const res = await submitReview(id, data)
        return res
      } catch (error) {
        console.error('提交审查意见失败:', error)
        throw error
      }
    },

    // ==================== 审查决议 ====================

    /**
     * 获取决议列表
     */
    async fetchDecisionList(params) {
      this.loading.decision = true
      try {
        const res = await getDecisionList(params)
        this.decisionList = res.data.list || []
        this.decisionTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取决议列表失败:', error)
        throw error
      } finally {
        this.loading.decision = false
      }
    },

    /**
     * 获取决议详情
     */
    async fetchDecisionDetail(id) {
      try {
        const res = await getDecisionDetail(id)
        this.currentDecision = res.data
        return res
      } catch (error) {
        console.error('获取决议详情失败:', error)
        throw error
      }
    },

    /**
     * 做出决议
     */
    async makeDecision(id, data) {
      try {
        const res = await makeDecision(id, data)
        return res
      } catch (error) {
        console.error('做出决议失败:', error)
        throw error
      }
    },

    // ==================== 伦理批件 ====================

    /**
     * 获取批件列表
     */
    async fetchCertificateList(params) {
      this.loading.certificate = true
      try {
        const res = await getCertificateList(params)
        this.certificateList = res.data.list || []
        this.certificateTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取批件列表失败:', error)
        throw error
      } finally {
        this.loading.certificate = false
      }
    },

    /**
     * 获取批件详情
     */
    async fetchCertificateDetail(id) {
      try {
        const res = await getCertificateDetail(id)
        this.currentCertificate = res.data
        return res
      } catch (error) {
        console.error('获取批件详情失败:', error)
        throw error
      }
    },

    /**
     * 生成批件
     */
    async generateCertificate(id, data) {
      try {
        const res = await generateCertificate(id, data)
        return res
      } catch (error) {
        console.error('生成批件失败:', error)
        throw error
      }
    },

    /**
     * 撤销批件
     */
    async revokeCertificate(id, data) {
      try {
        const res = await revokeCertificate(id, data)
        return res
      } catch (error) {
        console.error('撤销批件失败:', error)
        throw error
      }
    },

    // ==================== 委员会管理 ====================

    /**
     * 获取委员列表
     */
    async fetchCommitteeMembers(params) {
      this.loading.committee = true
      try {
        const res = await getCommitteeMembers(params)
        this.committeeMembers = res.data.list || []
        this.membersTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取委员列表失败:', error)
        throw error
      } finally {
        this.loading.committee = false
      }
    },

    /**
     * 新增委员
     */
    async addCommitteeMember(data) {
      try {
        const res = await addMember(data)
        return res
      } catch (error) {
        console.error('新增委员失败:', error)
        throw error
      }
    },

    /**
     * 更新委员
     */
    async updateCommitteeMember(id, data) {
      try {
        const res = await updateMember(id, data)
        return res
      } catch (error) {
        console.error('更新委员失败:', error)
        throw error
      }
    },

    /**
     * 删除委员
     */
    async deleteCommitteeMember(id) {
      try {
        const res = await deleteMember(id)
        // 从列表中移除
        this.committeeMembers = this.committeeMembers.filter(member => member.id !== id)
        this.membersTotal--
        return res
      } catch (error) {
        console.error('删除委员失败:', error)
        throw error
      }
    },

    // ==================== 档案管理 ====================

    /**
     * 获取档案列表
     */
    async fetchArchiveList(params) {
      this.loading.archive = true
      try {
        const res = await getArchiveList(params)
        this.archiveList = res.data.list || []
        this.archiveTotal = res.data.total || 0
        return res
      } catch (error) {
        console.error('获取档案列表失败:', error)
        throw error
      } finally {
        this.loading.archive = false
      }
    },

    /**
     * 获取档案详情
     */
    async fetchArchiveDetail(id) {
      try {
        const res = await getArchiveDetail(id)
        this.currentArchive = res.data
        return res
      } catch (error) {
        console.error('获取档案详情失败:', error)
        throw error
      }
    },

    /**
     * 归档项目
     */
    async archiveProject(id, data) {
      try {
        const res = await archiveProject(id, data)
        return res
      } catch (error) {
        console.error('归档项目失败:', error)
        throw error
      }
    },

    // ==================== 统计数据 ====================

    /**
     * 获取统计数据
     */
    async fetchStats() {
      try {
        const [ethicsStats, committeeStats, certificateStats, archiveStats] = await Promise.all([
          getEthicsStats(),
          getCommitteeStats(),
          getCertificateStats(),
          getArchiveStats()
        ])

        this.stats.applications = ethicsStats.data || {}
        this.stats.committee = committeeStats.data || {}
        this.stats.certificates = certificateStats.data || {}
        this.stats.archives = archiveStats.data || {}

        return {
          applications: ethicsStats.data,
          committee: committeeStats.data,
          certificates: certificateStats.data,
          archives: archiveStats.data
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
        throw error
      }
    },

    /**
     * 清空当前数据
     */
    clearCurrent() {
      this.currentApplication = null
      this.currentReviewTask = null
      this.currentDecision = null
      this.currentCertificate = null
      this.currentMember = null
      this.currentArchive = null
    },

    /**
     * 重置状态
     */
    resetState() {
      this.$reset()
    }
  }
})
