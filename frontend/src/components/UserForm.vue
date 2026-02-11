<template>
  <div v-if="visible" class="modal-overlay" @click="handleClose">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ isEdit ? '编辑用户信息' : '添加用户' }}</h3>
        <button class="close-btn" @click="handleClose">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>

      <div class="modal-body">
        <form @submit.prevent="handleSubmit">
          <div class="form-row">
            <div class="form-group">
              <label>用户名 <span class="required">*</span></label>
              <input
                v-model="formData.username"
                type="text"
                placeholder="请输入用户名"
                required
                :disabled="isEdit"
              >
            </div>
            <div class="form-group">
              <label>密码 <span class="required" v-if="!isEdit">*</span><span v-else class="hint">留空则不修改</span></label>
              <input
                v-model="formData.password"
                type="password"
                :placeholder="isEdit ? '留空则不修改' : '请输入密码'"
                :required="!isEdit"
              >
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label>姓名 <span class="required">*</span></label>
              <input
                v-model="formData.name"
                type="text"
                placeholder="请输入姓名"
                required
              >
            </div>
            <div class="form-group">
              <label>角色 <span class="required">*</span></label>
              <select v-model="formData.role" required>
                <option value="ADMIN">管理员</option>
                <option value="TEACHER">教师</option>
                <option value="STUDENT">学生</option>
              </select>
            </div>
          </div>

          <div class="form-group" v-if="formData.role === 'STUDENT'">
            <label>学号</label>
            <input
              v-model="formData.studentNumber"
              type="text"
              placeholder="请输入学号"
            >
          </div>

          <div class="form-group" v-if="formData.role === 'TEACHER'">
            <label>管理班级</label>
            <select v-model="formData.className" required>
              <option value="">请选择班级</option>
              <option v-for="classInfo in classList" :key="classInfo.id" :value="classInfo.className">
                {{ classInfo.className }}
              </option>
            </select>
          </div>

          <div class="form-group">
            <label>状态</label>
            <div class="checkbox-group">
              <label class="checkbox-label">
                <input type="checkbox" v-model="formData.enabled">
                <span>启用账户</span>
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
import { ref, watch, onMounted } from 'vue'
import classApi from '../api/class'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  user: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'submit'])

const isEdit = ref(false)
const classList = ref([])

const formData = ref({
  username: '',
  password: '',
  name: '',
  role: 'TEACHER',
  studentNumber: '',
  className: '',
  enabled: true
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
    username: '',
    password: '',
    name: '',
    role: 'TEACHER',
    studentNumber: '',
    className: '',
    enabled: true
  }
}

// 监听用户数据变化
watch(() => props.user, (newUser) => {
  if (newUser) {
    isEdit.value = true
    formData.value = {
      username: newUser.username,
      password: '', // 编辑时不显示密码
      name: newUser.name,
      role: newUser.role,
      studentNumber: newUser.studentNumber || '',
      className: newUser.className || '',
      enabled: newUser.enabled !== undefined ? newUser.enabled : true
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
  // 如果是编辑且密码为空，则移除密码字段
  const submitData = { ...formData.value }
  if (isEdit.value && !submitData.password) {
    delete submitData.password
  }
  emit('submit', submitData, isEdit.value)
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

.hint {
  color: var(--text-secondary);
  font-size: 12px;
  font-weight: normal;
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
  font-family: inherit;
}

.form-group input:focus,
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
