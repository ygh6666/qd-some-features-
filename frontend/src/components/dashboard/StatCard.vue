<template>
  <el-card class="stat-card" :body-style="{ padding: '20px' }">
    <div class="stat-card-content">
      <div class="stat-icon" :style="{ backgroundColor: iconBgColor }">
        <el-icon :size="28" :color="iconColor">
          <component :is="icon" />
        </el-icon>
      </div>
      <div class="stat-info">
        <div class="stat-value">
          <span class="value-number">{{ displayValue }}</span>
          <span v-if="unit" class="value-unit">{{ unit }}</span>
        </div>
        <div class="stat-label">{{ label }}</div>
        <div v-if="trend !== undefined" class="stat-trend" :class="trendClass">
          <el-icon :size="14">
            <CaretTop v-if="trend > 0" />
            <CaretBottom v-else-if="trend < 0" />
            <Minus v-else />
          </el-icon>
          <span>{{ Math.abs(trend) }}%</span>
          <span class="trend-text">较上期</span>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed, ref, onMounted, watch } from 'vue'
import { CaretTop, CaretBottom, Minus } from '@element-plus/icons-vue'

const props = defineProps({
  icon: {
    type: Object,
    required: true
  },
  iconColor: {
    type: String,
    default: '#2c80ff'
  },
  iconBgColor: {
    type: String,
    default: 'rgba(44, 128, 255, 0.1)'
  },
  value: {
    type: [Number, String],
    default: 0
  },
  label: {
    type: String,
    required: true
  },
  unit: {
    type: String,
    default: ''
  },
  trend: {
    type: Number,
    default: undefined
  },
  animate: {
    type: Boolean,
    default: true
  }
})

const displayValue = ref(0)

const trendClass = computed(() => {
  if (props.trend > 0) return 'trend-up'
  if (props.trend < 0) return 'trend-down'
  return 'trend-flat'
})

const animateValue = (target) => {
  if (!props.animate || typeof target !== 'number') {
    displayValue.value = target
    return
  }

  const duration = 1000
  const startTime = Date.now()
  const startValue = 0

  const step = () => {
    const currentTime = Date.now()
    const progress = Math.min((currentTime - startTime) / duration, 1)
    const easeProgress = 1 - Math.pow(1 - progress, 3)
    displayValue.value = Math.floor(startValue + (target - startValue) * easeProgress)

    if (progress < 1) {
      requestAnimationFrame(step)
    } else {
      displayValue.value = target
    }
  }

  requestAnimationFrame(step)
}

onMounted(() => {
  animateValue(props.value)
})

watch(
  () => props.value,
  (newVal) => {
    animateValue(newVal)
  }
)
</script>

<style scoped>
.stat-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-card-content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.value-number {
  font-size: 28px;
  font-weight: 600;
  color: #1a3a5f;
  line-height: 1.2;
}

.value-unit {
  font-size: 14px;
  color: #909399;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-top: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  margin-top: 8px;
}

.trend-up {
  color: #67c23a;
}

.trend-down {
  color: #f56c6c;
}

.trend-flat {
  color: #909399;
}

.trend-text {
  color: #909399;
  margin-left: 4px;
}
</style>
