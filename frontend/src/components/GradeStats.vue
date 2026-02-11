<template>
  <div class="stats-grid">
    <div class="stat-card">
      <div class="stat-icon" style="background: rgba(0, 113, 227, 0.1);">
        <i class="fa-solid fa-book" style="color: var(--primary);"></i>
      </div>
      <div class="stat-content">
        <div class="stat-value">{{ totalGrades }}</div>
        <div class="stat-label">总记录数</div>
      </div>
    </div>

    <div class="stat-card">
      <div class="stat-icon" style="background: rgba(52, 199, 89, 0.1);">
        <i class="fa-solid fa-chart-line" style="color: var(--success);"></i>
      </div>
      <div class="stat-content">
        <div class="stat-value">{{ averageScore }}</div>
        <div class="stat-label">平均分</div>
      </div>
    </div>

    <div class="stat-card">
      <div class="stat-icon" style="background: rgba(255, 159, 10, 0.1);">
        <i class="fa-solid fa-trophy" style="color: var(--warning);"></i>
      </div>
      <div class="stat-content">
        <div class="stat-value">{{ highestScore }}</div>
        <div class="stat-label">最高分</div>
      </div>
    </div>

    <div class="stat-card">
      <div class="stat-icon" style="background: rgba(52, 199, 89, 0.1);">
        <i class="fa-solid fa-check-circle" style="color: var(--success);"></i>
      </div>
      <div class="stat-content">
        <div class="stat-value">{{ passRate }}%</div>
        <div class="stat-label">及格率</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  grades: {
    type: Array,
    default: () => []
  }
})

// 总记录数
const totalGrades = computed(() => props.grades.length)

// 平均分
const averageScore = computed(() => {
  if (props.grades.length === 0) return '0.0'
  const sum = props.grades.reduce((acc, g) => acc + (g.score || 0), 0)
  return (sum / props.grades.length).toFixed(1)
})

// 最高分
const highestScore = computed(() => {
  if (props.grades.length === 0) return '0'
  return Math.max(...props.grades.map(g => g.score || 0))
})

// 及格率
const passRate = computed(() => {
  if (props.grades.length === 0) return 0
  const passCount = props.grades.filter(g => g.score >= 60).length
  return ((passCount / props.grades.length) * 100).toFixed(1)
})
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-main);
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}
</style>
