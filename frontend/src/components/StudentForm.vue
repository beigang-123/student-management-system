<template>
  <div v-if="visible" class="modal-overlay" @click="handleClose">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ isEdit ? '编辑学生信息' : '新增学生' }}</h3>
        <button class="close-btn" @click="handleClose">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>

      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-row">
            <div class="form-group">
              <label>学号 <span class="required">*</span></label>
              <input
                v-model="formData.studentNumber"
                type="text"
                placeholder="请输入学号"
                required
              >
            </div>
            <div class="form-group">
              <label>姓名 <span class="required">*</span></label>
              <input
                v-model="formData.name"
                type="text"
                placeholder="请输入姓名"
                required
              >
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>性别</label>
              <select v-model="formData.gender">
                <option value="">请选择</option>
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </div>
            <div class="form-group">
              <label>年龄</label>
              <input
                v-model.number="formData.age"
                type="number"
                placeholder="请输入年龄"
                min="1"
                max="150"
              >
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>专业</label>
              <input
                v-model="formData.major"
                type="text"
                placeholder="请输入专业"
              >
            </div>
            <div class="form-group">
              <label>班级</label>
              <select v-model="formData.className">
                <option value="">请选择班级</option>
                <option v-for="classInfo in classList" :key="classInfo.id" :value="classInfo.className">
                  {{ classInfo.className }}
                </option>
              </select>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>邮箱</label>
              <input
                v-model="formData.email"
                type="email"
                placeholder="请输入邮箱"
              >
            </div>
            <div class="form-group">
              <label>电话</label>
              <input
                v-model="formData.phone"
                type="tel"
                placeholder="请输入电话"
              >
            </div>
          </div>

          <div class="form-group">
            <label>地址</label>
            <input
              v-model="formData.address"
              type="text"
              placeholder="请输入地址"
            >
          </div>

          <div class="form-actions">
            <button type="button" class="btn-secondary" @click="handleClose">
              取消
            </button>
            <button type="submit" class="btn-primary">
              {{ isEdit ? '保存' : '创建' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import classApi from '../api/class'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  student: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'submit'])

const isEdit = ref(false)
const classList = ref([])

const formData = ref({
  studentNumber: '',
  name: '',
  gender: '',
  age: null,
  major: '',
  className: '',
  email: '',
  phone: '',
  address: ''
})

// 加载班级列表
const loadClasses = async () => {
  try {
    const response = await classApi.getAllClasses()
    // 只显示启用的班级
    classList.value = (response.data || []).filter(c => c.enabled)
  } catch (error) {
    console.error('加载班级列表失败:', error)
    classList.value = []
  }
}

// 组件挂载时加载班级列表
onMounted(() => {
  loadClasses()
})

// 重置表单
const resetForm = () => {
  formData.value = {
    studentNumber: '',
    name: '',
    gender: '',
    age: null,
    major: '',
    className: '',
    email: '',
    phone: '',
    address: ''
  }
}

// 监听学生数据变化
watch(() => props.student, (newStudent) => {
  if (newStudent) {
    isEdit.value = true
    formData.value = { ...newStudent }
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
}

.form-group input:focus,
.form-group select:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
}

.form-group input:disabled {
  background: #F5F5F7;
  cursor: not-allowed;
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
