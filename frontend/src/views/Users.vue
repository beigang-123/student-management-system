<template>
  <main class="main-content">
    <header class="header">
      <div class="page-title">
        <h1>用户管理</h1>
        <p>管理系统用户账号（管理员、教师、学生）</p>
      </div>
      <div class="actions">
        <div class="filter-bar">
          <select v-model="selectedRole" @change="handleFilterChange">
            <option value="">全部角色</option>
            <option value="ADMIN">管理员</option>
            <option value="TEACHER">教师</option>
            <option value="STUDENT">学生</option>
          </select>
        </div>
        <button class="btn-primary" @click="handleAdd">
          <i class="fa-solid fa-plus"></i>
          添加用户
        </button>
      </div>
    </header>

    <!-- 错误提示 -->
    <div v-if="errorMessage" class="error-banner">
      <i class="fa-solid fa-circle-exclamation"></i>
      <div>
        <strong>连接失败</strong>
        <p>{{ errorMessage }}</p>
      </div>
      <button @click="loadUsers" class="retry-btn">
        <i class="fa-solid fa-rotate-right"></i>
        重试
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <i class="fa-solid fa-spinner fa-spin"></i>
      <p>加载中...</p>
    </div>

    <!-- 用户列表 -->
    <div v-else class="users-container">
      <table class="users-table">
        <thead>
          <tr>
            <th>用户名</th>
            <th>姓名</th>
            <th>角色</th>
            <th>学号/班级</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in displayUsers" :key="user.id">
            <td>{{ user.username }}</td>
            <td>{{ user.name }}</td>
            <td><span :class="['role-badge', user.role.toLowerCase()]">{{ getRoleText(user.role) }}</span></td>
            <td>{{ getRoleSpecificInfo(user) }}</td>
            <td>
              <span :class="['status-badge', user.enabled ? 'active' : 'inactive']">
                {{ user.enabled ? '启用' : '禁用' }}
              </span>
            </td>
            <td>
              <div class="action-buttons">
                <button class="btn-edit" @click="handleEdit(user)" title="编辑">
                  <i class="fa-solid fa-pen"></i>
                </button>
                <button class="btn-delete" @click="handleDelete(user)" title="删除">
                  <i class="fa-solid fa-trash"></i>
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="displayUsers.length === 0">
            <td colspan="6" class="empty-state">
              <i class="fa-solid fa-folder-open"></i>
              <p>暂无用户数据</p>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <UserForm
      :visible="formVisible"
      :user="currentUser"
      @close="handleCloseForm"
      @submit="handleFormSubmit"
    />
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import UserForm from '../components/UserForm.vue'
import userApi from '../api/user'

const users = ref([])
const displayUsers = ref([])
const selectedRole = ref('')
const formVisible = ref(false)
const currentUser = ref(null)
const loading = ref(false)
const errorMessage = ref('')

// 加载所有用户数据
const loadUsers = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await userApi.getAllUsers()
    users.value = response.data || []
    displayUsers.value = users.value
  } catch (error) {
    console.error('加载用户数据失败:', error)
    errorMessage.value = '无法连接到后端服务，请确保后端服务已启动'
  } finally {
    loading.value = false
  }
}

// 根据角色筛选
const handleFilterChange = async () => {
  if (!selectedRole.value) {
    displayUsers.value = users.value
    return
  }

  loading.value = true
  try {
    const response = await userApi.getUsersByRole(selectedRole.value)
    displayUsers.value = response.data || []
  } catch (error) {
    console.error('筛选失败:', error)
    // 前端筛选作为后备
    displayUsers.value = users.value.filter(u => u.role === selectedRole.value)
  } finally {
    loading.value = false
  }
}

// 获取角色文本
const getRoleText = (role) => {
  const roleMap = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return roleMap[role] || role
}

// 获取角色特定信息（学生显示学号，教师显示管理班级）
const getRoleSpecificInfo = (user) => {
  if (user.role === 'STUDENT') {
    return user.studentNumber || '-'
  } else if (user.role === 'TEACHER') {
    return user.className || '-'
  }
  return '-'
}

// 添加用户
const handleAdd = () => {
  currentUser.value = null
  formVisible.value = true
}

// 编辑用户
const handleEdit = (user) => {
  currentUser.value = { ...user }
  formVisible.value = true
}

// 关闭表单
const handleCloseForm = () => {
  formVisible.value = false
  currentUser.value = null
}

// 提交表单
const handleFormSubmit = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await userApi.updateUser(currentUser.value.id, formData)
      alert('用户信息更新成功')
    } else {
      await userApi.createUser(formData)
      alert('用户添加成功')
    }
    handleCloseForm()
    loadUsers()
  } catch (error) {
    console.error('操作失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '操作失败'
    alert('操作失败: ' + errorMsg)
  }
}

// 删除用户
const handleDelete = async (user) => {
  if (!confirm(`确定要删除用户 "${user.name}" 吗?`)) {
    return
  }

  try {
    await userApi.deleteUser(user.id)
    alert('删除成功')
    loadUsers()
  } catch (error) {
    console.error('删除失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '删除失败'
    alert('删除失败: ' + errorMsg)
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.main-content {
  flex: 1;
  padding: 32px 40px;
  overflow-y: auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.actions {
  display: flex;
  gap: 16px;
}

.filter-bar select {
  padding: 10px 16px;
  border-radius: var(--radius-l);
  border: 1px solid transparent;
  background: #EAEAEA;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
  cursor: pointer;
}

.filter-bar select:focus {
  background: #fff;
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
}

.btn-primary {
  border: none;
  padding: 10px 20px;
  border-radius: 99px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: opacity 0.2s;
  color: white;
  background-color: var(--primary);
}

.btn-primary:hover {
  opacity: 0.9;
}

.error-banner {
  background: rgba(255, 59, 48, 0.1);
  border: 1px solid rgba(255, 59, 48, 0.3);
  border-radius: var(--radius-l);
  padding: 20px;
  margin-bottom: 32px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.error-banner i.fa-circle-exclamation {
  font-size: 24px;
  color: var(--danger);
}

.error-banner > div {
  flex: 1;
}

.error-banner strong {
  display: block;
  color: var(--danger);
  font-size: 16px;
  margin-bottom: 4px;
}

.error-banner p {
  color: var(--text-secondary);
  font-size: 14px;
  margin: 0;
}

.retry-btn {
  background: var(--danger);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 99px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: opacity 0.2s;
}

.retry-btn:hover {
  opacity: 0.9;
}

.loading-container {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  padding: 60px;
  text-align: center;
  margin-bottom: 32px;
}

.loading-container i {
  font-size: 32px;
  color: var(--primary);
  margin-bottom: 16px;
}

.loading-container p {
  color: var(--text-secondary);
  font-size: 16px;
}

.users-container {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.users-table {
  width: 100%;
  border-collapse: collapse;
}

.users-table thead {
  background: #F5F5F7;
}

.users-table th {
  padding: 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  text-transform: uppercase;
}

.users-table td {
  padding: 16px;
  border-top: 1px solid var(--border-color);
  font-size: 14px;
  color: var(--text-main);
}

.users-table tr:hover {
  background: #F5F5F7;
}

.role-badge {
  padding: 4px 10px;
  border-radius: 99px;
  font-size: 12px;
  font-weight: 500;
}

.role-badge.admin {
  background: rgba(255, 59, 48, 0.1);
  color: #FF3B30;
}

.role-badge.teacher {
  background: rgba(0, 113, 227, 0.1);
  color: #0071E3;
}

.role-badge.student {
  background: rgba(52, 199, 89, 0.1);
  color: #34C759;
}

.status-badge {
  padding: 4px 10px;
  border-radius: 99px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.active {
  background: rgba(52, 199, 89, 0.1);
  color: #34C759;
}

.status-badge.inactive {
  background: rgba(142, 142, 147, 0.1);
  color: #8E8E93;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.btn-edit,
.btn-delete {
  border: none;
  width: 32px;
  height: 32px;
  border-radius: var(--radius-s);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-edit {
  background: rgba(0, 113, 227, 0.1);
  color: #0071E3;
}

.btn-edit:hover {
  background: rgba(0, 113, 227, 0.2);
}

.btn-delete {
  background: rgba(255, 59, 48, 0.1);
  color: #FF3B30;
}

.btn-delete:hover {
  background: rgba(255, 59, 48, 0.2);
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
  display: block;
}

.empty-state p {
  font-size: 16px;
  margin: 0;
}
</style>
