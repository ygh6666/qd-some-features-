import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import {
  getFundOverview,
  getFundTrend,
  getBudgetList,
  getBudgetDetail,
  createBudget,
  updateBudget,
  deleteBudget,
  getArrivalList,
  getArrivalDetail,
  createArrival,
  getReimbursementList,
  getReimbursementDetail,
  createReimbursement,
  submitReimbursement,
  reviewReimbursement,
  getWarningList,
  handleWarning,
  getFundStatistics
} from '@/api/fund'

export const useFundStore = defineStore('fund', () => {
  // ==================== 状态 ====================

  // 经费概览
  const overview = ref({
    totalBudget: 0,
    totalArrival: 0,
    totalExpense: 0,
    totalBalance: 0,
    budgetUsageRate: 0,
    projectCount: 0,
    warningCount: 0
  })

  // 预算列表
  const budgetList = ref([])
  const currentBudget = ref(null)
  const budgetPagination = ref({
    page: 1,
    pageSize: 10,
    total: 0
  })

  // 到账记录
  const arrivalList = ref([])
  const currentArrival = ref(null)
  const arrivalPagination = ref({
    page: 1,
    pageSize: 10,
    total: 0
  })

  // 报销记录
  const reimbursementList = ref([])
  const currentReimbursement = ref(null)
  const reimbursementPagination = ref({
    page: 1,
    pageSize: 10,
    total: 0
  })

  // 预警列表
  const warningList = ref([])
  const warningPagination = ref({
    page: 1,
    pageSize: 10,
    total: 0
  })

  // 统计数据
  const statistics = ref({
    byDepartment: [],
    byProjectType: [],
    byYear: [],
    trend: []
  })

  // 筛选条件
  const filters = ref({
    keyword: '',
    projectId: '',
    department: '',
    status: '',
    dateRange: []
  })

  // 加载状态
  const loading = ref(false)

  // ==================== 计算属性 ====================

  const hasBudgets = computed(() => budgetList.value.length > 0)
  const hasArrivals = computed(() => arrivalList.value.length > 0)
  const hasReimbursements = computed(() => reimbursementList.value.length > 0)
  const hasWarnings = computed(() => warningList.value.length > 0)

  // 未处理预警数量
  const unhandledWarningCount = computed(() => {
    return warningList.value.filter(w => w.status === 'pending').length
  })

  // 预算使用率
  const budgetUsageRate = computed(() => {
    if (overview.value.totalBudget === 0) return 0
    return ((overview.value.totalExpense / overview.value.totalBudget) * 100).toFixed(2)
  })

  // ==================== 方法 ====================

  /**
   * 获取经费概览
   */
  const fetchOverview = async (params = {}) => {
    loading.value = true
    try {
      const response = await getFundOverview(params)
      if (response.code === 200) {
        overview.value = response.data
      }
      return response
    } catch (error) {
      console.error('获取经费概览失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取经费趋势
   */
  const fetchTrend = async (params = {}) => {
    try {
      const response = await getFundTrend(params)
      if (response.code === 200) {
        statistics.value.trend = response.data
      }
      return response
    } catch (error) {
      console.error('获取经费趋势失败:', error)
      throw error
    }
  }

  // ==================== 预算管理 ====================

  /**
   * 获取预算列表
   */
  const fetchBudgetList = async (params = {}) => {
    loading.value = true
    try {
      const queryParams = {
        page: budgetPagination.value.page,
        pageSize: budgetPagination.value.pageSize,
        ...filters.value,
        ...params
      }
      const response = await getBudgetList(queryParams)
      if (response.code === 200) {
        budgetList.value = response.data.list || []
        budgetPagination.value.total = response.data.total || 0
      }
      return response
    } catch (error) {
      console.error('获取预算列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取预算详情
   */
  const fetchBudgetDetail = async (id) => {
    loading.value = true
    try {
      const response = await getBudgetDetail(id)
      if (response.code === 200) {
        currentBudget.value = response.data
      }
      return response
    } catch (error) {
      console.error('获取预算详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建预算
   */
  const addBudget = async (data) => {
    loading.value = true
    try {
      const response = await createBudget(data)
      if (response.code === 200) {
        await fetchBudgetList()
      }
      return response
    } catch (error) {
      console.error('创建预算失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新预算
   */
  const modifyBudget = async (id, data) => {
    loading.value = true
    try {
      const response = await updateBudget(id, data)
      if (response.code === 200) {
        const index = budgetList.value.findIndex(b => b.id === id)
        if (index !== -1) {
          budgetList.value[index] = { ...budgetList.value[index], ...data }
        }
        if (currentBudget.value && currentBudget.value.id === id) {
          currentBudget.value = { ...currentBudget.value, ...data }
        }
      }
      return response
    } catch (error) {
      console.error('更新预算失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 删除预算
   */
  const removeBudget = async (id) => {
    loading.value = true
    try {
      const response = await deleteBudget(id)
      if (response.code === 200) {
        const index = budgetList.value.findIndex(b => b.id === id)
        if (index !== -1) {
          budgetList.value.splice(index, 1)
        }
        budgetPagination.value.total -= 1
      }
      return response
    } catch (error) {
      console.error('删除预算失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // ==================== 到账管理 ====================

  /**
   * 获取到账列表
   */
  const fetchArrivalList = async (params = {}) => {
    loading.value = true
    try {
      const queryParams = {
        page: arrivalPagination.value.page,
        pageSize: arrivalPagination.value.pageSize,
        ...filters.value,
        ...params
      }
      const response = await getArrivalList(queryParams)
      if (response.code === 200) {
        arrivalList.value = response.data.list || []
        arrivalPagination.value.total = response.data.total || 0
      }
      return response
    } catch (error) {
      console.error('获取到账列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取到账详情
   */
  const fetchArrivalDetail = async (id) => {
    loading.value = true
    try {
      const response = await getArrivalDetail(id)
      if (response.code === 200) {
        currentArrival.value = response.data
      }
      return response
    } catch (error) {
      console.error('获取到账详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建到账登记
   */
  const addArrival = async (data) => {
    loading.value = true
    try {
      const response = await createArrival(data)
      if (response.code === 200) {
        await fetchArrivalList()
      }
      return response
    } catch (error) {
      console.error('创建到账登记失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // ==================== 报销管理 ====================

  /**
   * 获取报销列表
   */
  const fetchReimbursementList = async (params = {}) => {
    loading.value = true
    try {
      const queryParams = {
        page: reimbursementPagination.value.page,
        pageSize: reimbursementPagination.value.pageSize,
        ...filters.value,
        ...params
      }
      const response = await getReimbursementList(queryParams)
      if (response.code === 200) {
        reimbursementList.value = response.data.list || []
        reimbursementPagination.value.total = response.data.total || 0
      }
      return response
    } catch (error) {
      console.error('获取报销列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取报销详情
   */
  const fetchReimbursementDetail = async (id) => {
    loading.value = true
    try {
      const response = await getReimbursementDetail(id)
      if (response.code === 200) {
        currentReimbursement.value = response.data
      }
      return response
    } catch (error) {
      console.error('获取报销详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建报销申请
   */
  const addReimbursement = async (data) => {
    loading.value = true
    try {
      const response = await createReimbursement(data)
      if (response.code === 200) {
        await fetchReimbursementList()
      }
      return response
    } catch (error) {
      console.error('创建报销申请失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 提交报销申请
   */
  const submitReimbursementApply = async (id) => {
    loading.value = true
    try {
      const response = await submitReimbursement(id)
      if (response.code === 200) {
        const index = reimbursementList.value.findIndex(r => r.id === id)
        if (index !== -1) {
          reimbursementList.value[index].status = 'pending'
        }
      }
      return response
    } catch (error) {
      console.error('提交报销申请失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 审核报销申请
   */
  const reviewReimbursementApply = async (id, data) => {
    loading.value = true
    try {
      const response = await reviewReimbursement(id, data)
      if (response.code === 200) {
        await fetchReimbursementList()
      }
      return response
    } catch (error) {
      console.error('审核报销申请失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // ==================== 预警管理 ====================

  /**
   * 获取预警列表
   */
  const fetchWarningList = async (params = {}) => {
    loading.value = true
    try {
      const queryParams = {
        page: warningPagination.value.page,
        pageSize: warningPagination.value.pageSize,
        ...params
      }
      const response = await getWarningList(queryParams)
      if (response.code === 200) {
        warningList.value = response.data.list || []
        warningPagination.value.total = response.data.total || 0
      }
      return response
    } catch (error) {
      console.error('获取预警列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 处理预警
   */
  const processWarning = async (id, data) => {
    loading.value = true
    try {
      const response = await handleWarning(id, data)
      if (response.code === 200) {
        const index = warningList.value.findIndex(w => w.id === id)
        if (index !== -1) {
          warningList.value[index].status = 'handled'
        }
      }
      return response
    } catch (error) {
      console.error('处理预警失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // ==================== 统计分析 ====================

  /**
   * 获取经费统计
   */
  const fetchStatistics = async (params = {}) => {
    loading.value = true
    try {
      const response = await getFundStatistics(params)
      if (response.code === 200) {
        statistics.value = { ...statistics.value, ...response.data }
      }
      return response
    } catch (error) {
      console.error('获取经费统计失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  // ==================== 通用方法 ====================

  /**
   * 设置筛选条件
   */
  const setFilters = (newFilters) => {
    filters.value = { ...filters.value, ...newFilters }
  }

  /**
   * 重置筛选条件
   */
  const resetFilters = () => {
    filters.value = {
      keyword: '',
      projectId: '',
      department: '',
      status: '',
      dateRange: []
    }
  }

  /**
   * 设置预算分页
   */
  const setBudgetPagination = (page, pageSize) => {
    budgetPagination.value.page = page
    if (pageSize) budgetPagination.value.pageSize = pageSize
  }

  /**
   * 设置到账分页
   */
  const setArrivalPagination = (page, pageSize) => {
    arrivalPagination.value.page = page
    if (pageSize) arrivalPagination.value.pageSize = pageSize
  }

  /**
   * 设置报销分页
   */
  const setReimbursementPagination = (page, pageSize) => {
    reimbursementPagination.value.page = page
    if (pageSize) reimbursementPagination.value.pageSize = pageSize
  }

  /**
   * 清空数据
   */
  const clearAll = () => {
    budgetList.value = []
    arrivalList.value = []
    reimbursementList.value = []
    warningList.value = []
    currentBudget.value = null
    currentArrival.value = null
    currentReimbursement.value = null
  }

  return {
    // 状态
    overview,
    budgetList,
    currentBudget,
    budgetPagination,
    arrivalList,
    currentArrival,
    arrivalPagination,
    reimbursementList,
    currentReimbursement,
    reimbursementPagination,
    warningList,
    warningPagination,
    statistics,
    filters,
    loading,

    // 计算属性
    hasBudgets,
    hasArrivals,
    hasReimbursements,
    hasWarnings,
    unhandledWarningCount,
    budgetUsageRate,

    // 方法
    fetchOverview,
    fetchTrend,
    fetchBudgetList,
    fetchBudgetDetail,
    addBudget,
    modifyBudget,
    removeBudget,
    fetchArrivalList,
    fetchArrivalDetail,
    addArrival,
    fetchReimbursementList,
    fetchReimbursementDetail,
    addReimbursement,
    submitReimbursementApply,
    reviewReimbursementApply,
    fetchWarningList,
    processWarning,
    fetchStatistics,
    setFilters,
    resetFilters,
    setBudgetPagination,
    setArrivalPagination,
    setReimbursementPagination,
    clearAll
  }
})
