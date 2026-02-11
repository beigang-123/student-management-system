<template>
  <div v-if="visible" class="modal-overlay" @click="handleClose">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ isEdit ? '编辑成绩信息' : '录入成绩' }}</h3>
        <button class="close-btn" @click="handleClose">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>

      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-group">
            <label>选择学生 <span class="required">*</span></label>
            <select
              v-model="selectedStudentId"
              @change="handleStudentChange"
              required
              :disabled="isEdit"
            >
              <option value="">请选择学生</option>
              <option
                v-for="student in students"
                :key="student.id"
                :value="student.id"
              >
                {{ student.studentNumber }} - {{ student.name }}
              </option>
            </select>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>学号</label>
              <input
                v-model="formData.studentNumber"
                type="text"
                disabled
                placeholder="选择学生后自动填充"
              >
            </div>
            <div class="form-group">
              <label>学生姓名</label>
              <input
                v-model="formData.studentName"
                type="text"
                disabled
                placeholder="选择学生后自动填充"
              >
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>课程名称 <span class="required">*</span></label>
              <select v-model="formData.courseName" required>
                <option value="">请选择或输入课程</option>
                <option v-for="course in courses" :key="course" :value="course">
                  {{ course }}
                </option>
              </select>
              <input
                v-if="showCustomCourse"
                v-model="customCourseName"
                type="text"
                placeholder="输入新课程名称"
                @blur="handleCustomCourseBlur"
              >
            </div>
            <div class="form-group">
              <label>成绩 <span class="required">*</span></label>
              <input
                v-model.number="formData.score"
                type="number"
                placeholder="请输入成绩"
                min="0"
                max="100"
                step="0.5"
                required
              >
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>学期 <span class="required">*</span></label>
              <select v-model="formData.semester" required>
                <option value="">请选择学期</option>
                <option value="第一学期">第一学期</option>
                <option value="第二学期">第二学期</option>
              </select>
            </div>
            <div class="form-group">
              <label>学年 <span class="required">*</span></label>
              <select v-model="formData.academicYear" required>
                <option value="">请选择学年</option>
                <option value="2023-2024">2023-2024</option>
                <option value="2024-2025">2024-2025</option>
                <option value="2025-2026">2025-2026</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label>备注</label>
            <textarea
              v-model="formData.remark"
              placeholder="请输入备注信息（选填）"
              rows="3"
            ></textarea>
          </div>

          <div class="form-actions">
            <button type="button" class="btn-secondary" @click="handleClose">
              取消
            </button>
            <button type="submit" class="btn-primary">
              {{ isEdit ? '保存' : '提交' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  grade: {
    type: Object,
    default: null
  },
  students: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['close', 'submit', 'add-course'])

const isEdit = ref(false)
const selectedStudentId = ref('')
const showCustomCourse = ref(false)
const customCourseName = ref('')
const courses = ref(['高等数学', '大学英语', '计算机基础', '数据结构', '操作系统', '计算机网络', '数据库原理'])

const formData = ref({
  studentNumber: '',
  studentName: '',
  courseName: '',
  score: null,
  semester: '',
  academicYear: '2024-2025',
  remark: ''
})

// 重置表单
const resetForm = () => {
  selectedStudentId.value = ''
  showCustomCourse.value = false
  customCourseName.value = ''
  formData.value = {
    studentNumber: '',
    studentName: '',
    courseName: '',
    score: null,
    semester: '',
    academicYear: '2024-2025',
    remark: ''
  }
}

// 监听成绩数据变化
watch(() => props.grade, (newGrade) => {
  if (newGrade) {
    isEdit.value = true
    formData.value = { ...newGrade }
    // 找到对应的学生ID
    const student = props.students.find(s => s.studentNumber === newGrade.studentNumber)
    if (student) {
      selectedStudentId.value = student.id
    }
  } else {
    isEdit.value = false
    resetForm()
  }
}, { immediate: true })

// 处理学生选择变化
const handleStudentChange = () => {
  const student = props.students.find(s => s.id === selectedStudentId.value)
  if (student) {
    formData.value.studentNumber = student.studentNumber
    formData.value.studentName = student.name
  }
}

// 处理自定义课程
const handleCustomCourseBlur = () => {
  if (customCourseName.value.trim()) {
    const newCourse = customCourseName.value.trim()
    if (!courses.value.includes(newCourse)) {
      courses.value.push(newCourse)
      emit('add-course', newCourse)
    }
    formData.value.courseName = newCourse
    showCustomCourse.value = false
    customCourseName.value = ''
  }
}

// 监听课程选择变化，如果选择了"请选择或输入课程"，显示自定义输入框
watch(() => formData.value.courseName, (newValue) => {
  if (newValue === '' || newValue === null) {
    showCustomCourse.value = true
  }
})

const handleClose = () => {
  emit('close')
  resetForm()
}

const handleSubmit = () => {
  // 如果选择了自定义课程，添加到课程列表
  if (customCourseName.value.trim()) {
    const newCourse = customCourseName.value.trim()
    if (!courses.value.includes(newCourse)) {
      courses.value.push(newCourse)
      emit('add-course', newCourse)
    }
    formData.value.courseName = newCourse
  }
  emit('submit', formData.value, isEdit.value)
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal-content {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow: auto;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-main);
}

.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 4px;
  transition: color 0.2s;
}

.close-btn:hover {
  color: var(--text-main);
}

.modal-body {
  padding: 24px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-main);
  margin-bottom: 8px;
}

.required {
  color: var(--danger);
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-m);
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
  background: var(--bg-card);
  color: var(--text-main);
  font-family: inherit;
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
}

.form-group input:disabled,
.form-group select:disabled {
  background: #F5F5F7;
  cursor: not-allowed;
  color: var(--text-secondary);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.btn-primary,
.btn-secondary {
  padding: 10px 24px;
  border-radius: 99px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn-primary {
  background: var(--primary);
  color: white;
}

.btn-primary:hover {
  opacity: 0.9;
}

.btn-secondary {
  background: #F5F5F7;
  color: var(--text-main);
}

.btn-secondary:hover {
  background: #E5E5EA;
}
</style>
