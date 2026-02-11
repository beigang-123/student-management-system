<template>
  <main class="main-content">
    <header class="header">
      <div class="page-title">
        <h1>系统设置</h1>
        <p>配置系统参数和选项</p>
      </div>
    </header>

    <div class="settings-container">
      <!-- 个人信息 -->
      <div class="setting-card" @click="openModal('profile')">
        <div class="setting-icon">
          <i class="fa-solid fa-user"></i>
        </div>
        <div class="setting-content">
          <h3>个人信息</h3>
          <p>管理你的个人资料和联系方式</p>
        </div>
        <button class="setting-btn">
          <i class="fa-solid fa-chevron-right"></i>
        </button>
      </div>

      <!-- 安全设置 -->
      <div class="setting-card" @click="openModal('security')">
        <div class="setting-icon">
          <i class="fa-solid fa-shield"></i>
        </div>
        <div class="setting-content">
          <h3>安全设置</h3>
          <p>修改登录密码</p>
        </div>
        <button class="setting-btn">
          <i class="fa-solid fa-chevron-right"></i>
        </button>
      </div>
    </div>

    <!-- 个人信息模态框 -->
    <div v-if="modals.profile" class="modal-overlay" @click="closeModal('profile')">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>个人信息</h3>
          <button class="close-btn" @click="closeModal('profile')">
            <i class="fa-solid fa-xmark"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleProfileSubmit">
            <div class="info-list">
              <div class="info-item">
                <label>用户名</label>
                <span>{{ profile.username }}</span>
              </div>
              <div class="info-item">
                <label>姓名</label>
                <span>{{ profile.name }}</span>
              </div>
              <div class="info-item">
                <label>角色</label>
                <span>{{ roleText }}</span>
              </div>
              <div class="form-group">
                <label>邮箱</label>
                <input type="email" v-model="profile.email" placeholder="请输入邮箱">
              </div>
              <div class="form-group">
                <label>电话</label>
                <input type="tel" v-model="profile.phone" placeholder="请输入电话">
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="closeModal('profile')">取消</button>
              <button type="submit" class="btn-primary">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 安全设置模态框 -->
    <div v-if="modals.security" class="modal-overlay" @click="closeModal('security')">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>修改密码</h3>
          <button class="close-btn" @click="closeModal('security')">
            <i class="fa-solid fa-xmark"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handlePasswordSubmit">
            <div class="form-group">
              <label>当前密码 <span class="required">*</span></label>
              <input type="password" v-model="passwordForm.currentPassword" placeholder="请输入当前密码" required>
            </div>
            <div class="form-group">
              <label>新密码 <span class="required">*</span></label>
              <input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码（至少6位）" required minlength="6">
            </div>
            <div class="form-group">
              <label>确认新密码 <span class="required">*</span></label>
              <input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" required minlength="6">
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="closeModal('security')">取消</button>
              <button type="submit" class="btn-primary" :disabled="isChangingPassword">
                {{ isChangingPassword ? '修改中...' : '确认修改' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import userApi from '../api/user'

const router = useRouter()

// 从 localStorage 获取用户信息
const getUserFromStorage = () => {
  const userStr = localStorage.getItem('user')
  return userStr ? JSON.parse(userStr) : { username: 'admin', name: '管理员', email: '', phone: '' }
}

// 模态框状态
const modals = ref({
  profile: false,
  security: false
})

// 个人信息
const profile = ref({
  username: '',
  name: '',
  email: '',
  phone: ''
})

// 密码表单
const passwordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const isChangingPassword = ref(false)

// 角色文本
const roleText = computed(() => {
  const role = localStorage.getItem('role')
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return roleMap[role] || '未知'
})

// 初始化数据
onMounted(() => {
  const user = getUserFromStorage()
  profile.value = { ...user }
})

// 打开模态框
const openModal = (type) => {
  modals.value[type] = true
}

// 关闭模态框
const closeModal = (type) => {
  modals.value[type] = false
  if (type === 'security') {
    // 重置密码表单
    passwordForm.value = {
      currentPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  }
}

// 保存个人信息
const handleProfileSubmit = () => {
  // 更新 localStorage
  localStorage.setItem('user', JSON.stringify(profile.value))
  alert('个人信息已更新')
  closeModal('profile')
}

// 修改密码
const handlePasswordSubmit = async () => {
  // 验证新密码
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }

  if (passwordForm.value.newPassword.length < 6) {
    alert('密码长度不能少于6位')
    return
  }

  isChangingPassword.value = true

  try {
    const token = localStorage.getItem('token')
    console.log('当前token:', token ? token.substring(0, 20) + '...' : '无token')

    // 调用后端API修改密码
    const response = await userApi.changePassword({
      currentPassword: passwordForm.value.currentPassword,
      newPassword: passwordForm.value.newPassword
    })

    console.log('修改密码响应:', response)

    alert('密码修改成功，请重新登录')
    closeModal('security')

    // 清除token并跳转到登录页
    localStorage.removeItem('token')
    router.push('/login')
  } catch (error) {
    console.error('修改密码失败，完整错误:', error)
    console.error('响应数据:', error.response?.data)
    const errorMsg = error.response?.data?.message || error.message || '修改密码失败'
    alert('修改密码失败: ' + errorMsg)
  } finally {
    isChangingPassword.value = false
  }
}
</script>

<style scoped>
.main-content {
  flex: 1;
  padding: 32px 40px;
  overflow-y: auto;
}

.header {
  margin-bottom: 32px;
}

.page-title h1 {
  font-size: 28px;
  font-weight: 700;
}

.page-title p {
  color: var(--text-secondary);
  font-size: 14px;
  margin-top: 4px;
}

.settings-container {
  display: grid;
  gap: 16px;
  max-width: 800px;
}

.setting-card {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.2s;
  cursor: pointer;
}

.setting-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.setting-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: rgba(0, 113, 227, 0.1);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.setting-content {
  flex: 1;
}

.setting-content h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
}

.setting-content p {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.setting-btn {
  background: none;
  border: none;
  color: var(--text-secondary);
  font-size: 16px;
  cursor: pointer;
  padding: 8px;
}

/* 模态框样式 */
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
  max-width: 500px;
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

.info-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}

.info-item span {
  font-size: 16px;
  color: var(--text-main);
  font-weight: 500;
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

.form-group input {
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

.form-group input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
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

.btn-primary:hover:not(:disabled) {
  opacity: 0.9;
}

.btn-primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-secondary {
  background: #F5F5F7;
  color: var(--text-main);
}

.btn-secondary:hover {
  background: #E5E5EA;
}
</style>
