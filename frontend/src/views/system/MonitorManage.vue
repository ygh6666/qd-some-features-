<template>
  <div class="monitor-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">系统监控</h2>
      <p class="page-desc">监控系统运行状态和性能指标</p>
    </div>

    <!-- 服务器状态卡片 -->
    <el-row :gutter="20" class="status-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="status-card">
          <div class="status-content">
            <div class="status-icon cpu">
              <el-icon :size="28"><Cpu /></el-icon>
            </div>
            <div class="status-info">
              <div class="status-label">CPU使用率</div>
              <div class="status-value">{{ serverInfo.cpuUsage }}%</div>
              <el-progress :percentage="serverInfo.cpuUsage" :show-text="false" :stroke-width="6" :color="getProgressColor(serverInfo.cpuUsage)" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="status-card">
          <div class="status-content">
            <div class="status-icon memory">
              <el-icon :size="28"><Coin /></el-icon>
            </div>
            <div class="status-info">
              <div class="status-label">内存使用率</div>
              <div class="status-value">{{ serverInfo.memoryUsage }}%</div>
              <el-progress :percentage="serverInfo.memoryUsage" :show-text="false" :stroke-width="6" :color="getProgressColor(serverInfo.memoryUsage)" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="status-card">
          <div class="status-content">
            <div class="status-icon disk">
              <el-icon :size="28"><Box /></el-icon>
            </div>
            <div class="status-info">
              <div class="status-label">磁盘使用率</div>
              <div class="status-value">{{ serverInfo.diskUsage }}%</div>
              <el-progress :percentage="serverInfo.diskUsage" :show-text="false" :stroke-width="6" :color="getProgressColor(serverInfo.diskUsage)" />
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="status-card">
          <div class="status-content">
            <div class="status-icon jvm">
              <el-icon :size="28"><Coffee /></el-icon>
            </div>
            <div class="status-info">
              <div class="status-label">JVM内存</div>
              <div class="status-value">{{ serverInfo.jvmUsage }}%</div>
              <el-progress :percentage="serverInfo.jvmUsage" :show-text="false" :stroke-width="6" :color="getProgressColor(serverInfo.jvmUsage)" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- 服务器信息 -->
      <el-col :xs="24" :lg="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>服务器信息</span>
              <el-button type="primary" link :icon="Refresh" @click="refreshServerInfo">刷新</el-button>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="服务器名称">{{ serverInfo.serverName }}</el-descriptions-item>
            <el-descriptions-item label="操作系统">{{ serverInfo.os }}</el-descriptions-item>
            <el-descriptions-item label="服务器IP">{{ serverInfo.ip }}</el-descriptions-item>
            <el-descriptions-item label="系统架构">{{ serverInfo.arch }}</el-descriptions-item>
            <el-descriptions-item label="CPU核心数">{{ serverInfo.cpuCores }} 核</el-descriptions-item>
            <el-descriptions-item label="总内存">{{ serverInfo.totalMemory }}</el-descriptions-item>
            <el-descriptions-item label="可用内存">{{ serverInfo.freeMemory }}</el-descriptions-item>
            <el-descriptions-item label="运行时长">{{ serverInfo.uptime }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- JVM信息 -->
      <el-col :xs="24" :lg="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>JVM信息</span>
              <el-button type="primary" link :icon="Refresh" @click="refreshJvmInfo">刷新</el-button>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="Java版本">{{ jvmInfo.javaVersion }}</el-descriptions-item>
            <el-descriptions-item label="Java厂商">{{ jvmInfo.javaVendor }}</el-descriptions-item>
            <el-descriptions-item label="JVM名称">{{ jvmInfo.jvmName }}</el-descriptions-item>
            <el-descriptions-item label="JVM版本">{{ jvmInfo.jvmVersion }}</el-descriptions-item>
            <el-descriptions-item label="启动时间">{{ jvmInfo.startTime }}</el-descriptions-item>
            <el-descriptions-item label="运行时长">{{ jvmInfo.runTime }}</el-descriptions-item>
            <el-descriptions-item label="堆内存最大">{{ jvmInfo.heapMax }}</el-descriptions-item>
            <el-descriptions-item label="堆内存已用">{{ jvmInfo.heapUsed }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <!-- 在线用户 -->
    <el-card class="online-card">
      <template #header>
        <div class="card-header">
          <span>在线用户 ({{ onlineUsers.length }}人)</span>
          <el-button type="danger" size="small" @click="handleForceLogoutAll">强制全部下线</el-button>
        </div>
      </template>
      <el-table :data="onlineUsers" stripe style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="department" label="所属科室" width="120" />
        <el-table-column prop="ip" label="登录IP" width="130" />
        <el-table-column prop="location" label="登录地点" width="120" />
        <el-table-column prop="browser" label="浏览器" width="120" />
        <el-table-column prop="os" label="操作系统" width="120" />
        <el-table-column prop="loginTime" label="登录时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleForceLogout(row)" :disabled="row.username === 'admin'">
              强制下线
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 缓存监控 -->
    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card class="cache-card">
          <template #header>
            <div class="card-header">
              <span>缓存信息</span>
              <el-button type="danger" size="small" @click="handleClearCache">清空缓存</el-button>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="缓存类型">{{ cacheInfo.type }}</el-descriptions-item>
            <el-descriptions-item label="Redis版本">{{ cacheInfo.version }}</el-descriptions-item>
            <el-descriptions-item label="运行模式">{{ cacheInfo.mode }}</el-descriptions-item>
            <el-descriptions-item label="连接客户端数">{{ cacheInfo.clients }}</el-descriptions-item>
            <el-descriptions-item label="已用内存">{{ cacheInfo.usedMemory }}</el-descriptions-item>
            <el-descriptions-item label="内存峰值">{{ cacheInfo.peakMemory }}</el-descriptions-item>
            <el-descriptions-item label="Key数量">{{ cacheInfo.keys }}</el-descriptions-item>
            <el-descriptions-item label="运行时长">{{ cacheInfo.uptime }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card class="cache-card">
          <template #header>
            <div class="card-header">
              <span>缓存键名列表</span>
              <el-input v-model="cacheKeySearch" placeholder="搜索键名" style="width: 200px" :prefix-icon="Search" clearable />
            </div>
          </template>
          <div class="cache-key-list">
            <div v-for="key in filteredCacheKeys" :key="key" class="cache-key-item">
              <span class="key-name">{{ key }}</span>
              <el-button type="danger" link size="small" @click="handleDeleteCacheKey(key)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search, Cpu, Coin, Box, Coffee } from '@element-plus/icons-vue'
import { getServerInfo, getJvmInfo, getCacheInfo, getCacheKeys, deleteCacheKey, clearCache, getOnlineUsers, forceLogout, forceLogoutAll } from '@/api/system'

const cacheKeySearch = ref('')

const serverInfo = reactive({
  serverName: '-', os: '-', ip: '-', arch: '-', cpuCores: 0,
  cpuUsage: 0, totalMemory: '-', freeMemory: '-', memoryUsage: 0, diskUsage: 0, jvmUsage: 0, uptime: '-'
})

const jvmInfo = reactive({
  javaVersion: '-', javaVendor: '-', jvmName: '-', jvmVersion: '-',
  startTime: '-', runTime: '-', heapMax: '-', heapUsed: '-', jvmUsage: 0
})

const cacheInfo = reactive({
  type: 'Redis', version: '-', mode: '-', clients: 0,
  usedMemory: '-', peakMemory: '-', keys: 0, uptime: '-'
})

const cacheKeys = ref([])
const onlineUsers = ref([])

const filteredCacheKeys = computed(() => {
  if (!cacheKeySearch.value) return cacheKeys.value
  return cacheKeys.value.filter(key => key.includes(cacheKeySearch.value))
})

const loadServerInfo = async () => {
  try {
    const res = await getServerInfo()
    const data = res.data || {}
    Object.assign(serverInfo, data)
    // jvmUsage comes from jvm endpoint
  } catch (e) { console.error(e) }
}

const loadJvmInfo = async () => {
  try {
    const res = await getJvmInfo()
    const data = res.data || {}
    Object.assign(jvmInfo, data)
    serverInfo.jvmUsage = data.jvmUsage || 0
  } catch (e) { console.error(e) }
}

const loadCacheInfo = async () => {
  try {
    const res = await getCacheInfo()
    Object.assign(cacheInfo, res.data || {})
  } catch (e) { console.error(e) }
}

const loadCacheKeys = async () => {
  try {
    const res = await getCacheKeys('*')
    cacheKeys.value = res.data || []
  } catch (e) { console.error(e) }
}

const loadOnlineUsers = async () => {
  try {
    const res = await getOnlineUsers()
    onlineUsers.value = res.data || []
  } catch (e) { console.error(e) }
}

const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#f56c6c'
  if (percentage >= 60) return '#e6a23c'
  return '#67c23a'
}

const refreshServerInfo = async () => { await loadServerInfo(); ElMessage.success('服务器信息已刷新') }
const refreshJvmInfo = async () => { await loadJvmInfo(); ElMessage.success('JVM信息已刷新') }

const handleForceLogout = (row) => {
  ElMessageBox.confirm(`确定要强制用户"${row.name}"下线吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await forceLogout(row.tokenId); ElMessage.success('已强制下线'); loadOnlineUsers() } catch (e) { console.error(e) }
    }).catch(() => {})
}

const handleForceLogoutAll = () => {
  ElMessageBox.confirm('确定要强制所有用户下线吗？', '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await forceLogoutAll(); ElMessage.success('已强制全部下线'); loadOnlineUsers() } catch (e) { console.error(e) }
    }).catch(() => {})
}

const handleClearCache = () => {
  ElMessageBox.confirm('确定要清空所有缓存吗？', '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await clearCache(); ElMessage.success('缓存已清空'); loadCacheKeys(); loadCacheInfo() } catch (e) { console.error(e) }
    }).catch(() => {})
}

const handleDeleteCacheKey = (key) => {
  ElMessageBox.confirm(`确定要删除缓存"${key}"吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      try { await deleteCacheKey(key); ElMessage.success('删除成功'); loadCacheKeys() } catch (e) { console.error(e) }
    }).catch(() => {})
}

onMounted(() => { loadServerInfo(); loadJvmInfo(); loadCacheInfo(); loadCacheKeys(); loadOnlineUsers() })
</script>

<style scoped>
.monitor-container { padding: 0; }
.page-header { margin-bottom: 20px; }
.page-title { font-size: 20px; font-weight: 600; color: #1a3a5f; margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: #909399; margin: 0; }

.status-row { margin-bottom: 20px; }
.status-row .el-col { margin-bottom: 20px; }

.status-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.status-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.status-icon.cpu { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.status-icon.memory { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.status-icon.disk { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.status-icon.jvm { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

.status-info { flex: 1; }
.status-label { font-size: 13px; color: #909399; margin-bottom: 4px; }
.status-value { font-size: 24px; font-weight: 600; color: #1a3a5f; margin-bottom: 8px; }

.info-card, .online-card, .cache-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1a3a5f;
}

.cache-key-list {
  max-height: 300px;
  overflow-y: auto;
}

.cache-key-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 6px;
  margin-bottom: 8px;
  background: #f8fafc;
}

.cache-key-item:hover { background: #f0f7ff; }

.key-name {
  font-size: 13px;
  color: #606266;
  font-family: monospace;
}
</style>
