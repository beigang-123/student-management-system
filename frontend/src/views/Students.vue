<template>
  <main class="main-content">
    <header class="header">
      <div class="page-title">
        <h1>{{ pageTitle }}</h1>
        <p>{{ pageSubtitle }}</p>
      </div>
      <div class="actions">
        <div class="search-bar">
          <i class="fa-solid fa-magnifying-glass"></i>
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索姓名或学号..."
            @input="handleSearch"
          >
        </div>
        <button
          v-if="userRole === 'ADMIN'"
          class="btn-fix"
          @click="handleFixAccounts"
          title="为现有学生创建登录账号"
        >
          <i class="fa-solid fa-wrench"></i>
          修复账号
        </button>
        <button
          v-if="selectedStudents.length > 0"
          class="btn-danger"
          @click="handleBatchDelete"
        >
          <i class="fa-solid fa-trash"></i>
          批量删除 ({{ selectedStudents.length }})
        </button>
        <button class="btn-primary" @click="handleAdd">
          <i class="fa-solid fa-plus"></i>
          新增学生
        </button>
        <button class="btn-export" @click="handleExport">
          <i class="fa-solid fa-file-export"></i>
          导出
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
      <button @click="loadStudents" class="retry-btn">
        <i class="fa-solid fa-rotate-right"></i>
        重试
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <i class="fa-solid fa-spinner fa-spin"></i>
      <p>加载中...</p>
    </div>

    <StudentTable
      ref="tableRef"
      :students="displayStudents"
      @edit="handleEdit"
      @delete="handleDeleteOne"
      @select-change="handleSelectionChange"
    />

    <StudentForm
      :visible="formVisible"
      :student="currentStudent"
      @close="handleCloseForm"
      @submit="handleFormSubmit"
    />
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import StudentTable from '../components/StudentTable.vue'
import StudentForm from '../components/StudentForm.vue'
import studentApi from '../api/student'

const students = ref([])
const displayStudents = ref([])
const searchKeyword = ref('')
const formVisible = ref(false)
const currentStudent = ref(null)
const selectedStudents = ref([])
const tableRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')

// 计算页面标题和副标题
const userRole = localStorage.getItem('role')
const userClassName = localStorage.getItem('className')
const pageTitle = userRole === 'TEACHER' && userClassName ? `${userClassName} - 学生概览` : '学生概览'
const pageSubtitle = userRole === 'TEACHER' && userClassName ? `管理${userClassName}的学生信息与状态` : '管理所有在校学生信息与状态'

// 加载所有学生数据
const loadStudents = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    // 检查是否是教师，如果是教师且有管理的班级，则只加载该班级的学生
    const userRole = localStorage.getItem('role')
    const userClassName = localStorage.getItem('className')

    let response
    if (userRole === 'TEACHER' && userClassName) {
      // 教师只加载自己管理的班级的学生
      response = await studentApi.getStudentsByClass(userClassName)
    } else {
      // 管理员加载所有学生
      response = await studentApi.getAllStudents()
    }

    students.value = response.data || []
    displayStudents.value = students.value
  } catch (error) {
    console.error('加载学生数据失败:', error)
    errorMessage.value = '无法连接到后端服务，请确保后端服务已启动在 http://localhost:8080'
    // 不使用 alert，而是在页面上显示错误信息
    students.value = []
    displayStudents.value = []
  } finally {
    loading.value = false
  }
}

// 搜索学生
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    displayStudents.value = students.value
    return
  }

  try {
    const response = await studentApi.searchByName(searchKeyword.value)
    displayStudents.value = response.data || []
  } catch (error) {
    console.error('搜索失败:', error)
  }
}

// 添加学生
const handleAdd = () => {
  currentStudent.value = null
  formVisible.value = true
}

// 编辑学生
const handleEdit = (student) => {
  currentStudent.value = { ...student }
  formVisible.value = true
}

// 关闭表单
const handleCloseForm = () => {
  formVisible.value = false
  currentStudent.value = null
}

// 提交表单
const handleFormSubmit = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await studentApi.updateStudent(formData.id, formData)
      alert('学生信息更新成功')
    } else {
      await studentApi.createStudent(formData)
      alert('学生创建成功')
    }
    handleCloseForm()
    loadStudents()
  } catch (error) {
    console.error('操作失败:', error)
    alert('操作失败: ' + error.message)
  }
}

// 删除单个学生
const handleDeleteOne = async (student) => {
  if (!confirm(`确定要删除学生 ${student.name} 吗?`)) {
    return
  }

  try {
    await studentApi.deleteStudent(student.id)
    alert('删除成功')
    loadStudents()
  } catch (error) {
    console.error('删除失败:', error)
    alert('删除失败: ' + error.message)
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (!confirm(`确定要删除选中的 ${selectedStudents.value.length} 名学生吗?`)) {
    return
  }

  try {
    await studentApi.batchDeleteStudents(selectedStudents.value)
    alert('批量删除成功')
    if (tableRef.value) {
      tableRef.value.clearSelection()
    }
    loadStudents()
  } catch (error) {
    console.error('批量删除失败:', error)
    alert('批量删除失败: ' + error.message)
  }
}

// 选择变化
const handleSelectionChange = (ids) => {
  selectedStudents.value = ids
}

// 导出学生数据
const handleExport = async () => {
  try {
    const response = await studentApi.exportStudentsToWord()

    // 创建blob对象（response是完整的axios响应对象，需要使用.data）
    const blob = new Blob([response.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })

    // 创建下载链接
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url

    // 生成文件名
    const now = new Date()
    const dateStr = now.toISOString().split('T')[0]
    const userClassName = localStorage.getItem('className')
    const filename = userClassName ? `${userClassName}_students_${dateStr}.xlsx` : `students_${dateStr}.xlsx`
    link.download = filename

    // 触发下载
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (error) {
    console.error('导出失败:', error)
    alert('导出失败: ' + error.message)
  }
}

// 修复学生账号
const handleFixAccounts = async () => {
  if (!confirm('此操作将为所有现有学生创建登录账号（学号作为用户名，密码默认123456）。\n是否继续？')) {
    return
  }

  try {
    const response = await studentApi.fixStudentAccounts()
    alert(response.message || '账号修复完成')
    loadStudents()
  } catch (error) {
    console.error('修复失败:', error)
    alert('修复失败: ' + error.message)
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadStudents()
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

.search-bar {
  position: relative;
}

.search-bar input {
  padding: 10px 16px 10px 36px;
  border-radius: var(--radius-l);
  border: 1px solid transparent;
  background: #EAEAEA;
  width: 240px;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
}

.search-bar input:focus {
  background: #fff;
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(0, 113, 227, 0.1);
}

.search-bar i {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-secondary);
  font-size: 14px;
}

.btn-primary,
.btn-danger,
.btn-export,
.btn-fix {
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
}

.btn-primary {
  background-color: var(--primary);
}

.btn-danger {
  background-color: var(--danger);
}

.btn-export {
  background-color: var(--warning);
}

.btn-fix {
  background-color: #8E8E93;
}

.btn-primary:hover,
.btn-danger:hover,
.btn-export:hover,
.btn-fix:hover {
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
</style>
