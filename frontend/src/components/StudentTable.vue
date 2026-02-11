<template>
  <div class="table-container">
    <table>
      <thead>
        <tr>
          <th width="50">
            <input
              type="checkbox"
              @change="handleSelectAll"
              :checked="isAllSelected"
            >
          </th>
          <th>学生信息</th>
          <th>学号</th>
          <th>专业</th>
          <th>班级</th>
          <th>电话</th>
          <th>状态</th>
          <th style="text-align: right;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="student in students" :key="student.id">
          <td>
            <input
              type="checkbox"
              :value="student.id"
              v-model="selectedIds"
            >
          </td>
          <td>
            <div class="student-info">
              <img
                :src="`https://api.dicebear.com/7.x/notionists/svg?seed=${student.name}`"
                class="table-avatar"
                alt="Avatar"
              >
              <div>
                <div style="font-weight: 600;">{{ student.name }}</div>
                <div style="font-size: 12px; color: var(--text-secondary);">
                  {{ student.email || '未填写' }}
                </div>
              </div>
            </div>
          </td>
          <td>{{ student.studentNumber }}</td>
          <td>{{ student.major || '-' }}</td>
          <td>{{ student.className || '-' }}</td>
          <td>{{ student.phone || '-' }}</td>
          <td>
            <span class="status-chip status-active">在读</span>
          </td>
          <td style="text-align: right;">
            <button class="action-btn" @click="handleEdit(student)" title="编辑">
              <i class="fa-solid fa-pen"></i>
            </button>
            <button class="action-btn" @click="handleDelete(student)" title="删除">
              <i class="fa-solid fa-trash"></i>
            </button>
          </td>
        </tr>
        <tr v-if="students.length === 0">
          <td colspan="8" style="text-align: center; padding: 40px; color: var(--text-secondary);">
            暂无学生数据
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  students: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['edit', 'delete', 'select-change'])

const selectedIds = ref([])

const isAllSelected = computed(() => {
  return props.students.length > 0 && selectedIds.value.length === props.students.length
})

const handleSelectAll = (event) => {
  if (event.target.checked) {
    selectedIds.value = props.students.map(s => s.id)
  } else {
    selectedIds.value = []
  }
  emit('select-change', selectedIds.value)
}

const handleEdit = (student) => {
  emit('edit', student)
}

const handleDelete = (student) => {
  emit('delete', student)
}

// 监听选中变化
import { watch } from 'vue'
watch(selectedIds, (newVal) => {
  emit('select-change', newVal)
})

// 暴露方法供父组件调用
defineExpose({
  clearSelection: () => {
    selectedIds.value = []
  }
})
</script>

<style scoped>
.table-container {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  overflow: hidden;
  padding: 8px;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th {
  text-align: left;
  padding: 16px 24px;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: var(--text-secondary);
  font-weight: 600;
  border-bottom: 1px solid #E5E5EA;
}

td {
  padding: 16px 24px;
  font-size: 14px;
  color: var(--text-main);
  border-bottom: 1px solid #F2F2F7;
  vertical-align: middle;
}

tr:last-child td {
  border-bottom: none;
}

tr:hover td {
  background-color: #FAFAFC;
}

.student-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.table-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #F2F2F7;
  object-fit: cover;
}

.status-chip {
  padding: 4px 10px;
  border-radius: 99px;
  font-size: 12px;
  font-weight: 600;
}

.status-active {
  background: rgba(52, 199, 89, 0.15);
  color: var(--success);
}

.status-inactive {
  background: rgba(142, 142, 147, 0.15);
  color: var(--text-secondary);
}

.action-btn {
  background: none;
  border: none;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 6px;
  font-size: 16px;
  transition: color 0.2s;
}

.action-btn:hover {
  color: var(--primary);
}

input[type="checkbox"] {
  cursor: pointer;
}
</style>
