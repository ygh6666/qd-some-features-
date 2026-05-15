<template>
  <div class="warning-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>预算控制与预警</h2>
      <el-button type="primary" @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
    </div>

    <!-- 预警统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warning-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fef0f0; color: #f56c6c">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total }}</div>
              <div class="stat-label">预警总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fef0f0; color: #f56c6c">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pending }}</div>
              <div class="stat-label">待处理</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f0f9ff; color: #67c23a">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.handled }}</div>
              <div class="stat-label">已处理</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f4f4f5; color: #909399">
              <el-icon><Remove /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.ignored }}</div>
              <div class="stat-label">已忽略</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索筛选区 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="项目名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="预警类型">
          <el-select
            v-model="searchForm.type"
            placeholder="请选择预警类型"
            clearable
            style="width: 180px"
          >
            <el-option label="预算超支预警" value="budget_exceed" />
            <el-option label="预算即将超支" value="budget_warning" />
            <el-option label="经费使用率过低" value="low_usage" />
            <el-option label="经费使用率过高" value="high_usage" />
            <el-option label="未到账预警" value="not_arrived" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警级别">
          <el-select
            v-model="searchForm.level"
            placeholder="请选择预警级别"
            clearable
            style="width: 150px"
          >
            <el-option label="严重" value="critical" />
            <el-option label="警告" value="warning" />
            <el-option label="提示" value="info" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待处理" value="pending" />
            <el-option label="已处理" value="handled" />
            <el-option label="已忽略" value="ignored" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 预警列表 -->
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="warningList"
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="projectName" label="项目名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="预警类型" width="140">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="预警级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)" size="small">
              {{ getLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="预警内容" min-width="250" show-overflow-tooltip />
        <el-table-column prop="budgetAmount" label="预算金额" width="120" align="right">
          <template #default="{ row }">
            <span>¥{{ formatMoney(row.budgetAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="usedAmount" label="已用金额" width="120" align="right">
          <template #default="{ row }">
            <span class="amount-text">¥{{ formatMoney(row.usedAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="usageRate" label="使用率" width="100" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.usageRate"
              :color="getProgressColor(row.usageRate)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="预警时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="success"
              size="small"
              @click="handleProcess(row)"
            >
              处理
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="info"
              size="small"
              @click="handleIgnore(row)"
            >
              忽略
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 预警规则设置 -->
    <el-card shadow="never" class="rules-card">
      <template #header>
        <div class="card-header">
          <span>预警规则设置</span>
          <el-button type="primary" size="small" @click="handleSaveRules">
            保存设置
          </el-button>
        </div>
      </template>

      <el-form :model="rulesForm" label-width="180px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预算使用率预警阈值">
              <el-input-number
                v-model="rulesForm.budgetWarningThreshold"
                :min="0"
                :max="100"
                :step="5"
                style="width: 200px"
              />
              <span style="margin-left: 10px">%</span>
              <div class="form-tip">当预算使用率达到此值时触发预警</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预算超支预警阈值">
              <el-input-number
                v-model="rulesForm.budgetExceedThreshold"
                :min="0"
                :max="100"
                :step="5"
                style="width: 200px"
              />
              <span style="margin-left: 10px">%</span>
              <div class="form-tip">当预算使用率超过此值时触发严重预警</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="低使用率预警阈值">
              <el-input-number
                v-model="rulesForm.lowUsageThreshold"
                :min="0"
                :max="100"
                :step="5"
                style="width: 200px"
              />
              <span style="margin-left: 10px">%</span>
              <div class="form-tip">项目进度超过50%但使用率低于此值时预警</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="未到账预警天数">
              <el-input-number
                v-model="rulesForm.notArrivedDays"
                :min="0"
                :max="365"
                :step="10"
                style="width: 200px"
              />
              <span style="margin-left: 10px">天</span>
              <div class="form-tip">立项后超过此天数仍未到账时预警</div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="启用邮件通知">
              <el-switch v-model="rulesForm.emailNotification" />
              <div class="form-tip">预警时发送邮件通知相关人员</div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="启用短信通知">
              <el-switch v-model="rulesForm.smsNotification" />
              <div class="form-tip">严重预警时发送短信通知</div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="预警详情"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="项目名称" :span="2">
          {{ currentDetail.projectName }}
        </el-descriptions-item>
        <el-descriptions-item label="预警类型">
          <el-tag :type="getTypeTagType(currentDetail.type)">
            {{ getTypeText(currentDetail.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警级别">
          <el-tag :type="getLevelType(currentDetail.level)">
            {{ getLevelText(currentDetail.level) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警内容" :span="2">
          {{ currentDetail.message }}
        </el-descriptions-item>
        <el-descriptions-item label="预算金额">
          ¥{{ formatMoney(currentDetail.budgetAmount) }}
        </el-descriptions-item>
        <el-descriptions-item label="已用金额">
          <span class="amount-text">¥{{ formatMoney(currentDetail.usedAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="剩余金额">
          ¥{{ formatMoney(currentDetail.remainAmount) }}
        </el-descriptions-item>
        <el-descriptions-item label="使用率">
          {{ currentDetail.usageRate }}%
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警时间">
          {{ currentDetail.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="处理时间" v-if="currentDetail.handleTime">
          {{ currentDetail.handleTime }}
        </el-descriptions-item>
        <el-descriptions-item label="处理人" v-if="currentDetail.handler">
          {{ currentDetail.handler }}
        </el-descriptions-item>
        <el-descriptions-item label="处理说明" :span="2" v-if="currentDetail.handleRemark">
          {{ currentDetail.handleRemark }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 处理预警对话框 -->
    <el-dialog
      v-model="processVisible"
      title="处理预警"
      width="600px"
    >
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理说明">
          <el-input
            v-model="processForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入处理说明"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="handleProcessSubmit" :loading="processing">
          确认处理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useFundStore } from '@/store/fund'
import {
  handleWarning as handleWarningApi,
  ignoreWarning as ignoreWarningApi,
  getWarningRules,
  updateWarningRule,
  getWarningStatistics
} from '@/api/fund'
import {
  Warning,
  CircleClose,
  CircleCheck,
  Remove,
  Search,
  Refresh
} from '@element-plus/icons-vue'

const fundStore = useFundStore()

// 数据
const loading = ref(false)
const processing = ref(false)
const detailVisible = ref(false)
const processVisible = ref(false)

// 搜索表单
const searchForm = reactive({
  keyword: '',
  type: '',
  level: '',
  status: ''
})

// 统计数据
const statistics = reactive({
  total: 0,
  pending: 0,
  handled: 0,
  ignored: 0
})

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 预警列表
const warningList = ref([])

// 当前详情
const currentDetail = ref({})

// 处理表单
const processForm = reactive({
  remark: ''
})

// 规则表单
const rulesForm = reactive({
  budgetWarningThreshold: 80,
  budgetExceedThreshold: 100,
  lowUsageThreshold: 30,
  notArrivedDays: 30,
  emailNotification: true,
  smsNotification: false
})

// 方法
const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await fundStore.fetchWarningList(params)
    if (response.code === 200) {
      warningList.value = response.data.list || []
      pagination.total = response.data.total || 0

      // 更新统计数据
      statistics.total = response.data.statistics?.total || 0
      statistics.pending = response.data.statistics?.pending || 0
      statistics.handled = response.data.statistics?.handled || 0
      statistics.ignored = response.data.statistics?.ignored || 0
    }
  } catch (error) {
    ElMessage.error('获取预警列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchList()
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.type = ''
  searchForm.level = ''
  searchForm.status = ''
  handleSearch()
}

const handleRefresh = () => {
  fetchList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  fetchList()
}

const handlePageChange = (page) => {
  pagination.page = page
  fetchList()
}

const handleView = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

const handleProcess = (row) => {
  currentDetail.value = { ...row }
  processForm.remark = ''
  processVisible.value = true
}

const handleProcessSubmit = async () => {
  if (!processForm.remark) {
    ElMessage.warning('请输入处理说明')
    return
  }

  try {
    processing.value = true
    const response = await handleWarningApi(currentDetail.value.id, { handleNote: processForm.remark })
    if (response.code === 200) {
      ElMessage.success('处理成功')
      processVisible.value = false
      fetchList()
    }
  } catch (error) {
    ElMessage.error('处理失败')
  } finally {
    processing.value = false
  }
}

const handleIgnore = async (row) => {
  try {
    await ElMessageBox.confirm('确认忽略该预警吗？', '提示', {
      type: 'warning'
    })

    const response = await ignoreWarningApi(row.id, { handleNote: '手动忽略' })
    if (response.code === 200) {
      ElMessage.success('已忽略')
      fetchList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleSaveRules = async () => {
  try {
    const rulesResponse = await getWarningRules()
    if (rulesResponse.code === 200) {
      const rules = rulesResponse.data || []
      const ruleMap = {
        budget_warning: { threshold: rulesForm.budgetWarningThreshold },
        budget_exceed: { threshold: rulesForm.budgetExceedThreshold },
        low_usage: { threshold: rulesForm.lowUsageThreshold },
        not_arrived: { threshold: rulesForm.notArrivedDays }
      }
      for (const rule of rules) {
        if (ruleMap[rule.ruleType]) {
          await updateWarningRule(rule.id, { ...rule, ...ruleMap[rule.ruleType] })
        }
      }
    }
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存规则失败:', error)
    ElMessage.error('保存失败')
  }
}

const getTypeText = (type) => {
  const textMap = {
    budget_exceed: '预算超支预警',
    budget_warning: '预算即将超支',
    low_usage: '经费使用率过低',
    high_usage: '经费使用率过高',
    not_arrived: '未到账预警'
  }
  return textMap[type] || type
}

const getTypeTagType = (type) => {
  const typeMap = {
    budget_exceed: 'danger',
    budget_warning: 'warning',
    low_usage: 'info',
    high_usage: 'warning',
    not_arrived: 'warning'
  }
  return typeMap[type] || 'info'
}

const getLevelText = (level) => {
  const textMap = {
    critical: '严重',
    warning: '警告',
    info: '提示'
  }
  return textMap[level] || level
}

const getLevelType = (level) => {
  const typeMap = {
    critical: 'danger',
    warning: 'warning',
    info: 'info'
  }
  return typeMap[level] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    pending: '待处理',
    handled: '已处理',
    ignored: '已忽略'
  }
  return textMap[status] || status
}

const getStatusType = (status) => {
  const typeMap = {
    pending: 'danger',
    handled: 'success',
    ignored: 'info'
  }
  return typeMap[status] || 'info'
}

const getProgressColor = (percentage) => {
  if (percentage < 60) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  if (percentage < 100) return '#f56c6c'
  return '#f56c6c'
}

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

// 生命周期
onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.warning-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.warning-card {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4);
  }
  50% {
    box-shadow: 0 0 0 10px rgba(245, 108, 108, 0);
  }
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 16px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.search-card {
  margin-bottom: 16px;
}

.search-form {
  margin-bottom: -18px;
}

.table-card {
  margin-bottom: 20px;
}

.amount-text {
  color: #e6a23c;
  font-weight: 500;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.rules-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
