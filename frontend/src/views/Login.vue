<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <i class="fa-solid fa-graduation-cap logo-icon"></i>
        <h1>学生管理系统</h1>
        <p>学生管理系统</p>
      </div>

      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label>
            <i class="fa-solid fa-user"></i>
            {{ usernameLabel }}
          </label>
          <input
            v-model="formData.username"
            type="text"
            :placeholder="usernamePlaceholder"
            required
          >
        </div>

        <div class="form-group">
          <label>
            <i class="fa-solid fa-lock"></i>
            密码
          </label>
          <input
            v-model="formData.password"
            type="password"
            placeholder="请输入密码"
            required
          >
        </div>

        <div class="form-group">
          <label>
            <i class="fa-solid fa-user-tag"></i>
            角色
          </label>
          <select v-model="formData.role" required>
            <option value="ADMIN">管理员</option>
            <option value="TEACHER">教师</option>
            <option value="STUDENT">学生</option>
          </select>
        </div>

        <button type="submit" class="login-btn" :disabled="loading">
          <i v-if="loading" class="fa-solid fa-spinner fa-spin"></i>
          <i v-else class="fa-solid fa-right-to-bracket"></i>
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import authApi from '../api/auth'

const router = useRouter()
const loading = ref(false)

const formData = ref({
  username: '',
  password: '',
  role: 'ADMIN'
})

// 根据角色显示不同的用户名标签
const usernameLabel = computed(() => {
  return formData.value.role === 'STUDENT' ? '学号' : '用户名'
})

const usernamePlaceholder = computed(() => {
  return formData.value.role === 'STUDENT' ? '请输入学号' : '请输入用户名'
})

const handleLogin = async () => {
  loading.value = true

  try {
    const response = await authApi.login(formData.value)

    if (response.code === 200) {
      const { token, username, name, role, studentNumber, className } = response.data

      // 保存token和用户信息
      localStorage.setItem('token', token)
      localStorage.setItem('username', username)
      localStorage.setItem('name', name)
      localStorage.setItem('role', role)
      localStorage.setItem('studentNumber', studentNumber || '')
      localStorage.setItem('className', className || '')
      localStorage.setItem('user', JSON.stringify({ username, name, role, studentNumber, className }))

      // 根据角色跳转到不同页面
      if (role === 'STUDENT') {
        router.push('/my-portal')
      } else {
        router.push('/dashboard')
      }
    } else {
      alert(response.message || '登录失败')
    }
  } catch (error) {
    console.error('登录失败:', error)
    alert('登录失败: ' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-body);
  padding: 20px;
}

.login-card {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  padding: 48px 40px;
  width: 100%;
  max-width: 420px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  font-size: 48px;
  color: var(--primary);
  margin-bottom: 16px;
}

.login-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-main);
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: var(--text-secondary);
}

.login-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-main);
  margin-bottom: 8px;
}

.form-group label i {
  margin-right: 8px;
  color: var(--primary);
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 12px 16px;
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

.login-btn {
  width: 100%;
  background: var(--primary);
  color: white;
  border: none;
  padding: 14px 24px;
  border-radius: 99px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.login-btn:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-2px);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
