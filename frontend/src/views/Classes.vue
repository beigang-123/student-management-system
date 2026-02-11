<template>
  <main class="main-content">
    <header class="header">
      <div class="page-title">
        <h1>班级管理</h1>
        <p>管理所有班级信息</p>
      </div>
      <div class="actions">
        <div class="filter-bar">
          <select v-model="selectedMajor" @change="handleFilterChange">
            <option value="">全部专业</option>
            <option value="计算机科学">计算机科学</option>
            <option value="软件工程">软件工程</option>
            <option value="电子信息">电子信息</option>
            <option value="自动化">自动化</option>
          </select>
        </div>
        <button class="btn-primary" @click="handleAdd">
          <i class="fa-solid fa-plus"></i>
          添加班级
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
      <button @click="loadClasses" class="retry-btn">
        <i class="fa-solid fa-rotate-right"></i>
        重试
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <i class="fa-solid fa-spinner fa-spin"></i>
      <p>加载中...</p>
    </div>

    <!-- 班级列表 -->
    <div v-else class="classes-container">
      <table class="classes-table">
        <thead>
          <tr>
            <th>班级名称</th>
            <th>专业</th>
            <th>年级</th>
            <th>班主任</th>
            <th>学生数量</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="classInfo in displayClasses" :key="classInfo.id">
            <td><strong>{{ classInfo.className }}</strong></td>
            <td>{{ classInfo.major || '-' }}</td>
            <td>{{ classInfo.grade || '-' }}</td>
            <td>{{ classInfo.headTeacher || '-' }}</td>
            <td>{{ classInfo.studentCount || 0 }}</td>
            <td>
              <span :class="['status-badge', classInfo.enabled ? 'active' : 'inactive']">
                {{ classInfo.enabled ? '启用' : '禁用' }}
              </span>
            </td>
            <td>
              <div class="action-buttons">
                <button class="btn-edit" @click="handleEdit(classInfo)" title="编辑">
                  <i class="fa-solid fa-pen"></i>
                </button>
                <button class="btn-delete" @click="handleDelete(classInfo)" title="删除">
                  <i class="fa-solid fa-trash"></i>
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="displayClasses.length === 0">
            <td colspan="7" class="empty-state">
              <i class="fa-solid fa-folder-open"></i>
              <p>暂无班级数据</p>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <ClassForm
      :visible="formVisible"
      :classInfo="currentClass"
      @close="handleCloseForm"
      @submit="handleFormSubmit"
    />
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import ClassForm from '../components/ClassForm.vue'
import classApi from '../api/class'

const classes = ref([])
const displayClasses = ref([])
const selectedMajor = ref('')
const formVisible = ref(false)
const currentClass = ref(null)
const loading = ref(false)
const errorMessage = ref('')

// 加载所有班级数据
const loadClasses = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await classApi.getAllClasses()
    classes.value = response.data || []
    displayClasses.value = classes.value
  } catch (error) {
    console.error('加载班级数据失败:', error)
    errorMessage.value = '无法连接到后端服务，请确保后端服务已启动'
  } finally {
    loading.value = false
  }
}

// 根据专业筛选
const handleFilterChange = async () => {
  if (!selectedMajor.value) {
    displayClasses.value = classes.value
    return
  }

  loading.value = true
  try {
    const response = await classApi.getClassesByMajor(selectedMajor.value)
    displayClasses.value = response.data || []
  } catch (error) {
    console.error('筛选失败:', error)
    // 前端筛选作为后备
    displayClasses.value = classes.value.filter(c => c.major === selectedMajor.value)
  } finally {
    loading.value = false
  }
}

// 添加班级
const handleAdd = () => {
  currentClass.value = null
  formVisible.value = true
}

// 编辑班级
const handleEdit = (classInfo) => {
  currentClass.value = { ...classInfo }
  formVisible.value = true
}

// 关闭表单
const handleCloseForm = () => {
  formVisible.value = false
  currentClass.value = null
}

// 提交表单
const handleFormSubmit = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await classApi.updateClass(currentClass.value.id, formData)
      alert('班级信息更新成功')
    } else {
      await classApi.createClass(formData)
      alert('班级添加成功')
    }
    handleCloseForm()
    loadClasses()
  } catch (error) {
    console.error('操作失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '操作失败'
    alert('操作失败: ' + errorMsg)
  }
}

// 删除班级
const handleDelete = async (classInfo) => {
  if (!confirm(`确定要删除班级 "${classInfo.className}" 吗?`)) {
    return
  }

  try {
    await classApi.deleteClass(classInfo.id)
    alert('删除成功')
    loadClasses()
  } catch (error) {
    console.error('删除失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '删除失败'
    alert('删除失败: ' + errorMsg)
  }
}

onMounted(() => {
  loadClasses()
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

.classes-container {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.classes-table {
  width: 100%;
  border-collapse: collapse;
}

.classes-table thead {
  background: #F5F5F7;
}

.classes-table th {
  padding: 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  text-transform: uppercase;
}

.classes-table td {
  padding: 16px;
  border-top: 1px solid var(--border-color);
  font-size: 14px;
  color: var(--text-main);
}

.classes-table tr:hover {
  background: #F5F5F7;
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
