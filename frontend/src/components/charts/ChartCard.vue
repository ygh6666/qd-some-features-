<template>
  <el-card class="chart-card">
    <template #header>
      <div class="card-header">
        <span class="header-title">{{ title }}</span>
        <slot name="header-extra"></slot>
      </div>
    </template>
    <div class="chart-container" :style="{ height: height + 'px' }">
      <v-chart
        v-if="option"
        :option="option"
        :autoresize="true"
        class="chart"
      />
      <el-empty v-else description="暂无数据" />
    </div>
  </el-card>
</template>

<script setup>
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'

use([
  CanvasRenderer,
  PieChart,
  BarChart,
  LineChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

defineProps({
  title: {
    type: String,
    default: ''
  },
  option: {
    type: Object,
    default: null
  },
  height: {
    type: Number,
    default: 300
  }
})
</script>

<style scoped>
.chart-card {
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

.chart-container {
  width: 100%;
}

.chart {
  width: 100%;
  height: 100%;
}
</style>
