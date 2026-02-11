<template>
  <aside class="sidebar">
    <div class="logo">
      <i class="fa-solid fa-graduation-cap"></i>
      <span>学生管理系统</span>
    </div>

    <ul class="nav-menu">
      <!-- 仪表盘 - 管理员和教师可见 -->
      <li class="nav-item" v-if="hasRole(['ADMIN', 'TEACHER'])">
        <router-link to="/dashboard" class="nav-link">
          <i class="fa-solid fa-table-cells"></i>
          <span>仪表盘</span>
        </router-link>
      </li>

      <!-- 学生管理 - 仅管理员和教师可见 -->
      <li class="nav-item" v-if="hasRole(['ADMIN', 'TEACHER'])">
        <router-link to="/students" class="nav-link">
          <i class="fa-solid fa-user-graduate"></i>
          <span>学生管理</span>
        </router-link>
      </li>

      <!-- 成绩管理 - 仅管理员和教师可见 -->
      <li class="nav-item" v-if="hasRole(['ADMIN', 'TEACHER'])">
        <router-link to="/grades" class="nav-link">
          <i class="fa-solid fa-book-open"></i>
          <span>成绩管理</span>
        </router-link>
      </li>

      <!-- 用户管理 - 仅管理员可见 -->
      <li class="nav-item" v-if="hasRole(['ADMIN'])">
        <router-link to="/users" class="nav-link">
          <i class="fa-solid fa-users"></i>
          <span>用户管理</span>
        </router-link>
      </li>

      <!-- 班级管理 - 仅管理员可见 -->
      <li class="nav-item" v-if="hasRole(['ADMIN'])">
        <router-link to="/classes" class="nav-link">
          <i class="fa-solid fa-school"></i>
          <span>班级管理</span>
        </router-link>
      </li>

      <!-- 我的信息 - 仅学生可见 -->
      <li class="nav-item" v-if="hasRole(['STUDENT'])">
        <router-link to="/my-portal" class="nav-link">
          <i class="fa-solid fa-user"></i>
          <span>我的信息</span>
        </router-link>
      </li>

      <!-- 系统设置 - 所有角色都可见 -->
      <li class="nav-item" v-if="hasRole(['ADMIN', 'TEACHER', 'STUDENT'])">
        <router-link to="/settings" class="nav-link">
          <i class="fa-solid fa-gear"></i>
          <span>系统设置</span>
        </router-link>
      </li>
    </ul>

    <div class="user-profile">
      <div class="avatar">
        <i class="fa-solid fa-user"></i>
      </div>
      <div>
        <div class="user-name">{{ userName }}</div>
        <div class="user-role">{{ roleText }}</div>
        <button class="logout-btn" @click="handleLogout">
          <i class="fa-solid fa-right-from-bracket"></i>
          退出登录
        </button>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const userRole = ref('')
const userName = ref('')

onMounted(() => {
  userRole.value = localStorage.getItem('role') || 'STUDENT'
  userName.value = localStorage.getItem('name') || '用户'
})

// 角色文本映射
const roleText = computed(() => {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return roleMap[userRole.value] || '用户'
})

// 检查是否有指定角色之一
const hasRole = (roles) => {
  return roles.includes(userRole.value)
}

const handleLogout = () => {
  if (confirm('确定要退出登录吗?')) {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('name')
    localStorage.removeItem('role')
    localStorage.removeItem('user')
    router.push('/login')
  }
}
</script>

<style scoped>
.sidebar {
  width: 260px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-right: 1px solid rgba(0,0,0,0.05);
  display: flex;
  flex-direction: column;
  padding: 24px;
}

.logo {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 40px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo i {
  color: var(--primary);
}

.nav-menu {
  list-style: none;
  flex: 1;
}

.nav-item {
  margin-bottom: 8px;
}

.nav-link {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  text-decoration: none;
  color: var(--text-secondary);
  border-radius: var(--radius-m);
  font-size: 15px;
  font-weight: 500;
  transition: all 0.2s ease;
  cursor: pointer;
}

.nav-link i {
  width: 24px;
  margin-right: 10px;
}

.nav-link:hover {
  background-color: rgba(0,0,0,0.03);
  color: var(--text-main);
}

.nav-link.router-link-active {
  background-color: var(--primary);
  color: #fff;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #E5E5EA;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: var(--text-secondary);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-main);
}

.user-role {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.logout-btn {
  background: none;
  border: none;
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  padding: 4px 0;
  margin-top: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: color 0.2s;
}

.logout-btn:hover {
  color: var(--danger);
}
</style>
