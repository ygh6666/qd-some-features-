<template>
  <el-card class="todo-card">
    <template #header>
      <div class="card-header">
        <span class="header-title">{{ title }}</span>
        <el-badge :value="todoList.length" :hidden="todoList.length === 0" type="danger">
          <el-button type="primary" link @click="$emit('viewAll')">
            查看全部
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </el-badge>
      </div>
    </template>
    <div class="todo-container">
      <div
        v-for="item in todoList"
        :key="item.id"
        class="todo-item"
        @click="handleClick(item)"
      >
        <div class="todo-left">
          <div class="todo-type" :style="{ backgroundColor: getTypeColor(item.type) }">
            <el-icon :size="16">
              <component :is="getTypeIcon(item.type)" />
            </el-icon>
          </div>
          <div class="todo-info">
            <div class="todo-title">{{ item.title }}</div>
            <div class="todo-meta">
              <span class="todo-source">{{ item.source }}</span>
              <span class="todo-time">{{ item.time }}</span>
            </div>
          </div>
        </div>
        <div class="todo-right">
          <el-tag
            :type="getPriorityType(item.priority)"
            size="small"
            effect="light"
          >
            {{ getPriorityText(item.priority) }}
          </el-tag>
          <el-icon class="arrow-icon"><ArrowRight /></el-icon>
        </div>
      </div>
      <el-empty v-if="!todoList || todoList.length === 0" description="暂无待办事项" />
    </div>
  </el-card>
</template>

<script setup>
import { markRaw } from 'vue'
import {
  ArrowRight, Document, Money, Trophy, Stamp,
  Edit, Checked, Bell
} from '@element-plus/icons-vue'

defineProps({
  title: {
    type: String,
    default: '待办事项'
  },
  todoList: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['viewAll', 'click'])

const typeConfig = {
  project: { color: '#2c80ff', icon: markRaw(Document) },
  fund: { color: '#67c23a', icon: markRaw(Money) },
  achievement: { color: '#e6a23c', icon: markRaw(Trophy) },
  ethics: { color: '#909399', icon: markRaw(Stamp) },
  review: { color: '#f56c6c', icon: markRaw(Checked) },
  change: { color: '#9c27b0', icon: markRaw(Edit) },
  notice: { color: '#00bcd4', icon: markRaw(Bell) },
  default: { color: '#909399', icon: markRaw(Document) }
}

const getTypeColor = (type) => {
  return typeConfig[type]?.color || typeConfig.default.color
}

const getTypeIcon = (type) => {
  return typeConfig[type]?.icon || typeConfig.default.icon
}

const getPriorityType = (priority) => {
  const typeMap = {
    high: 'danger',
    medium: 'warning',
    low: 'info'
  }
  return typeMap[priority] || 'info'
}

const getPriorityText = (priority) => {
  const textMap = {
    high: '紧急',
    medium: '一般',
    low: '普通'
  }
  return textMap[priority] || '普通'
}

const handleClick = (item) => {
  emit('click', item)
}
</script>

<style scoped>
.todo-card {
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

.todo-container {
  max-height: 400px;
  overflow-y: auto;
}

.todo-container::-webkit-scrollbar {
  width: 4px;
}

.todo-container::-webkit-scrollbar-thumb {
  background-color: #dcdfe6;
  border-radius: 2px;
}

.todo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 8px;
  background: #f8fafc;
}

.todo-item:last-child {
  margin-bottom: 0;
}

.todo-item:hover {
  background: #f0f7ff;
}

.todo-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.todo-type {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.todo-info {
  flex: 1;
  min-width: 0;
}

.todo-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.todo-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}

.todo-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.arrow-icon {
  color: #c0c4cc;
  transition: all 0.3s;
}

.todo-item:hover .arrow-icon {
  color: #2c80ff;
  transform: translateX(4px);
}
</style>
