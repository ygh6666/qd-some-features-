<template>
  <div class="dashboard-calendar">
    <!-- 页面标题和操作栏 -->
    <el-card class="header-card" shadow="never">
      <div class="header-content">
        <div class="title-section">
          <h2 class="page-title">会议日程</h2>
          <el-tag type="primary" size="large">
            本月 {{ monthMeetings }} 场会议
          </el-tag>
        </div>
        <div class="action-section">
          <el-button :icon="Refresh" :loading="loading" @click="handleRefresh">刷新</el-button>
          <el-button type="primary" :icon="Plus" @click="handleAddMeeting">
            添加会议
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card upcoming">
          <div class="stat-icon">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.upcoming }}</div>
            <div class="stat-label">即将召开</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card today">
          <div class="stat-icon">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.today }}</div>
            <div class="stat-label">今日会议</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card thisWeek">
          <div class="stat-icon">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.thisWeek }}</div>
            <div class="stat-label">本周会议</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card total">
          <div class="stat-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.total }}</div>
            <div class="stat-label">全部会议</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 日历和会议列表 -->
    <el-row :gutter="20">
      <el-col :xs="24" :lg="14">
        <el-card class="calendar-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="card-title">会议日历</span>
              <div class="calendar-nav">
                <el-button :icon="ArrowLeft" circle size="small" @click="handlePrevMonth" />
                <span class="current-month">{{ currentMonth }}</span>
                <el-button :icon="ArrowRight" circle size="small" @click="handleNextMonth" />
              </div>
            </div>
          </template>
          <el-calendar v-model="selectedDate">
            <template #date-cell="{ data }">
              <div class="calendar-day" @click="handleDateClick(data)">
                <div class="day-number">{{ data.day.split('-').slice(-1)[0] }}</div>
                <div v-if="getMeetingsForDate(data.day).length > 0" class="day-meetings">
                  <el-badge
                    :value="getMeetingsForDate(data.day).length"
                    :max="9"
                    class="meeting-badge"
                  />
                </div>
              </div>
            </template>
          </el-calendar>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="10">
        <el-card class="meetings-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                {{ selectedDateLabel }} 的会议
              </span>
            </div>
          </template>
          <el-empty v-if="selectedDateMeetings.length === 0" description="当天没有会议安排" />
          <el-timeline v-else>
            <el-timeline-item
              v-for="meeting in selectedDateMeetings"
              :key="meeting.id"
              :timestamp="meeting.time"
              placement="top"
              :color="getMeetingColor(meeting.status)"
            >
              <el-card class="meeting-item" shadow="hover">
                <div class="meeting-header">
                  <div class="meeting-title">{{ meeting.title }}</div>
                  <el-tag :type="getStatusType(meeting.status)" size="small">
                    {{ getStatusLabel(meeting.status) }}
                  </el-tag>
                </div>
                <div class="meeting-info">
                  <div class="info-item">
                    <el-icon><Location /></el-icon>
                    <span>{{ meeting.location }}</span>
                  </div>
                  <div class="info-item">
                    <el-icon><User /></el-icon>
                    <span>{{ meeting.organizer }}</span>
                  </div>
                  <div class="info-item">
                    <el-icon><UserFilled /></el-icon>
                    <span>{{ meeting.participants }} 人参加</span>
                  </div>
                </div>
                <div class="meeting-actions">
                  <el-button type="primary" link :icon="View" @click="handleViewMeeting(meeting)">
                    查看详情
                  </el-button>
                  <el-button type="success" link :icon="Edit" @click="handleEditMeeting(meeting)">
                    编辑
                  </el-button>
                  <el-button type="danger" link :icon="Delete" @click="handleDeleteMeeting(meeting)">
                    删除
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <!-- 即将召开的会议 -->
    <el-card class="upcoming-card" shadow="never">
      <template #header>
        <span class="card-title">即将召开的会议</span>
      </template>
      <el-table :data="upcomingMeetings" stripe>
        <el-table-column label="会议主题" min-width="200">
          <template #default="{ row }">
            <div class="meeting-title-cell">
              <el-icon v-if="row.important" color="#f56c6c" style="margin-right: 6px">
                <Warning />
              </el-icon>
              {{ row.title }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="time" label="时间" width="120" />
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column prop="organizer" label="组织者" width="120" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="View" @click="handleViewMeeting(row)">
              查看
            </el-button>
            <el-button type="success" link :icon="Edit" @click="handleEditMeeting(row)">
              编辑
            </el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDeleteMeeting(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑会议对话框 -->
    <el-dialog
      v-model="meetingDialogVisible"
      :title="meetingDialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="meetingForm" label-width="100px">
        <el-form-item label="会议主题" required>
          <el-input v-model="meetingForm.title" placeholder="请输入会议主题" />
        </el-form-item>
        <el-form-item label="会议日期" required>
          <el-date-picker
            v-model="meetingForm.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="会议时间" required>
          <el-time-picker
            v-model="meetingForm.time"
            placeholder="选择时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="会议地点" required>
          <el-input v-model="meetingForm.location" placeholder="请输入会议地点" />
        </el-form-item>
        <el-form-item label="组织者" required>
          <el-input v-model="meetingForm.organizer" placeholder="请输入组织者" />
        </el-form-item>
        <el-form-item label="参会人数">
          <el-input-number v-model="meetingForm.participants" :min="1" :max="1000" />
        </el-form-item>
        <el-form-item label="重要会议">
          <el-switch v-model="meetingForm.important" />
        </el-form-item>
        <el-form-item label="会议描述">
          <el-input
            v-model="meetingForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入会议描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="meetingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitMeeting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 会议详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="会议详情"
      width="600px"
    >
      <div v-if="meetingDetail" class="meeting-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="会议主题">
            <div class="detail-title">
              <el-icon v-if="meetingDetail.important" color="#f56c6c" style="margin-right: 6px">
                <Warning />
              </el-icon>
              {{ meetingDetail.title }}
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="会议日期">{{ meetingDetail.date }}</el-descriptions-item>
          <el-descriptions-item label="会议时间">{{ meetingDetail.time }}</el-descriptions-item>
          <el-descriptions-item label="会议地点">{{ meetingDetail.location }}</el-descriptions-item>
          <el-descriptions-item label="组织者">{{ meetingDetail.organizer }}</el-descriptions-item>
          <el-descriptions-item label="参会人数">{{ meetingDetail.participants }} 人</el-descriptions-item>
          <el-descriptions-item label="会议状态">
            <el-tag :type="getStatusType(meetingDetail.status)" size="small">
              {{ getStatusLabel(meetingDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="会议描述">{{ meetingDetail.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="detailDialogVisible = false; handleEditMeeting(meetingDetail)">
          编辑会议
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Refresh, Plus, Clock, Calendar, DataLine, Document, ArrowLeft, ArrowRight,
  View, Edit, Delete, Location, User, UserFilled, Warning
} from '@element-plus/icons-vue'
import { useDashboardStore } from '@/store/dashboard'
import {
  getMeetingList,
  getMeetingStatistics,
  getMeetingsByDate,
  getMeetingDetail,
  createMeeting,
  updateMeeting,
  deleteMeeting,
  cancelMeeting
} from '@/api/dashboard'

const dashboardStore = useDashboardStore()

const selectedDate = ref(new Date())
const meetingDialogVisible = ref(false)
const meetingDialogTitle = ref('添加会议')
const currentMeeting = ref(null)
const loading = ref(false)
const detailDialogVisible = ref(false)
const meetingDetail = ref(null)

// 统计数据
const statistics = reactive({
  upcoming: 0,
  today: 0,
  thisWeek: 0,
  total: 0
})

// 会议表单
const meetingForm = reactive({
  title: '',
  date: null,
  time: null,
  location: '',
  organizer: '',
  participants: 10,
  important: false,
  description: '',
  status: 'scheduled'
})

// 会议列表
const meetings = ref([])

// 当前月份
const currentMonth = computed(() => {
  const date = selectedDate.value
  return `${date.getFullYear()}年${date.getMonth() + 1}月`
})

// 本月会议数量
const monthMeetings = computed(() => {
  const year = selectedDate.value.getFullYear()
  const month = selectedDate.value.getMonth() + 1
  return meetings.value.filter(m => {
    const [y, mo] = m.date.split('-')
    return parseInt(y) === year && parseInt(mo) === month
  }).length
})

// 选中日期的标签
const selectedDateLabel = computed(() => {
  const date = selectedDate.value
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
})

// 选中日期的会议
const selectedDateMeetings = computed(() => {
  return getMeetingsForDate(selectedDateLabel.value)
})

// 即将召开的会议
const upcomingMeetings = computed(() => {
  const now = new Date()
  return meetings.value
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
})

// 获取指定日期的会议
const getMeetingsForDate = (date) => {
  return meetings.value.filter(m => m.date === date)
}

// 获取会议颜色
const getMeetingColor = (status) => {
  const colors = {
    scheduled: '#409eff',
    ongoing: '#67c23a',
    completed: '#909399',
    cancelled: '#f56c6c'
  }
  return colors[status] || '#409eff'
}

// 获取状态类型
const getStatusType = (status) => {
  const types = {
    scheduled: 'primary',
    ongoing: 'success',
    completed: 'info',
    cancelled: 'danger'
  }
  return types[status] || 'primary'
}

// 获取状态标签
const getStatusLabel = (status) => {
  const labels = {
    scheduled: '待召开',
    ongoing: '进行中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return labels[status] || '未知'
}

// 刷新
const handleRefresh = async () => {
  await loadAllData()
  ElMessage.success('刷新成功')
}

// 加载会议列表
const loadMeetingList = async () => {
  try {
    const res = await getMeetingList()
    if (res.data) {
      meetings.value = res.data.list || []
    }
  } catch (error) {
    console.error('获取会议列表失败:', error)
  }
}

// 加载会议统计
const loadMeetingStatistics = async () => {
  try {
    const res = await getMeetingStatistics()
    if (res.data) {
      Object.assign(statistics, res.data)
    }
  } catch (error) {
    console.error('获取会议统计失败:', error)
  }
}

// 加载所有数据
const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadMeetingList(),
      loadMeetingStatistics()
    ])
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 上一月
const handlePrevMonth = () => {
  const date = new Date(selectedDate.value)
  date.setMonth(date.getMonth() - 1)
  selectedDate.value = date
}

// 下一月
const handleNextMonth = () => {
  const date = new Date(selectedDate.value)
  date.setMonth(date.getMonth() + 1)
  selectedDate.value = date
}

// 日期点击
const handleDateClick = (data) => {
  selectedDate.value = new Date(data.day)
}

// 添加会议
const handleAddMeeting = () => {
  meetingDialogTitle.value = '添加会议'
  currentMeeting.value = null
  meetingForm.title = ''
  meetingForm.date = null
  meetingForm.time = null
  meetingForm.location = ''
  meetingForm.organizer = ''
  meetingForm.participants = 10
  meetingForm.important = false
  meetingForm.description = ''
  meetingForm.status = 'scheduled'
  meetingDialogVisible.value = true
}

// 查看会议
const handleViewMeeting = async (meeting) => {
  meetingDetail.value = meeting
  detailDialogVisible.value = true
}

// 编辑会议
const handleEditMeeting = (meeting) => {
  meetingDialogTitle.value = '编辑会议'
  currentMeeting.value = meeting
  meetingForm.title = meeting.title
  meetingForm.date = new Date(meeting.date)
  meetingForm.time = new Date(`2024-01-01 ${meeting.time}`)
  meetingForm.location = meeting.location
  meetingForm.organizer = meeting.organizer
  meetingForm.participants = meeting.participants
  meetingForm.important = meeting.important
  meetingForm.description = meeting.description
  meetingForm.status = meeting.status
  meetingDialogVisible.value = true
}

// 删除会议
const handleDeleteMeeting = (meeting) => {
  ElMessageBox.confirm(
    '确定要删除这个会议吗？',
    '删除会议',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteMeeting(meeting.id)
      // 从本地列表中移除
      const index = meetings.value.findIndex(m => m.id === meeting.id)
      if (index !== -1) {
        meetings.value.splice(index, 1)
      }
      // 重新加载统计数据
      await loadMeetingStatistics()
      ElMessage.success('删除成功')
    } catch (error) {
      console.error('删除会议失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {})
}

// 提交会议
const handleSubmitMeeting = async () => {
  if (!meetingForm.title || !meetingForm.date || !meetingForm.time ||
      !meetingForm.location || !meetingForm.organizer) {
    ElMessage.warning('请填写完整信息')
    return
  }

  const dateStr = meetingForm.date.toISOString().split('T')[0]
  const timeStr = meetingForm.time.toTimeString().split(' ')[0].substring(0, 5)

  const meetingData = {
    title: meetingForm.title,
    date: dateStr,
    time: timeStr,
    location: meetingForm.location,
    organizer: meetingForm.organizer,
    participants: meetingForm.participants,
    important: meetingForm.important,
    description: meetingForm.description,
    status: meetingForm.status || 'scheduled'
  }

  try {
    if (currentMeeting.value) {
      // 编辑会议
      await updateMeeting(currentMeeting.value.id, meetingData)
      // 更新本地数据
      Object.assign(currentMeeting.value, meetingData)
      ElMessage.success('编辑成功')
    } else {
      // 创建会议
      await createMeeting(meetingData)
      // 添加到本地列表
      meetings.value.push({
        id: Date.now(),
        ...meetingData
      })
      // 重新加载统计数据
      await loadMeetingStatistics()
      ElMessage.success('添加成功')
    }
    meetingDialogVisible.value = false
  } catch (error) {
    console.error('保存会议失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadAllData()
})
</script>

<style scoped>
.dashboard-calendar {
  padding: 0;
}

/* 页面标题卡片 */
.header-card {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1a3a5f;
}

.action-section {
  display: flex;
  gap: 12px;
}

/* 统计卡片 */
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  font-size: 28px;
  margin-right: 16px;
}

.upcoming .stat-icon {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.today .stat-icon {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.thisWeek .stat-icon {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.total .stat-icon {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 4px;
}

.upcoming .stat-value {
  color: #f56c6c;
}

.today .stat-value {
  color: #409eff;
}

.thisWeek .stat-value {
  color: #67c23a;
}

.total .stat-value {
  color: #e6a23c;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

/* 日历卡片 */
.calendar-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.calendar-nav {
  display: flex;
  align-items: center;
  gap: 12px;
}

.current-month {
  font-size: 15px;
  font-weight: 500;
  color: #606266;
  min-width: 100px;
  text-align: center;
}

.calendar-day {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  padding: 4px;
}

.day-number {
  font-size: 14px;
  color: #606266;
}

.day-meetings {
  margin-top: 4px;
}

.meeting-badge :deep(.el-badge__content) {
  font-size: 10px;
}

/* 会议列表卡片 */
.meetings-card {
  margin-bottom: 20px;
}

.meeting-item {
  margin-bottom: 0;
}

.meeting-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.meeting-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.meeting-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
  color: #606266;
  font-size: 13px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meeting-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

/* 即将召开卡片 */
.upcoming-card {
  margin-bottom: 20px;
}

.meeting-title-cell {
  display: flex;
  align-items: center;
}

/* 响应式 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .title-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .stat-row .el-col {
    margin-bottom: 16px;
  }
}

/* 会议详情 */
.meeting-detail {
  padding: 10px 0;
}

.meeting-detail .detail-title {
  display: flex;
  align-items: center;
  font-weight: 600;
}
</style>
