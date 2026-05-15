<template>
  <div class="dashboard-wrapper">
    <DashboardOverview v-if="page === 'overview'" />
    <DashboardStatistics v-else-if="page === 'statistics'" />
    <DashboardTodo v-else-if="page === 'todo'" />
    <DashboardTeam v-else-if="page === 'team'" />
    <DashboardCalendar v-else-if="page === 'calendar'" />
    <DashboardNotice v-else-if="page === 'notice'" />
    <DashboardQuick v-else-if="page === 'quick'" />
    <DashboardOverview v-else />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import DashboardOverview from './DashboardOverview.vue'
import DashboardStatistics from './DashboardStatistics.vue'
import DashboardTodo from './DashboardTodo.vue'
import DashboardTeam from './DashboardTeam.vue'
import DashboardCalendar from './DashboardCalendar.vue'
import DashboardNotice from './DashboardNotice.vue'
import DashboardQuick from './DashboardQuick.vue'

const route = useRoute()
const page = computed(() => route.params.page || 'overview')
</script>

<style scoped>
.dashboard-wrapper {
  width: 100%;
  height: 100%;
}
</style>
