import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getProjectList,
  getProjectDetail,
  createProject,
  updateProject,
  deleteProject,
  submitProject,
  getProjectStatistics,
  reviewProject,
  getPendingReviewProjects
} from '@/api/project'

export const useProjectStore = defineStore('project', () => {
  // 状态
  const projectList = ref([])
  const currentProject = ref(null)
  const pagination = ref({
    page: 1,
    pageSize: 12,
    total: 0
  })
  const filters = ref({
    keyword: '',
    status: '',
    department: '',
    type: ''
  })
  const statistics = ref({
    total: 0,
    applying: 0,
    processing: 0,
    midterm: 0,
    finishing: 0,
    completed: 0,
    terminated: 0
  })
  const loading = ref(false)

  // 计算属性
  const hasProjects = computed(() => projectList.value.length > 0)

  const projectsByStatus = computed(() => {
    return (status) => {
      return projectList.value.filter(p => p.status === status)
    }
  })

  const projectsByDepartment = computed(() => {
    return (department) => {
      return projectList.value.filter(p => p.department === department)
    }
  })

  // 方法

  /**
   * 获取项目列表
   */
  const fetchProjectList = async (params = {}) => {
    loading.value = true
    try {
      const queryParams = {
        page: pagination.value.page,
        pageSize: pagination.value.pageSize,
        ...filters.value,
        ...params
      }

      const response = await getProjectList(queryParams)

      if (response.code === 200) {
        projectList.value = response.data.list || []
        pagination.value.total = response.data.total || 0
        pagination.value.page = response.data.page || 1
        pagination.value.pageSize = response.data.pageSize || 12
      }

      return response
    } catch (error) {
      console.error('获取项目列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取项目详情
   */
  const fetchProjectDetail = async (id) => {
    loading.value = true
    try {
      const response = await getProjectDetail(id)

      if (response.code === 200) {
        currentProject.value = response.data
      }

      return response
    } catch (error) {
      console.error('获取项目详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建项目
   */
  const addProject = async (data) => {
    loading.value = true
    try {
      const response = await createProject(data)

      if (response.code === 200) {
        // 刷新列表
        await fetchProjectList()
      }

      return response
    } catch (error) {
      console.error('创建项目失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新项目
   */
  const modifyProject = async (id, data) => {
    loading.value = true
    try {
      const response = await updateProject(id, data)

      if (response.code === 200) {
        // 更新当前项目
        if (currentProject.value && currentProject.value.id === id) {
          currentProject.value = { ...currentProject.value, ...data }
        }

        // 更新列表中的项目
        const index = projectList.value.findIndex(p => p.id === id)
        if (index !== -1) {
          projectList.value[index] = { ...projectList.value[index], ...data }
        }
      }

      return response
    } catch (error) {
      console.error('更新项目失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 删除项目
   */
  const removeProject = async (id) => {
    loading.value = true
    try {
      const response = await deleteProject(id)

      if (response.code === 200) {
        // 从列表中移除
        const index = projectList.value.findIndex(p => p.id === id)
        if (index !== -1) {
          projectList.value.splice(index, 1)
        }

        // 更新总数
        pagination.value.total -= 1
      }

      return response
    } catch (error) {
      console.error('删除项目失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 提交项目申报
   */
  const submitProjectApply = async (id) => {
    loading.value = true
    try {
      const response = await submitProject(id)

      if (response.code === 200) {
        // 更新项目状态
        const index = projectList.value.findIndex(p => p.id === id)
        if (index !== -1) {
          projectList.value[index].status = 'pending'
        }

        if (currentProject.value && currentProject.value.id === id) {
          currentProject.value.status = 'pending'
        }
      }

      return response
    } catch (error) {
      console.error('提交项目失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取项目统计数据
   */
  const fetchStatistics = async (params = {}) => {
    try {
      const response = await getProjectStatistics(params)

      if (response.code === 200) {
        statistics.value = response.data
      }

      return response
    } catch (error) {
      console.error('获取统计数据失败:', error)
      throw error
    }
  }

  /**
   * 设置过滤条件
   */
  const setFilters = (newFilters) => {
    filters.value = { ...filters.value, ...newFilters }
  }

  /**
   * 重置过滤条件
   */
  const resetFilters = () => {
    filters.value = {
      keyword: '',
      status: '',
      department: '',
      type: ''
    }
  }

  /**
   * 设置分页
   */
  const setPagination = (page, pageSize) => {
    pagination.value.page = page
    if (pageSize) {
      pagination.value.pageSize = pageSize
    }
  }

  /**
   * 设置当前项目
   */
  const setCurrentProject = (project) => {
    currentProject.value = project
  }

  /**
   * 清空当前项目
   */
  const clearCurrentProject = () => {
    currentProject.value = null
  }

  /**
   * 清空项目列表
   */
  const clearProjectList = () => {
    projectList.value = []
    pagination.value = {
      page: 1,
      pageSize: 12,
      total: 0
    }
  }

  /**
   * 根据ID查找项目
   */
  const findProjectById = (id) => {
    return projectList.value.find(p => p.id === id)
  }

  /**
   * 更新项目状态
   */
  const updateProjectStatus = (id, status) => {
    const index = projectList.value.findIndex(p => p.id === id)
    if (index !== -1) {
      projectList.value[index].status = status
    }

    if (currentProject.value && currentProject.value.id === id) {
      currentProject.value.status = status
    }
  }

  /**
   * 审核项目
   */
  const reviewProjectAction = async (id, data) => {
    loading.value = true
    try {
      const response = await reviewProject(id, data)
      if (response.code === 200) {
        // 同步更新列表中的项目状态
        const statusMap = {
          approved: 'processing',
          rejected: 'rejected',
          revise: 'revise'
        }
        updateProjectStatus(id, statusMap[data.result] || data.result)
        // 刷新统计数据
        await fetchStatistics()
      }
      return response
    } catch (error) {
      console.error('审核项目失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取待审核项目列表
   */
  const fetchPendingReviewList = async (params = {}) => {
    loading.value = true
    try {
      const response = await getPendingReviewProjects(params)
      if (response.code === 200) {
        return response.data
      }
      return []
    } catch (error) {
      console.error('获取待审核列表失败:', error)
      return []
    } finally {
      loading.value = false
    }
  }

  /**
   * 归档项目
   */
  const archiveProject = async (id) => {
    loading.value = true
    try {
      const response = await updateProject(id, { status: 'archived', archiveDate: new Date().toISOString().split('T')[0] })
      if (response.code === 200) {
        updateProjectStatus(id, 'archived')
        await fetchStatistics()
      }
      return response
    } catch (error) {
      console.error('归档项目失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 通知其他模块数据已变更（用于跨模块同步）
   */
  const notifyDataChanged = () => {
    // 触发重新获取统计数据
    fetchStatistics()
    // 触发重新获取项目列表
    fetchProjectList()
  }

  return {
    // 状态
    projectList,
    currentProject,
    pagination,
    filters,
    statistics,
    loading,

    // 计算属性
    hasProjects,
    projectsByStatus,
    projectsByDepartment,

    // 方法
    fetchProjectList,
    fetchProjectDetail,
    addProject,
    modifyProject,
    removeProject,
    submitProjectApply,
    fetchStatistics,
    setFilters,
    resetFilters,
    setPagination,
    setCurrentProject,
    clearCurrentProject,
    clearProjectList,
    findProjectById,
    updateProjectStatus,
    reviewProjectAction,
    fetchPendingReviewList,
    archiveProject,
    notifyDataChanged
  }
})
