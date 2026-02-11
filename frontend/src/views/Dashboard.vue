<template>
  <main class="main-content">
    <header class="header">
      <div class="page-title">
        <h1>{{ pageTitle }}</h1>
        <p>{{ pageSubtitle }}</p>
      </div>
      <div class="actions">
        <div class="date-info">
          <i class="fa-solid fa-calendar"></i>
          {{ currentDate }}
        </div>
      </div>
    </header>

    <StatsCards :students="students" :classCount="classCount" />

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h3>快捷操作</h3>
      <div class="action-grid">
        <router-link to="/students" class="action-card">
          <div class="action-icon" style="background: rgba(0, 113, 227, 0.1);">
            <i class="fa-solid fa-user-plus" style="color: var(--primary);"></i>
          </div>
          <div class="action-content">
            <h4>添加学生</h4>
            <p>录入新学生信息</p>
          </div>
        </router-link>

        <router-link to="/grades" class="action-card">
          <div class="action-icon" style="background: rgba(52, 199, 89, 0.1);">
            <i class="fa-solid fa-plus-circle" style="color: var(--success);"></i>
          </div>
          <div class="action-content">
            <h4>录入成绩</h4>
            <p>为学生添加课程成绩</p>
          </div>
        </router-link>

        <a href="#" @click.prevent="handleExport" class="action-card" :class="{ 'disabled': isExporting }">
          <div class="action-icon" style="background: rgba(255, 159, 10, 0.1);">
            <i class="fa-solid fa-file-export" style="color: var(--warning);"></i>
          </div>
          <div class="action-content">
            <h4>导出数据</h4>
            <p>导出学生信息和成绩</p>
          </div>
        </a>

        <router-link to="/settings" class="action-card">
          <div class="action-icon" style="background: rgba(142, 142, 147, 0.1);">
            <i class="fa-solid fa-gear" style="color: var(--text-secondary);"></i>
          </div>
          <div class="action-content">
            <h4>系统设置</h4>
            <p>配置系统参数</p>
          </div>
        </router-link>
      </div>
    </div>

  </main>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import StatsCards from '../components/StatsCards.vue'
import studentApi from '../api/student'
import classApi from '../api/class'

const students = ref([])
const classCount = ref(0)
const currentDate = ref('')

// 获取用户角色和班级
const userRole = localStorage.getItem('role')
const userClassName = localStorage.getItem('className')

// 动态页面标题
const pageTitle = computed(() => {
  if (userRole === 'TEACHER' && userClassName) {
    return `${userClassName}`
  }
  return '系统概览'
})

const pageSubtitle = computed(() => {
  if (userRole === 'TEACHER' && userClassName) {
    return `班级数据统计与管理`
  }
  return '查看系统整体运行状态与数据统计'
})

onMounted(async () => {
  // 获取当前日期
  const now = new Date()
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  currentDate.value = now.toLocaleDateString('zh-CN', options)

  // 获取用户角色和班级
  const userRole = localStorage.getItem('role')
  const userClassName = localStorage.getItem('className')

  // 加载学生数据
  try {
    let response
    if (userRole === 'TEACHER' && userClassName) {
      // 教师只加载自己班级的学生
      response = await studentApi.getStudentsByClass(userClassName)
    } else {
      // 管理员和学生加载所有学生
      response = await studentApi.getAllStudents()
    }
    students.value = response.data || []
  } catch (error) {
    console.error('加载学生数据失败:', error)
    students.value = []
  }

  // 加载班级数据
  try {
    if (userRole === 'TEACHER' && userClassName) {
      // 教师只有1个班级（自己的班级）
      classCount.value = 1
    } else {
      // 管理员显示所有班级，学生显示所有班级
      const response = await classApi.getAllClasses()
      classCount.value = (response.data || []).length
    }
  } catch (error) {
    console.error('加载班级数据失败:', error)
    classCount.value = 0
  }
})

const isExporting = ref(false)

const handleExport = async () => {
  if (isExporting.value) return

  isExporting.value = true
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

    // 生成文件名：教师显示班级名，管理员显示students
    const now = new Date()
    const dateStr = now.toISOString().split('T')[0]
    const filename = userClassName ? `${userClassName}_${dateStr}.xlsx` : `students_${dateStr}.xlsx`
    link.download = filename

    // 触发下载
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    alert('导出成功！文件已下载')
  } catch (error) {
    console.error('导出失败:', error)
    alert('导出失败: ' + (error.message || '未知错误'))
  } finally {
    isExporting.value = false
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

.date-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--bg-card);
  border-radius: 99px;
  font-size: 14px;
  color: var(--text-secondary);
}

.date-info i {
  color: var(--primary);
}

.quick-actions {
  margin-bottom: 32px;
}

.quick-actions h3 {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 20px;
  color: var(--text-main);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
}

.action-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  transition: all 0.2s;
  text-decoration: none;
  cursor: pointer;
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.action-card.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}

.action-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.action-content h4 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
  margin-bottom: 4px;
}

.action-content p {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
}
</style>
