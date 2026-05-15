<template>
  <div class="log-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">系统日志</h2>
      <p class="page-desc">查看系统操作日志和登录记录</p>
    </div>

    <!-- 日志类型切换 -->
    <el-tabs v-model="activeTab" class="log-tabs">
      <el-tab-pane label="操作日志" name="operation">
        <!-- 搜索筛选 -->
        <el-card class="filter-card">
          <el-form :model="operationFilter" inline class="filter-form">
            <el-form-item label="操作人">
              <el-input v-model="operationFilter.operator" placeholder="请输入操作人" clearable style="width: 140px" />
            </el-form-item>
            <el-form-item label="操作模块">
              <el-select v-model="operationFilter.module" placeholder="全部模块" clearable style="width: 140px">
                <el-option label="项目管理" value="project" />
                <el-option label="经费管理" value="fund" />
                <el-option label="成果管理" value="achievement" />
                <el-option label="伦理审查" value="ethics" />
                <el-option label="系统管理" value="system" />
              </el-select>
            </el-form-item>
            <el-form-item label="操作类型">
              <el-select v-model="operationFilter.type" placeholder="全部类型" clearable style="width: 140px">
                <el-option label="新增" value="create" />
                <el-option label="修改" value="update" />
                <el-option label="删除" value="delete" />
                <el-option label="查询" value="query" />
                <el-option label="导出" value="export" />
                <el-option label="提交" value="submit" />
                <el-option label="审核" value="review" />
                <el-option label="保存草稿" value="draft" />
                <el-option label="归档" value="archive" />
                <el-option label="发送提醒" value="remind" />
                <el-option label="终止" value="terminate" />
              </el-select>
            </el-form-item>
            <el-form-item label="操作状态">
              <el-select v-model="operationFilter.status" placeholder="全部状态" clearable style="width: 120px">
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item label="操作时间">
              <el-date-picker
                v-model="operationFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 240px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleSearchOperation">搜索</el-button>
              <el-button :icon="Refresh" @click="handleResetOperation">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 操作栏 -->
        <div class="action-bar">
          <el-button type="danger" :icon="Delete" @click="handleClearOperation">清空日志</el-button>
          <el-button :icon="Download" @click="handleExportOperation">导出</el-button>
        </div>

        <!-- 操作日志表格 -->
        <el-card class="table-card">
          <el-table :data="operationLogList" stripe style="width: 100%">
            <el-table-column type="index" label="序号" width="80" :index="(index) => (operationPagination.page - 1) * operationPagination.pageSize + index + 1" />
            <el-table-column prop="module" label="操作模块" width="100">
              <template #default="{ row }">
                <el-tag size="small">{{ getModuleText(row.module) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="操作类型" width="130">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)" size="small">{{ getTypeText(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="操作描述" min-width="200" show-overflow-tooltip />
            <el-table-column prop="operator" label="操作人" width="100" />
            <el-table-column prop="ip" label="IP地址" width="130" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="操作时间" width="170" />
            <el-table-column label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-container">
            <el-pagination
              v-model:current-page="operationPagination.page"
              v-model:page-size="operationPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="operationPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleOperSizeChange"
              @current-change="handleOperPageChange"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="登录日志" name="login">
        <!-- 搜索筛选 -->
        <el-card class="filter-card">
          <el-form :model="loginFilter" inline class="filter-form">
            <el-form-item label="用户名">
              <el-input v-model="loginFilter.username" placeholder="请输入用户名" clearable style="width: 140px" />
            </el-form-item>
            <el-form-item label="IP地址">
              <el-input v-model="loginFilter.ip" placeholder="请输入IP地址" clearable style="width: 140px" />
            </el-form-item>
            <el-form-item label="登录状态">
              <el-select v-model="loginFilter.status" placeholder="全部状态" clearable style="width: 120px">
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item label="登录时间">
              <el-date-picker
                v-model="loginFilter.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 240px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleSearchLogin">搜索</el-button>
              <el-button :icon="Refresh" @click="handleResetLogin">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 操作栏 -->
        <div class="action-bar">
          <el-button type="danger" :icon="Delete" @click="handleClearLogin">清空日志</el-button>
          <el-button :icon="Download" @click="handleExportLogin">导出</el-button>
        </div>

        <!-- 登录日志表格 -->
        <el-card class="table-card">
          <el-table :data="loginLogList" stripe style="width: 100%">
            <el-table-column type="index" label="序号" width="80" :index="(index) => (loginPagination.page - 1) * loginPagination.pageSize + index + 1" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="ip" label="IP地址" width="130" />
            <el-table-column prop="location" label="登录地点" width="150" />
            <el-table-column prop="browser" label="浏览器" width="120" />
            <el-table-column prop="os" label="操作系统" width="120" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="message" label="提示信息" min-width="150" show-overflow-tooltip />
            <el-table-column prop="time" label="登录时间" width="170" />
          </el-table>

          <div class="pagination-container">
            <el-pagination
              v-model:current-page="loginPagination.page"
              v-model:page-size="loginPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="loginPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleLoginSizeChange"
              @current-change="handleLoginPageChange"
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="日志详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="日志ID">{{ currentLog?.id }}</el-descriptions-item>
        <el-descriptions-item label="操作模块">{{ getModuleText(currentLog?.module) }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ getTypeText(currentLog?.type) }}</el-descriptions-item>
        <el-descriptions-item label="操作状态">
          <el-tag :type="currentLog?.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentLog?.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentLog?.operator }}</el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentLog?.ip }}</el-descriptions-item>
        <el-descriptions-item label="操作时间" :span="2">{{ currentLog?.time }}</el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">{{ currentLog?.description }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input type="textarea" :rows="3" :model-value="currentLog?.params" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="返回结果" :span="2">
          <el-input type="textarea" :rows="3" :model-value="currentLog?.result" readonly />
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Delete, Download } from '@element-plus/icons-vue'
import { listOperLogs, getOperLog, clearOperLogs, exportOperLogs, listLoginLogs, clearLoginLogs, exportLoginLogs } from '@/api/system'
import * as XLSX from 'xlsx'

const activeTab = ref('operation')
const detailDialogVisible = ref(false)
const currentLog = ref(null)

const operationFilter = reactive({ operator: '', module: '', type: '', status: '', dateRange: [] })
const loginFilter = reactive({ username: '', ip: '', status: '', dateRange: [] })
const operationPagination = reactive({ page: 1, pageSize: 10, total: 0 })
const loginPagination = reactive({ page: 1, pageSize: 10, total: 0 })
const operationLogList = ref([])
const loginLogList = ref([])

const formatDateRange = (dateRange) => {
  if (!dateRange || dateRange.length !== 2) return { startTime: undefined, endTime: undefined }
  const fmt = (d) => { const dt = new Date(d); return dt.getFullYear() + '-' + String(dt.getMonth()+1).padStart(2,'0') + '-' + String(dt.getDate()).padStart(2,'0') }
  return { startTime: fmt(dateRange[0]) + ' 00:00:00', endTime: fmt(dateRange[1]) + ' 23:59:59' }
}

const loadOperationLogs = async () => {
  try {
    const { startTime, endTime } = formatDateRange(operationFilter.dateRange)
    const params = { page: operationPagination.page, pageSize: operationPagination.pageSize, operator: operationFilter.operator || undefined, module: operationFilter.module || undefined, type: operationFilter.type || undefined, status: operationFilter.status !== '' ? operationFilter.status : undefined, startTime, endTime }
    const res = await listOperLogs(params)
    operationLogList.value = res.data?.list || []
    operationPagination.total = res.data?.total || 0
  } catch (e) { console.error(e) }
}

const loadLoginLogs = async () => {
  try {
    const { startTime, endTime } = formatDateRange(loginFilter.dateRange)
    const params = { page: loginPagination.page, pageSize: loginPagination.pageSize, username: loginFilter.username || undefined, ip: loginFilter.ip || undefined, status: loginFilter.status !== '' ? loginFilter.status : undefined, startTime, endTime }
    const res = await listLoginLogs(params)
    loginLogList.value = res.data?.list || []
    loginPagination.total = res.data?.total || 0
  } catch (e) { console.error(e) }
}

const getModuleText = (module) => ({
  project: '项目管理', fund: '经费管理', achievement: '成果管理',
  ethics: '伦理审查', system: '系统管理', auth: '认证授权', notice: '消息通知'
})[module] || module

const getTypeText = (type) => {
  const map = {
    // 基础操作
    create: '新增', update: '修改', delete: '删除', query: '查询', export: '导出',
    draft: '保存草稿', submit: '提交', review: '审核', archive: '归档', remind: '发送提醒',
    terminate: '终止项目',
    // 项目管理
    'change-create': '新增变更', 'change-review': '审核变更',
    'midterm-create': '新增中期检查', 'midterm-review': '审核中期检查',
    'finish-create': '新增结题申请', 'finish-review': '审核结题申请',
    'report-create': '新增报告', 'report-update': '修改报告', 'report-submit': '提交报告', 'report-review': '审核报告',
    'doc-upload': '上传文档', 'doc-delete': '删除文档',
    'member-add': '添加成员', 'member-remove': '移除成员',
    'ethics-feedback': '伦理审查反馈',
    // 经费管理
    'budget-create': '新增预算', 'budget-update': '修改预算', 'budget-delete': '删除预算',
    'budget-submit': '提交预算', 'budget-review': '审核预算',
    'budget-adjust': '预算调整', 'budget-adjust-review': '审核预算调整',
    'arrival-create': '新增到账', 'arrival-update': '修改到账', 'arrival-delete': '删除到账', 'arrival-confirm': '确认到账',
    'reimbursement-create': '新增报销', 'reimbursement-update': '修改报销', 'reimbursement-delete': '删除报销',
    'reimbursement-submit': '提交报销', 'reimbursement-review': '审核报销',
    'attachment-upload': '上传附件', 'attachment-delete': '删除附件',
    'warning-handle': '处理预警', 'warning-ignore': '忽略预警', 'warning-rule-update': '修改预警规则',
    // 成果管理
    'link-project': '关联项目', 'unlink-project': '取消关联',
    // 伦理审查
    'application-submit': '提交申请', 'application-draft': '保存申请草稿',
    'application-update': '修改申请', 'application-delete': '删除申请',
    'application-upload': '上传申请文件',
    'precheck-submit': '提交预审', 'assign-task': '分配任务',
    'review-draft': '保存审核草稿', 'review-submit': '提交审核意见',
    'decision-make': '做出伦理决定',
    'certificate-generate': '生成证书', 'certificate-revoke': '撤销证书',
    'committee-change-role': '修改委员角色', 'committee-add': '添加委员',
    'committee-remove': '移除委员', 'committee-update': '修改委员',
    'archive-project': '归档项目',
    // 通知
    'research-manager-notify': '通知科研管理员'
  }
  return map[type] || type
}

const getTypeTagType = (type) => {
  const suffix = type.split('-').pop()
  const tagMap = {
    create: '', update: 'warning', delete: 'danger', query: 'info', export: '',
    draft: 'info', submit: 'primary', review: 'warning', archive: 'info', remind: 'warning',
    terminate: 'danger', upload: 'success', remove: 'danger', add: 'success', confirm: 'success',
    adjust: 'warning', handle: 'warning', ignore: 'info', notify: 'primary', make: 'primary',
    generate: 'success', revoke: 'danger', link: 'success', unlink: 'warning', feedback: 'info'
  }
  return tagMap[suffix] || 'info'
}

const handleSearchOperation = () => { operationPagination.page = 1; loadOperationLogs() }
const handleResetOperation = () => { Object.assign(operationFilter, { operator: '', module: '', type: '', status: '', dateRange: [] }); operationPagination.page = 1; loadOperationLogs() }
const handleClearOperation = () => {
  ElMessageBox.confirm('确定要清空所有操作日志吗？此操作不可恢复！', '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => { try { await clearOperLogs(); ElMessage.success('清空成功'); loadOperationLogs() } catch (e) { console.error(e) } }).catch(() => {})
}
const handleOperSizeChange = (size) => { operationPagination.pageSize = size; loadOperationLogs() }
const handleOperPageChange = (page) => { operationPagination.page = page; loadOperationLogs() }
const handleExportOperation = async () => {
  try {
    const { startTime, endTime } = formatDateRange(operationFilter.dateRange)
    const params = {
      operator: operationFilter.operator || undefined,
      module: operationFilter.module || undefined,
      type: operationFilter.type || undefined,
      status: operationFilter.status !== '' ? operationFilter.status : undefined,
      startTime, endTime
    }
    const res = await exportOperLogs(params)
    const data = (res.data || []).map(row => ({
      '序号': row.id,
      '操作模块': getModuleText(row.module),
      '操作类型': getTypeText(row.type),
      '操作描述': row.description,
      '操作人': row.operator,
      'IP地址': row.ip,
      '操作状态': row.status === 1 ? '成功' : '失败',
      '操作时间': row.time
    }))
    const ws = XLSX.utils.json_to_sheet(data)
    ws['!cols'] = [{ wch: 8 }, { wch: 12 }, { wch: 16 }, { wch: 30 }, { wch: 12 }, { wch: 16 }, { wch: 10 }, { wch: 20 }]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '操作日志')
    XLSX.writeFile(wb, `操作日志_${new Date().toISOString().slice(0, 10)}.xlsx`)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

const handleSearchLogin = () => { loginPagination.page = 1; loadLoginLogs() }
const handleResetLogin = () => { Object.assign(loginFilter, { username: '', ip: '', status: '', dateRange: [] }); loginPagination.page = 1; loadLoginLogs() }
const handleClearLogin = () => {
  ElMessageBox.confirm('确定要清空所有登录日志吗？此操作不可恢复！', '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => { try { await clearLoginLogs(); ElMessage.success('清空成功'); loadLoginLogs() } catch (e) { console.error(e) } }).catch(() => {})
}
const handleLoginSizeChange = (size) => { loginPagination.pageSize = size; loadLoginLogs() }
const handleLoginPageChange = (page) => { loginPagination.page = page; loadLoginLogs() }
const handleExportLogin = async () => {
  try {
    const { startTime, endTime } = formatDateRange(loginFilter.dateRange)
    const params = {
      username: loginFilter.username || undefined,
      ip: loginFilter.ip || undefined,
      status: loginFilter.status !== '' ? loginFilter.status : undefined,
      startTime, endTime
    }
    const res = await exportLoginLogs(params)
    const data = (res.data || []).map(row => ({
      '序号': row.id,
      '用户名': row.username,
      '姓名': row.name,
      'IP地址': row.ip,
      '登录地点': row.location,
      '浏览器': row.browser,
      '操作系统': row.os,
      '登录状态': row.status === 1 ? '成功' : '失败',
      '提示信息': row.message,
      '登录时间': row.time
    }))
    const ws = XLSX.utils.json_to_sheet(data)
    ws['!cols'] = [{ wch: 8 }, { wch: 14 }, { wch: 10 }, { wch: 16 }, { wch: 12 }, { wch: 14 }, { wch: 14 }, { wch: 10 }, { wch: 24 }, { wch: 20 }]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '登录日志')
    XLSX.writeFile(wb, `登录日志_${new Date().toISOString().slice(0, 10)}.xlsx`)
    ElMessage.success('导出成功')
  } catch (e) {
    console.error(e)
    ElMessage.error('导出失败')
  }
}

const handleViewDetail = async (row) => {
  try { const res = await getOperLog(row.id); currentLog.value = res.data || row } catch (e) { currentLog.value = row }
  detailDialogVisible.value = true
}

onMounted(() => { loadOperationLogs(); loadLoginLogs() })
</script>

<style scoped>
.log-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.log-tabs :deep(.el-tabs__header) { margin-bottom: 16px; }

.filter-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.filter-form { display: flex; flex-wrap: wrap; gap: 8px; }
.filter-form .el-form-item { margin-bottom: 0; margin-right: 16px; }

.action-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.table-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 0 0;
}
</style>
