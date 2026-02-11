<template>
  <div class="stats-grid">
    <div class="stat-card">
      <div class="stat-header">
        <span class="stat-label">学生总数</span>
        <div class="stat-icon" style="background: rgba(0, 113, 227, 0.1); color: var(--primary);">
          <i class="fa-solid fa-users"></i>
        </div>
      </div>
      <div class="stat-value">{{ totalStudents }}</div>
    </div>

    <div class="stat-card">
      <div class="stat-header">
        <span class="stat-label">男生</span>
        <div class="stat-icon" style="background: rgba(0, 113, 227, 0.1); color: var(--primary);">
          <i class="fa-solid fa-person"></i>
        </div>
      </div>
      <div class="stat-value">{{ maleCount }}</div>
    </div>

    <div class="stat-card">
      <div class="stat-header">
        <span class="stat-label">女生</span>
        <div class="stat-icon" style="background: rgba(255, 105, 180, 0.1); color: #FF69B4;">
          <i class="fa-solid fa-person-dress"></i>
        </div>
      </div>
      <div class="stat-value">{{ femaleCount }}</div>
    </div>

    <div class="stat-card">
      <div class="stat-header">
        <span class="stat-label">班级数</span>
        <div class="stat-icon" style="background: rgba(52, 199, 89, 0.1); color: var(--success);">
          <i class="fa-solid fa-school"></i>
        </div>
      </div>
      <div class="stat-value">{{ classCount }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  students: {
    type: Array,
    default: () => []
  },
  classCount: {
    type: Number,
    default: 0
  }
})

const totalStudents = computed(() => {
  return props.students.length.toLocaleString()
})

const maleCount = computed(() => {
  return props.students.filter(s => s.gender === '男').length.toLocaleString()
})

const femaleCount = computed(() => {
  return props.students.filter(s => s.gender === '女').length.toLocaleString()
})
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: var(--bg-card);
  padding: 20px;
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 120px;
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-main);
  margin-top: 10px;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}
</style>
