<template>
  <el-card class="timeline-card">
    <template #header>
      <div class="card-header">
        <span class="header-title">{{ title }}</span>
        <el-button type="primary" link @click="$emit('viewAll')">
          查看全部
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </template>
    <div class="timeline-container">
      <el-timeline>
        <el-timeline-item
          v-for="item in timelineData"
          :key="item.id"
          :timestamp="item.time"
          :type="getStatusType(item.status)"
          :hollow="item.status === 'pending'"
          placement="top"
        >
          <div class="timeline-content">
            <div class="timeline-header">
              <span class="project-name">{{ item.projectName }}</span>
              <el-tag :type="getStatusTagType(item.status)" size="small">
                {{ getStatusText(item.status) }}
              </el-tag>
            </div>
            <div class="timeline-desc">{{ item.description }}</div>
            <div class="timeline-footer">
              <span class="operator">
                <el-icon><User /></el-icon>
                {{ item.operator }}
              </span>
              <span v-if="item.action" class="action-link" @click="handleAction(item)">
                {{ item.action }}
              </span>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="!timelineData || timelineData.length === 0" description="暂无项目动态" />
    </div>
  </el-card>
</template>

<script setup>
import { ArrowRight, User } from '@element-plus/icons-vue'

defineProps({
  title: {
    type: String,
    default: '项目动态'
  },
  timelineData: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['viewAll', 'action'])

const getStatusType = (status) => {
  const typeMap = {
    completed: 'success',
    processing: 'primary',
    pending: 'info',
    warning: 'warning',
    rejected: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusTagType = (status) => {
  const typeMap = {
    completed: 'success',
    processing: '',
    pending: 'info',
    warning: 'warning',
    rejected: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    completed: '已完成',
    processing: '进行中',
    pending: '待处理',
    warning: '需关注',
    rejected: '已驳回'
  }
  return textMap[status] || status
}

const handleAction = (item) => {
  emit('action', item)
}
</script>

<style scoped>
.timeline-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a3a5f;
}

.timeline-container {
  max-height: 400px;
  overflow-y: auto;
  padding-right: 10px;
}

.timeline-container::-webkit-scrollbar {
  width: 4px;
}

.timeline-container::-webkit-scrollbar-thumb {
  background-color: #dcdfe6;
  border-radius: 2px;
}

.timeline-content {
  background: #f8fafc;
  padding: 12px 16px;
  border-radius: 8px;
  transition: all 0.3s;
}

.timeline-content:hover {
  background: #f0f7ff;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.project-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.timeline-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 8px;
}

.timeline-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
}

.operator {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
}

.action-link {
  color: #2c80ff;
  cursor: pointer;
}

.action-link:hover {
  text-decoration: underline;
}

:deep(.el-timeline-item__timestamp) {
  font-size: 12px;
  color: #909399;
}
</style>
