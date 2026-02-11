<template>
  <div v-if="visible" class="modal-overlay" @click="handleClose">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ isEdit ? '编辑班级信息' : '添加班级' }}</h3>
        <button class="close-btn" @click="handleClose">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>

      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-row">
            <div class="form-group">
              <label>班级名称 <span class="required">*</span></label>
              <input
                v-model="formData.className"
                type="text"
                placeholder="请输入班级名称"
                required
                :disabled="isEdit"
              >
            </div>
            <div class="form-group">
              <label>专业</label>
              <input
                v-model="formData.major"
                type="text"
                placeholder="请输入专业"
              >
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>年级</label>
              <input
                v-model="formData.grade"
                type="text"
                placeholder="请输入年级"
              >
            </div>
            <div class="form-group">
              <label>班主任</label>
              <input
                v-model="formData.headTeacher"
                type="text"
                placeholder="请输入班主任姓名"
              >
            </div>
          </div>

          <div class="form-group">
            <label>学生数量</label>
            <input
              v-model.number="formData.studentCount"
              type="number"
              placeholder="0"
              min="0"
            >
          </div>

          <div class="form-group">
            <label>备注</label>
            <textarea
              v-model="formData.remark"
              placeholder="请输入备注信息（选填）"
              rows="3"
            ></textarea>
          </div>

          <div class="form-group">
            <label>状态</label>
            <div class="checkbox-group">
              <label class="checkbox-label">
                <input type="checkbox" v-model="formData.enabled">
                <span>启用班级</span>
              </label>
            </div>
          </div>

          <div class="form-actions">
            <button type="button" class="btn-secondary" @click="handleClose">
              取消
            </button>
            <button type="submit" class="btn-primary">
              {{ isEdit ? '保存' : '添加' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  classInfo: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'submit'])

const isEdit = ref(false)

const formData = ref({
  className: '',
  major: '',
  grade: '',
  headTeacher: '',
  studentCount: 0,
  remark: '',
  enabled: true
})

// 重置表单
const resetForm = () => {
  formData.value = {
    className: '',
    major: '',
    grade: '',
    headTeacher: '',
    studentCount: 0,
    remark: '',
    enabled: true
  }
}

// 监听班级数据变化
watch(() => props.classInfo, (newClassInfo) => {
  if (newClassInfo) {
    isEdit.value = true
    formData.value = {
      className: newClassInfo.className,
      major: newClassInfo.major || '',
      grade: newClassInfo.grade || '',
      headTeacher: newClassInfo.headTeacher || '',
      studentCount: newClassInfo.studentCount || 0,
      remark: newClassInfo.remark || '',
      enabled: newClassInfo.enabled !== undefined ? newClassInfo.enabled : true
    }
  } else {
    isEdit.value = false
    resetForm()
  }
}, { immediate: true })

const handleClose = () => {
  emit('close')
  resetForm()
}

const handleSubmit = () => {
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
.form-group textarea,
.form-group select {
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
.form-group textarea:focus,
.form-group select:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
}

.form-group input:disabled,
.form-group select:disabled {
  background: #F5F5F7;
  cursor: not-allowed;
  color: var(--text-secondary);
}

.checkbox-group {
  display: flex;
  align-items: center;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: var(--text-main);
}

.checkbox-label input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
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
