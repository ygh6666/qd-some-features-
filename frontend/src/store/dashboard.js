import { defineStore } from 'pinia'
import { ref, reactive, computed } from 'vue'
import {
  getDashboardOverview,
  getStatisticsCards,
  getDeptProjectDistribution,
  getFundUsageStatistics,
  getProjectTrend,
  getAchievementTypeDistribution,
  getProjectStatusStatistics,
  getDeptDetailData,
  getTodoList,
  getTodoStatistics,
  processTodo,
  ignoreTodo,
  batchCompleteTodos,
  getNoticeList,
  getNoticeStatistics,
  getNoticeDetail,
  publishNotice,
  markNoticeRead,
  deleteNotice,
  getMeetingList,
  getMeetingStatistics,
  getMeetingsByDate,
  createMeeting,
  updateMeeting,
  deleteMeeting,
  getTeamList,
  getTeamStatistics,
  getTeamMemberDetail,
  addTeamMember,
  updateTeamMember,
  getProjectTimeline
} from '@/api/dashboard'

export const useDashboardStore = defineStore('dashboard', () => {
  // ==================== 状态 ====================

  // 加载状态
  const loading = reactive({
    overview: false,
    todo: false,
    notice: false,
    meeting: false,
    team: false,
    statistics: false,
    timeline: false
  })

  // 统计概览数据
  const overview = reactive({
    totalProjects: 0,
    totalFund: 0,
    totalAchievements: 0,
    totalResearchers: 0,
    projectsTrend: 0,
    fundTrend: 0,
    achievementsTrend: 0,
    researchersTrend: 0
  })

  // 待办事项
  const todoData = reactive({
    list: [],
    statistics: {
      total: 0,
      high: 0,
      medium: 0,
      low: 0,
      overdue: 0
    },
    pagination: {
      page: 1,
      pageSize: 10,
      total: 0
    },
    filters: {
      type: '',
      priority: '',
      status: '',
      keyword: ''
    }
  })

  // 通知公告
  const noticeData = reactive({
    list: [],
    statistics: {
      unread: 0,
      important: 0,
      today: 0,
      total: 0
    },
    pagination: {
      page: 1,
      pageSize: 10,
      total: 0
    },
    filters: {
      type: '',
      status: '',
      importance: '',
      keyword: ''
    },
    currentNotice: null
  })

  // 会议日程
  const meetingData = reactive({
    list: [],
    statistics: {
      upcoming: 0,
      today: 0,
      thisWeek: 0,
      total: 0
    },
    selectedDate: new Date(),
    selectedDateMeetings: [],
    upcomingMeetings: []
  })

  // 团队人员
  const teamData = reactive({
    list: [],
    statistics: {
      total: 0,
      researchers: 0,
      leaders: 0,
      active: 0
    },
    pagination: {
      page: 1,
      pageSize: 12,
      total: 0
    },
    filters: {
      title: '',
      role: '',
      status: '',
      keyword: ''
    },
    currentMember: null
  })

  // 统计分析
  const statisticsData = reactive({
    coreMetrics: {
      projects: 0,
      projectsTrend: 0,
      funds: 0,
      fundsTrend: 0,
      achievements: 0,
      achievementsTrend: 0,
      researchers: 0,
      researchersTrend: 0
    },
    deptProjectDistribution: [],
    fundUsage: {
      departments: [],
      budget: [],
      used: []
    },
    projectTrend: {
      months: [],
      newProjects: [],
      finishedProjects: []
    },
    achievementType: [],
    projectStatus: {
      departments: [],
      series: []
    },
    deptDetail: []
  })

  // 项目动态
  const timelineData = ref([])

  // ==================== 计算属性 ====================

  const hasUnreadNotice = computed(() => noticeData.statistics.unread > 0)
  const hasPendingTodo = computed(() => todoData.statistics.total > 0)
  const hasUpcomingMeeting = computed(() => meetingData.statistics.upcoming > 0)

  // ==================== 方法 ====================

  // 获取概览数据
  const fetchOverview = async () => {
    loading.overview = true
    try {
      const res = await getDashboardOverview()
      if (res.data) {
        Object.assign(overview, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取概览数据失败:', error)
      throw error
    } finally {
      loading.overview = false
    }
  }

  // ==================== 待办事项方法 ====================

  const fetchTodoList = async () => {
    loading.todo = true
    try {
      const params = {
        page: todoData.pagination.page,
        pageSize: todoData.pagination.pageSize,
        ...todoData.filters
      }
      const res = await getTodoList(params)
      if (res.data) {
        todoData.list = res.data.list || []
        todoData.pagination.total = res.data.total || 0
      }
      return res.data
    } catch (error) {
      console.error('获取待办列表失败:', error)
      throw error
    } finally {
      loading.todo = false
    }
  }

  const fetchTodoStatistics = async () => {
    try {
      const res = await getTodoStatistics()
      if (res.data) {
        Object.assign(todoData.statistics, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取待办统计失败:', error)
      throw error
    }
  }

  const handleProcessTodo = async (id, data) => {
    try {
      await processTodo(id, data)
      await fetchTodoList()
      await fetchTodoStatistics()
    } catch (error) {
      console.error('处理待办失败:', error)
      throw error
    }
  }

  const handleIgnoreTodo = async (id) => {
    try {
      await ignoreTodo(id)
      await fetchTodoList()
      await fetchTodoStatistics()
    } catch (error) {
      console.error('忽略待办失败:', error)
      throw error
    }
  }

  const handleBatchCompleteTodos = async (ids) => {
    try {
      await batchCompleteTodos(ids)
      await fetchTodoList()
      await fetchTodoStatistics()
    } catch (error) {
      console.error('批量完成待办失败:', error)
      throw error
    }
  }

  const setTodoFilters = (filters) => {
    Object.assign(todoData.filters, filters)
    todoData.pagination.page = 1
  }

  const resetTodoFilters = () => {
    todoData.filters = {
      type: '',
      priority: '',
      status: '',
      keyword: ''
    }
    todoData.pagination.page = 1
  }

  // ==================== 通知公告方法 ====================

  const fetchNoticeList = async () => {
    loading.notice = true
    try {
      const params = {
        page: noticeData.pagination.page,
        pageSize: noticeData.pagination.pageSize,
        ...noticeData.filters
      }
      const res = await getNoticeList(params)
      if (res.data) {
        noticeData.list = res.data.list || []
        noticeData.pagination.total = res.data.total || 0
      }
      return res.data
    } catch (error) {
      console.error('获取通知列表失败:', error)
      throw error
    } finally {
      loading.notice = false
    }
  }

  const fetchNoticeStatistics = async () => {
    try {
      const res = await getNoticeStatistics()
      if (res.data) {
        Object.assign(noticeData.statistics, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取通知统计失败:', error)
      throw error
    }
  }

  const fetchNoticeDetail = async (id) => {
    try {
      const res = await getNoticeDetail(id)
      if (res.data) {
        noticeData.currentNotice = res.data
      }
      return res.data
    } catch (error) {
      console.error('获取通知详情失败:', error)
      throw error
    }
  }

  const handlePublishNotice = async (data) => {
    try {
      await publishNotice(data)
      await fetchNoticeList()
      await fetchNoticeStatistics()
    } catch (error) {
      console.error('发布通知失败:', error)
      throw error
    }
  }

  const handleMarkNoticeRead = async (id) => {
    try {
      await markNoticeRead(id)
      // 更新本地状态
      const notice = noticeData.list.find(n => n.id === id)
      if (notice && !notice.isRead) {
        notice.isRead = true
        noticeData.statistics.unread = Math.max(0, noticeData.statistics.unread - 1)
      }
    } catch (error) {
      console.error('标记已读失败:', error)
      throw error
    }
  }

  const handleDeleteNotice = async (id) => {
    try {
      await deleteNotice(id)
      await fetchNoticeList()
      await fetchNoticeStatistics()
    } catch (error) {
      console.error('删除通知失败:', error)
      throw error
    }
  }

  const setNoticeFilters = (filters) => {
    Object.assign(noticeData.filters, filters)
    noticeData.pagination.page = 1
  }

  const resetNoticeFilters = () => {
    noticeData.filters = {
      type: '',
      status: '',
      importance: '',
      keyword: ''
    }
    noticeData.pagination.page = 1
  }

  // ==================== 会议日程方法 ====================

  const fetchMeetingList = async () => {
    loading.meeting = true
    try {
      const res = await getMeetingList()
      if (res.data) {
        meetingData.list = res.data.list || []
        updateUpcomingMeetings()
      }
      return res.data
    } catch (error) {
      console.error('获取会议列表失败:', error)
      throw error
    } finally {
      loading.meeting = false
    }
  }

  const fetchMeetingStatistics = async () => {
    try {
      const res = await getMeetingStatistics()
      if (res.data) {
        Object.assign(meetingData.statistics, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取会议统计失败:', error)
      throw error
    }
  }

  const fetchMeetingsByDate = async (date) => {
    try {
      const res = await getMeetingsByDate(date)
      if (res.data) {
        meetingData.selectedDateMeetings = res.data || []
      }
      return res.data
    } catch (error) {
      console.error('获取日期会议失败:', error)
      throw error
    }
  }

  const handleCreateMeeting = async (data) => {
    try {
      await createMeeting(data)
      await fetchMeetingList()
      await fetchMeetingStatistics()
    } catch (error) {
      console.error('创建会议失败:', error)
      throw error
    }
  }

  const handleUpdateMeeting = async (id, data) => {
    try {
      await updateMeeting(id, data)
      await fetchMeetingList()
    } catch (error) {
      console.error('更新会议失败:', error)
      throw error
    }
  }

  const handleDeleteMeeting = async (id) => {
    try {
      await deleteMeeting(id)
      await fetchMeetingList()
      await fetchMeetingStatistics()
    } catch (error) {
      console.error('删除会议失败:', error)
      throw error
    }
  }

  const setSelectedDate = (date) => {
    meetingData.selectedDate = date
    const dateStr = formatDate(date)
    meetingData.selectedDateMeetings = meetingData.list.filter(m => m.date === dateStr)
  }

  const updateUpcomingMeetings = () => {
    const now = new Date()
    meetingData.upcomingMeetings = meetingData.list
      .filter(m => {
        const meetingDate = new Date(m.date + ' ' + m.time)
        return meetingDate > now && m.status === 'scheduled'
      })
      .sort((a, b) => {
        const dateA = new Date(a.date + ' ' + a.time)
        const dateB = new Date(b.date + ' ' + b.time)
        return dateA - dateB
      })
      .slice(0, 10)
  }

  // ==================== 团队人员方法 ====================

  const fetchTeamList = async () => {
    loading.team = true
    try {
      const params = {
        page: teamData.pagination.page,
        pageSize: teamData.pagination.pageSize,
        ...teamData.filters
      }
      const res = await getTeamList(params)
      if (res.data) {
        teamData.list = res.data.list || []
        teamData.pagination.total = res.data.total || 0
      }
      return res.data
    } catch (error) {
      console.error('获取团队列表失败:', error)
      throw error
    } finally {
      loading.team = false
    }
  }

  const fetchTeamStatistics = async () => {
    try {
      const res = await getTeamStatistics()
      if (res.data) {
        Object.assign(teamData.statistics, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取团队统计失败:', error)
      throw error
    }
  }

  const fetchTeamMemberDetail = async (id) => {
    try {
      const res = await getTeamMemberDetail(id)
      if (res.data) {
        teamData.currentMember = res.data
      }
      return res.data
    } catch (error) {
      console.error('获取成员详情失败:', error)
      throw error
    }
  }

  const handleAddTeamMember = async (data) => {
    try {
      await addTeamMember(data)
      await fetchTeamList()
      await fetchTeamStatistics()
    } catch (error) {
      console.error('添加成员失败:', error)
      throw error
    }
  }

  const handleUpdateTeamMember = async (id, data) => {
    try {
      await updateTeamMember(id, data)
      await fetchTeamList()
    } catch (error) {
      console.error('更新成员失败:', error)
      throw error
    }
  }

  const setTeamFilters = (filters) => {
    Object.assign(teamData.filters, filters)
    teamData.pagination.page = 1
  }

  const resetTeamFilters = () => {
    teamData.filters = {
      title: '',
      role: '',
      status: '',
      keyword: ''
    }
    teamData.pagination.page = 1
  }

  // ==================== 统计分析方法 ====================

  const fetchStatisticsCards = async () => {
    loading.statistics = true
    try {
      const res = await getStatisticsCards()
      if (res.data) {
        Object.assign(statisticsData.coreMetrics, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取统计卡片失败:', error)
      throw error
    } finally {
      loading.statistics = false
    }
  }

  const fetchDeptProjectDistribution = async () => {
    try {
      const res = await getDeptProjectDistribution()
      if (res.data) {
        statisticsData.deptProjectDistribution = res.data
      }
      return res.data
    } catch (error) {
      console.error('获取科室项目分布失败:', error)
      throw error
    }
  }

  const fetchFundUsageStatistics = async () => {
    try {
      const res = await getFundUsageStatistics()
      if (res.data) {
        Object.assign(statisticsData.fundUsage, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取经费使用统计失败:', error)
      throw error
    }
  }

  const fetchProjectTrend = async (params) => {
    try {
      const res = await getProjectTrend(params)
      if (res.data) {
        Object.assign(statisticsData.projectTrend, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取项目趋势失败:', error)
      throw error
    }
  }

  const fetchAchievementTypeDistribution = async () => {
    try {
      const res = await getAchievementTypeDistribution()
      if (res.data) {
        statisticsData.achievementType = res.data
      }
      return res.data
    } catch (error) {
      console.error('获取成果类型分布失败:', error)
      throw error
    }
  }

  const fetchProjectStatusStatistics = async () => {
    try {
      const res = await getProjectStatusStatistics()
      if (res.data) {
        Object.assign(statisticsData.projectStatus, res.data)
      }
      return res.data
    } catch (error) {
      console.error('获取项目状态统计失败:', error)
      throw error
    }
  }

  const fetchDeptDetailData = async (params) => {
    try {
      const res = await getDeptDetailData(params)
      if (res.data) {
        statisticsData.deptDetail = res.data
      }
      return res.data
    } catch (error) {
      console.error('获取科室详细数据失败:', error)
      throw error
    }
  }

  // ==================== 项目动态方法 ====================

  const fetchProjectTimeline = async (params) => {
    loading.timeline = true
    try {
      const res = await getProjectTimeline(params)
      if (res.data) {
        timelineData.value = res.data || []
      }
      return res.data
    } catch (error) {
      console.error('获取项目动态失败:', error)
      throw error
    } finally {
      loading.timeline = false
    }
  }

  // ==================== 工具方法 ====================

  const formatDate = (date) => {
    const d = new Date(date)
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }

  // 初始化工作台数据
  const initDashboard = async () => {
    try {
      await Promise.all([
        fetchOverview(),
        fetchTodoStatistics(),
        fetchNoticeStatistics(),
        fetchMeetingStatistics()
      ])
    } catch (error) {
      console.error('初始化工作台失败:', error)
    }
  }

  return {
    // 状态
    loading,
    overview,
    todoData,
    noticeData,
    meetingData,
    teamData,
    statisticsData,
    timelineData,

    // 计算属性
    hasUnreadNotice,
    hasPendingTodo,
    hasUpcomingMeeting,

    // 概览方法
    fetchOverview,
    initDashboard,

    // 待办事项方法
    fetchTodoList,
    fetchTodoStatistics,
    handleProcessTodo,
    handleIgnoreTodo,
    handleBatchCompleteTodos,
    setTodoFilters,
    resetTodoFilters,

    // 通知公告方法
    fetchNoticeList,
    fetchNoticeStatistics,
    fetchNoticeDetail,
    handlePublishNotice,
    handleMarkNoticeRead,
    handleDeleteNotice,
    setNoticeFilters,
    resetNoticeFilters,

    // 会议日程方法
    fetchMeetingList,
    fetchMeetingStatistics,
    fetchMeetingsByDate,
    handleCreateMeeting,
    handleUpdateMeeting,
    handleDeleteMeeting,
    setSelectedDate,

    // 团队人员方法
    fetchTeamList,
    fetchTeamStatistics,
    fetchTeamMemberDetail,
    handleAddTeamMember,
    handleUpdateTeamMember,
    setTeamFilters,
    resetTeamFilters,

    // 统计分析方法
    fetchStatisticsCards,
    fetchDeptProjectDistribution,
    fetchFundUsageStatistics,
    fetchProjectTrend,
    fetchAchievementTypeDistribution,
    fetchProjectStatusStatistics,
    fetchDeptDetailData,

    // 项目动态方法
    fetchProjectTimeline
  }
})
