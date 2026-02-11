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
            placeholder="搜索课程名称..."
            @input="handleSearch"
          >
        </div>
        <div class="filter-bar">
          <select v-model="selectedAcademicYear" @change="handleAcademicYearChange">
            <option value="">全部学年</option>
            <option value="2023-2024">2023-2024</option>
            <option value="2024-2025">2024-2025</option>
            <option value="2025-2026">2025-2026</option>
          </select>
        </div>
        <button
          v-if="selectedGrades.length > 0"
          class="btn-danger"
          @click="handleBatchDelete"
        >
          <i class="fa-solid fa-trash"></i>
          批量删除 ({{ selectedGrades.length }})
        </button>
        <button class="btn-primary" @click="handleAdd">
          <i class="fa-solid fa-plus"></i>
          录入成绩
        </button>
        <button class="btn-export" @click="handleExport">
          <i class="fa-solid fa-file-export"></i>
          导出
        </button>
      </div>
    </header>

    <GradeStats :grades="grades" />

    <!-- 错误提示 -->
    <div v-if="errorMessage" class="error-banner">
      <i class="fa-solid fa-circle-exclamation"></i>
      <div>
        <strong>连接失败</strong>
        <p>{{ errorMessage }}</p>
      </div>
      <button @click="loadGrades" class="retry-btn">
        <i class="fa-solid fa-rotate-right"></i>
        重试
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <i class="fa-solid fa-spinner fa-spin"></i>
      <p>加载中...</p>
    </div>

    <GradeTable
      ref="tableRef"
      :grades="displayGrades"
      @edit="handleEdit"
      @delete="handleDeleteOne"
      @select-change="handleSelectionChange"
    />

    <GradeForm
      :visible="formVisible"
      :grade="currentGrade"
      :students="students"
      @close="handleCloseForm"
      @submit="handleFormSubmit"
      @add-course="handleAddCourse"
    />
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import GradeStats from '../components/GradeStats.vue'
import GradeTable from '../components/GradeTable.vue'
import GradeForm from '../components/GradeForm.vue'
import gradeApi from '../api/grade'
import studentApi from '../api/student'

const grades = ref([])
const displayGrades = ref([])
const students = ref([])
const searchKeyword = ref('')
const selectedAcademicYear = ref('')
const formVisible = ref(false)
const currentGrade = ref(null)
const selectedGrades = ref([])
const tableRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')
const isExporting = ref(false)

// 计算页面标题和副标题
const userRole = localStorage.getItem('role')
const userClassName = localStorage.getItem('className')
const pageTitle = userRole === 'TEACHER' && userClassName ? `${userClassName} - 成绩管理` : '成绩管理'
const pageSubtitle = userRole === 'TEACHER' && userClassName ? `管理${userClassName}的学生成绩` : '管理学生课程成绩信息'

// 加载所有成绩数据
const loadGrades = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await gradeApi.getAllGrades()
    let allGrades = response.data || []

    // 如果是教师且有管理的班级，筛选该班级学生的成绩
    if (userRole === 'TEACHER' && userClassName) {
      // 先获取该班级的学生列表，得到学号列表
      const studentsResponse = await studentApi.getStudentsByClass(userClassName)
      const classStudents = studentsResponse.data || []
      const classStudentNumbers = new Set(classStudents.map(s => s.studentNumber))

      // 筛选出这些学生的成绩
      grades.value = allGrades.filter(g => classStudentNumbers.has(g.studentNumber))
    } else {
      grades.value = allGrades
    }

    displayGrades.value = grades.value
  } catch (error) {
    console.error('加载成绩数据失败:', error)
    errorMessage.value = '无法连接到后端服务，请确保后端服务已启动'
    // 使用模拟数据演示
    grades.value = getMockGrades()
    displayGrades.value = grades.value
  } finally {
    loading.value = false
  }
}

// 加载学生列表
const loadStudents = async () => {
  try {
    // 如果是教师且有管理的班级，只加载该班级的学生
    if (userRole === 'TEACHER' && userClassName) {
      const response = await studentApi.getStudentsByClass(userClassName)
      students.value = response.data || []
    } else {
      const response = await studentApi.getAllStudents()
      students.value = response.data || []
    }
  } catch (error) {
    console.error('加载学生数据失败:', error)
    students.value = []
  }
}

// 模拟数据（用于演示）
const getMockGrades = () => {
  return [
    { id: 1, studentNumber: '2024001', studentName: '张三', courseName: '高等数学', score: 85, semester: '第一学期', academicYear: '2024-2025', remark: '' },
    { id: 2, studentNumber: '2024001', studentName: '张三', courseName: '大学英语', score: 78, semester: '第一学期', academicYear: '2024-2025', remark: '' },
    { id: 3, studentNumber: '2024002', studentName: '李四', courseName: '高等数学', score: 92, semester: '第一学期', academicYear: '2024-2025', remark: '优秀' },
    { id: 4, studentNumber: '2024002', studentName: '李四', courseName: '大学英语', score: 88, semester: '第一学期', academicYear: '2024-2025', remark: '' },
    { id: 5, studentNumber: '2024003', studentName: '王五', courseName: '高等数学', score: 56, semester: '第一学期', academicYear: '2024-2025', remark: '需补考' },
    { id: 6, studentNumber: '2024003', studentName: '王五', courseName: '大学英语', score: 65, semester: '第一学期', academicYear: '2024-2025', remark: '' },
    { id: 7, studentNumber: '2024004', studentName: '赵六', courseName: '高等数学', score: 95, semester: '第一学期', academicYear: '2024-2025', remark: '优秀' },
    { id: 8, studentNumber: '2024004', studentName: '赵六', courseName: '大学英语', score: 90, semester: '第一学期', academicYear: '2024-2025', remark: '' },
  ]
}

// 搜索成绩
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    displayGrades.value = grades.value
    return
  }

  // 前端搜索
  displayGrades.value = grades.value.filter(g =>
    g.courseName?.includes(searchKeyword.value) ||
    g.studentName?.includes(searchKeyword.value) ||
    g.studentNumber?.includes(searchKeyword.value)
  )
}

// 学年筛选
const handleAcademicYearChange = async () => {
  if (!selectedAcademicYear.value) {
    displayGrades.value = grades.value
    return
  }

  try {
    const response = await gradeApi.getGradesByAcademicYear(selectedAcademicYear.value)
    displayGrades.value = response.data || []
  } catch (error) {
    console.error('学年筛选失败:', error)
    // 前端筛选作为后备
    displayGrades.value = grades.value.filter(g => g.academicYear === selectedAcademicYear.value)
  }
}

// 添加成绩
const handleAdd = () => {
  currentGrade.value = null
  formVisible.value = true
}

// 编辑成绩
const handleEdit = (grade) => {
  currentGrade.value = { ...grade }
  formVisible.value = true
}

// 关闭表单
const handleCloseForm = () => {
  formVisible.value = false
  currentGrade.value = null
}

// 提交表单
const handleFormSubmit = async (formData, isEdit) => {
  try {
    if (isEdit) {
      await gradeApi.updateGrade(formData.id, formData)
      alert('成绩信息更新成功')
    } else {
      await gradeApi.createGrade(formData)
      alert('成绩录入成功')
    }
    handleCloseForm()
    loadGrades()
  } catch (error) {
    console.error('操作失败:', error)
    // 显示后端返回的错误信息
    const errorMsg = error.response?.data?.message || error.message || '操作失败'
    alert('操作失败: ' + errorMsg)
  }
}

// 删除单个成绩
const handleDeleteOne = async (grade) => {
  if (!confirm(`确定要删除 ${grade.studentName} 的 ${grade.courseName} 成绩吗?`)) {
    return
  }

  try {
    await gradeApi.deleteGrade(grade.id)
    alert('删除成功')
    loadGrades()
  } catch (error) {
    console.error('删除失败:', error)
    // 演示模式：从本地删除
    grades.value = grades.value.filter(g => g.id !== grade.id)
    displayGrades.value = grades.value
    alert('删除成功（演示模式）')
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (!confirm(`确定要删除选中的 ${selectedGrades.value.length} 条成绩记录吗?`)) {
    return
  }

  try {
    // 使用批量删除API
    await gradeApi.batchDeleteGrades(selectedGrades.value)
    alert('批量删除成功')
    if (tableRef.value) {
      tableRef.value.clearSelection()
    }
    loadGrades()
  } catch (error) {
    console.error('批量删除失败:', error)
    const errorMsg = error.response?.data?.message || error.message || '批量删除失败'
    alert('批量删除失败: ' + errorMsg)
  }
}

// 选择变化
const handleSelectionChange = (ids) => {
  selectedGrades.value = ids
}

// 添加新课程
const handleAddCourse = (courseName) => {
  console.log('新课程已添加:', courseName)
}

// 导出成绩
const handleExport = async () => {
  if (isExporting.value) return

  isExporting.value = true
  try {
    const response = await gradeApi.exportGradesToWord()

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
    link.download = `grades_${dateStr}.xlsx`

    // 触发下载
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    alert('导出成功！文件已下载')
  } catch (error) {
    console.error('导出失败:', error)
    alert('导出失败: ' + (error.message || '导出功能需要后端API支持'))
  } finally {
    isExporting.value = false
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadGrades()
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

.btn-primary,
.btn-danger,
.btn-export {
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

.btn-primary:hover,
.btn-danger:hover,
.btn-export:hover {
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
