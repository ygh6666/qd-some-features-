<template>
  <el-card class="quick-action-card">
    <template #header>
      <div class="card-header">
        <span class="header-title">{{ title }}</span>
      </div>
    </template>
    <div class="action-grid">
      <div
        v-for="action in actions"
        :key="action.key"
        class="action-item"
        @click="handleAction(action)"
      >
        <div class="action-icon" :style="{ backgroundColor: action.bgColor || '#f0f7ff' }">
          <el-icon :size="24" :color="action.color || '#2c80ff'">
            <component :is="action.icon" />
          </el-icon>
        </div>
        <span class="action-text">{{ action.text }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '快捷操作'
  },
  actions: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['action'])

const handleAction = (action) => {
  emit('action', action)
}
</script>

<style scoped>
.quick-action-card {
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

.action-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 16px 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-item:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

.action-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.action-item:hover .action-icon {
  transform: scale(1.1);
}

.action-text {
  font-size: 13px;
  color: #606266;
  text-align: center;
}

@media (max-width: 768px) {
  .action-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
