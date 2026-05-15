import { defineStore } from 'pinia'
import {
  getAchievementList,
  getAchievementDetail,
  createAchievement,
  updateAchievement,
  deleteAchievement,
  submitAchievement,
  reviewAchievement,
  getAchievementStatistics,
  getAchievementByType,
  getAchievementByDepartment,
  getPendingAchievementList,
  getArchivedAchievementList
} from '@/api/achievement'

export const useAchievementStore = defineStore('achievement', {
  state: () => ({
    // 成果列表
    achievementList: [],
    // 当前成果详情
    currentAchievement: null,
    // 分页信息
    pagination: {
      page: 1,
      pageSize: 10,
      total: 0
    },
    // 筛选条件
    filters: {
      type: '', // paper/patent/book/award/transformation
      status: '', // draft/pending/approved/rejected/archived
      keyword: '',
      department: '',
      researcher: '',
      startDate: '',
      endDate: ''
    },
    // 统计数据
    statistics: {
      total: 0,
      papers: 0,
      patents: 0,
      books: 0,
      awards: 0,
      transformations: 0,
      pending: 0,
      approved: 0,
      archived: 0
    },
    // 按类型统计
    typeStatistics: [],
    // 按科室统计
    departmentStatistics: [],
    // 待审核列表
    pendingList: [],
    // 已归档列表
    archivedList: [],
    // 加载状态
    loading: false,
    // 错误信息
    error: null
  }),

  getters: {
    // 是否有成果
    hasAchievements: (state) => state.achievementList.length > 0,

    // 按状态筛选成果
    achievementsByStatus: (state) => (status) => {
      if (!status) return state.achievementList
      return state.achievementList.filter(item => item.status === status)
    },

    // 按类型筛选成果
    achievementsByType: (state) => (type) => {
      if (!type) return state.achievementList
      return state.achievementList.filter(item => item.type === type)
    },

    // 按科室筛选成果
    achievementsByDepartment: (state) => (department) => {
      if (!department) return state.achievementList
      return state.achievementList.filter(item => item.department === department)
    },

    // 待审核数量
    pendingCount: (state) => state.statistics.pending || 0,

    // 已归档数量
    archivedCount: (state) => state.statistics.archived || 0,

    // 论文数量
    paperCount: (state) => state.statistics.papers || 0,

    // 专利数量
    patentCount: (state) => state.statistics.patents || 0,

    // 著作数量
    bookCount: (state) => state.statistics.books || 0,

    // 获奖数量
    awardCount: (state) => state.statistics.awards || 0,

    // 成果转化数量
    transformationCount: (state) => state.statistics.transformations || 0,

    // 总数量
    totalCount: (state) => state.statistics.total || 0
  },

  actions: {
    // 获取成果列表
    async fetchAchievementList(params = {}) {
      this.loading = true
      this.error = null
      try {
        const queryParams = {
          ...this.filters,
          ...params,
          page: this.pagination.page,
          pageSize: this.pagination.pageSize
        }
        const response = await getAchievementList(queryParams)
        this.achievementList = response.data.list || []
        this.pagination.total = response.data.total || 0
        return response
      } catch (error) {
        this.error = error.message || '获取成果列表失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取成果详情
    async fetchAchievementDetail(id) {
      this.loading = true
      this.error = null
      try {
        const response = await getAchievementDetail(id)
        this.currentAchievement = response.data
        return response
      } catch (error) {
        this.error = error.message || '获取成果详情失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 创建成果
    async addAchievement(data) {
      this.loading = true
      this.error = null
      try {
        const response = await createAchievement(data)
        // 刷新列表
        await this.fetchAchievementList()
        return response
      } catch (error) {
        this.error = error.message || '创建成果失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 更新成果
    async modifyAchievement(id, data) {
      this.loading = true
      this.error = null
      try {
        const response = await updateAchievement(id, data)
        // 更新当前成果
        if (this.currentAchievement && this.currentAchievement.id === id) {
          this.currentAchievement = { ...this.currentAchievement, ...data }
        }
        // 更新列表中的成果
        const index = this.achievementList.findIndex(item => item.id === id)
        if (index !== -1) {
          this.achievementList[index] = { ...this.achievementList[index], ...data }
        }
        return response
      } catch (error) {
        this.error = error.message || '更新成果失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 删除成果
    async removeAchievement(id) {
      this.loading = true
      this.error = null
      try {
        const response = await deleteAchievement(id)
        // 从列表中移除
        this.achievementList = this.achievementList.filter(item => item.id !== id)
        // 更新总数
        this.pagination.total -= 1
        return response
      } catch (error) {
        this.error = error.message || '删除成果失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 提交成果
    async submitAchievementForReview(id) {
      this.loading = true
      this.error = null
      try {
        const response = await submitAchievement(id)
        // 更新状态
        const index = this.achievementList.findIndex(item => item.id === id)
        if (index !== -1) {
          this.achievementList[index].status = 'pending'
        }
        if (this.currentAchievement && this.currentAchievement.id === id) {
          this.currentAchievement.status = 'pending'
        }
        return response
      } catch (error) {
        this.error = error.message || '提交成果失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 审核成果
    async reviewAchievementItem(id, data) {
      this.loading = true
      this.error = null
      try {
        const response = await reviewAchievement(id, data)
        // 更新状态
        const index = this.achievementList.findIndex(item => item.id === id)
        if (index !== -1) {
          this.achievementList[index].status = data.status
        }
        if (this.currentAchievement && this.currentAchievement.id === id) {
          this.currentAchievement.status = data.status
        }
        // 刷新待审核列表
        await this.fetchPendingList()
        return response
      } catch (error) {
        this.error = error.message || '审核成果失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取统计数据
    async fetchStatistics() {
      this.loading = true
      this.error = null
      try {
        const response = await getAchievementStatistics()
        this.statistics = response.data
        return response
      } catch (error) {
        this.error = error.message || '获取统计数据失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取按类型统计
    async fetchTypeStatistics() {
      this.loading = true
      this.error = null
      try {
        const response = await getAchievementByType()
        this.typeStatistics = response.data
        return response
      } catch (error) {
        this.error = error.message || '获取类型统计失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取按科室统计
    async fetchDepartmentStatistics() {
      this.loading = true
      this.error = null
      try {
        const response = await getAchievementByDepartment()
        this.departmentStatistics = response.data
        return response
      } catch (error) {
        this.error = error.message || '获取科室统计失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取待审核列表
    async fetchPendingList(params = {}) {
      this.loading = true
      this.error = null
      try {
        const response = await getPendingAchievementList(params)
        this.pendingList = response.data.list || []
        return response
      } catch (error) {
        this.error = error.message || '获取待审核列表失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 获取已归档列表
    async fetchArchivedList(params = {}) {
      this.loading = true
      this.error = null
      try {
        const response = await getArchivedAchievementList(params)
        this.archivedList = response.data.list || []
        return response
      } catch (error) {
        this.error = error.message || '获取已归档列表失败'
        throw error
      } finally {
        this.loading = false
      }
    },

    // 设置筛选条件
    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
    },

    // 重置筛选条件
    resetFilters() {
      this.filters = {
        type: '',
        status: '',
        keyword: '',
        department: '',
        researcher: '',
        startDate: '',
        endDate: ''
      }
    },

    // 设置分页
    setPagination(pagination) {
      this.pagination = { ...this.pagination, ...pagination }
    },

    // 重置分页
    resetPagination() {
      this.pagination = {
        page: 1,
        pageSize: 10,
        total: 0
      }
    },

    // 清空当前成果
    clearCurrentAchievement() {
      this.currentAchievement = null
    },

    // 清空错误
    clearError() {
      this.error = null
    }
  }
})
