<template>
  <div class="table-container">
    <table class="grade-table">
      <thead>
        <tr>
          <th width="80">
            <input
              type="checkbox"
              v-model="selectAll"
              @change="handleSelectAll"
            >
          </th>
          <th>学号</th>
          <th>姓名</th>
          <th>课程名称</th>
          <th>成绩</th>
          <th>学期</th>
          <th>学年</th>
          <th>状态</th>
          <th width="120">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="grades.length === 0">
          <td :colspan="9" class="empty-state">
            <div class="empty-content">
              <i class="fa-solid fa-inbox"></i>
              <p>暂无成绩数据</p>
            </div>
          </td>
        </tr>
        <tr v-for="grade in grades" :key="grade.id" :class="{ 'selected': selectedIds.includes(grade.id) }">
          <td>
            <input
              type="checkbox"
              :value="grade.id"
              v-model="selectedIds"
              @change="handleSelectionChange"
            >
          </td>
          <td>{{ grade.studentNumber }}</td>
          <td>{{ grade.studentName }}</td>
          <td>{{ grade.courseName }}</td>
          <td>
            <span :class="getScoreClass(grade.score)">
              {{ grade.score }}
            </span>
          </td>
          <td>{{ grade.semester }}</td>
          <td>{{ grade.academicYear }}</td>
          <td>
            <span :class="['status-badge', getPassStatus(grade.score)]">
              {{ grade.score >= 60 ? '及格' : '不及格' }}
            </span>
          </td>
          <td>
            <div class="action-buttons">
              <button class="btn-edit" @click="$emit('edit', grade)" title="编辑">
                <i class="fa-solid fa-pen"></i>
              </button>
              <button class="btn-delete" @click="$emit('delete', grade)" title="删除">
                <i class="fa-solid fa-trash"></i>
              </button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  grades: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['select-change', 'edit', 'delete'])

const selectedIds = ref([])
const selectAll = ref(false)

// 监听数据变化，清空选择
watch(() => props.grades, () => {
  selectedIds.value = []
  selectAll.value = false
})

// 全选/取消全选
const handleSelectAll = () => {
  if (selectAll.value) {
    selectedIds.value = props.grades.map(g => g.id)
  } else {
    selectedIds.value = []
  }
  emit('select-change', selectedIds.value)
}

// 选择变化
const handleSelectionChange = () => {
  selectAll.value = selectedIds.value.length === props.grades.length && props.grades.length > 0
  emit('select-change', selectedIds.value)
}

// 清空选择
const clearSelection = () => {
  selectedIds.value = []
  selectAll.value = false
}

// 获取成绩样式
const getScoreClass = (score) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取及格状态
const getPassStatus = (score) => {
  return score >= 60 ? 'pass' : 'fail'
}

defineExpose({
  clearSelection
})
</script>

<style scoped>
.table-container {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.grade-table {
  width: 100%;
  border-collapse: collapse;
}

.grade-table thead {
  background: #F5F5F7;
}

.grade-table th {
  padding: 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.grade-table td {
  padding: 16px;
  border-top: 1px solid var(--border-color);
  font-size: 14px;
  color: var(--text-main);
}

.grade-table tbody tr {
  transition: background-color 0.2s;
}

.grade-table tbody tr:hover {
  background: #F5F5F7;
}

.grade-table tbody tr.selected {
  background: rgba(0, 113, 227, 0.05);
}

.grade-table input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.empty-state {
  padding: 60px 20px !important;
}

.empty-content {
  text-align: center;
  color: var(--text-secondary);
}

.empty-content i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-content p {
  font-size: 16px;
  margin: 0;
}

/* 成绩样式 */
.score-excellent {
  color: #34C759;
  font-weight: 600;
}

.score-good {
  color: #0071E3;
  font-weight: 600;
}

.score-pass {
  color: #FF9F0A;
  font-weight: 500;
}

.score-fail {
  color: #FF3B30;
  font-weight: 600;
}

/* 状态徽章 */
.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 99px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.pass {
  background: rgba(52, 199, 89, 0.1);
  color: #34C759;
}

.status-badge.fail {
  background: rgba(255, 59, 48, 0.1);
  color: #FF3B30;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 8px;
}

.btn-edit,
.btn-delete {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: var(--radius-s);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.btn-edit {
  background: rgba(0, 113, 227, 0.1);
  color: var(--primary);
}

.btn-edit:hover {
  background: var(--primary);
  color: white;
}

.btn-delete {
  background: rgba(255, 59, 48, 0.1);
  color: var(--danger);
}

.btn-delete:hover {
  background: var(--danger);
  color: white;
}
</style>
