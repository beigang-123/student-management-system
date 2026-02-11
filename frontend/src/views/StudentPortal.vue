<template>
  <main class="main-content">
    <header class="header">
      <div class="page-title">
        <h1>我的信息</h1>
        <p>查看个人信息和成绩</p>
      </div>
    </header>

    <!-- 个人信息卡片 -->
    <div class="info-card">
      <div class="info-header">
        <div class="avatar">
          <i class="fa-solid fa-user-graduate"></i>
        </div>
        <div class="user-info">
          <h2>{{ userName }}</h2>
          <p class="student-number">学号: {{ studentNumber }}</p>
        </div>
      </div>
      <div class="info-body">
        <div class="info-grid">
          <div class="info-item">
            <label>姓名</label>
            <span>{{ userName || '-' }}</span>
          </div>
          <div class="info-item">
            <label>性别</label>
            <span>{{ studentInfo.gender || '-' }}</span>
          </div>
          <div class="info-item">
            <label>年龄</label>
            <span>{{ studentInfo.age || '-' }}</span>
          </div>
          <div class="info-item">
            <label>专业</label>
            <span>{{ studentInfo.major || '-' }}</span>
          </div>
          <div class="info-item">
            <label>班级</label>
            <span>{{ studentInfo.className || '-' }}</span>
          </div>
          <div class="info-item">
            <label>邮箱</label>
            <span>{{ studentInfo.email || '-' }}</span>
          </div>
          <div class="info-item">
            <label>电话</label>
            <span>{{ studentInfo.phone || '-' }}</span>
          </div>
          <div class="info-item">
            <label>地址</label>
            <span>{{ studentInfo.address || '-' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 我的成绩 -->
    <div class="grades-section">
      <div class="section-header">
        <h3>我的成绩</h3>
      </div>

      <div v-if="loading" class="loading-container">
        <i class="fa-solid fa-spinner fa-spin"></i>
        <p>加载中...</p>
      </div>

      <div v-else-if="errorMessage" class="error-banner">
        <i class="fa-solid fa-circle-exclamation"></i>
        <div>
          <strong>加载失败</strong>
          <p>{{ errorMessage }}</p>
        </div>
        <button @click="loadMyGrades" class="retry-btn">
          <i class="fa-solid fa-rotate-right"></i>
          重试
        </button>
      </div>

      <div v-else class="grades-grid">
        <div v-for="grade in myGrades" :key="grade.id" class="grade-card">
          <div class="grade-header">
            <h4>{{ grade.courseName }}</h4>
            <span :class="['score-badge', getScoreClass(grade.score)]">
              {{ grade.score }}
            </span>
          </div>
          <div class="grade-info">
            <p><i class="fa-solid fa-calendar"></i> {{ grade.academicYear }} {{ grade.semester }}</p>
            <p :class="['status', getPassStatus(grade.score)]">
              <i :class="getPassStatus(grade.score) === 'pass' ? 'fa-solid fa-check-circle' : 'fa-solid fa-times-circle'"></i>
              {{ grade.score >= 60 ? '及格' : '不及格' }}
            </p>
          </div>
        </div>

        <div v-if="myGrades.length === 0" class="empty-state">
          <i class="fa-solid fa-folder-open"></i>
          <p>暂无成绩记录</p>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import gradeApi from '../api/grade'
import studentApi from '../api/student'

const userName = ref(localStorage.getItem('name') || '')
const studentNumber = ref('')
const studentInfo = ref({})
const myGrades = ref([])
const loading = ref(false)
const errorMessage = ref('')

// 加载学生信息
const loadStudentInfo = async () => {
  try {
    // 从localStorage获取学号（如果用户实体有学号字段）
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    studentNumber.value = user.studentNumber || ''

    if (studentNumber.value) {
      const response = await studentApi.getStudentByNumber(studentNumber.value)
      studentInfo.value = response.data || {}
    }
  } catch (error) {
    console.error('加载学生信息失败:', error)
  }
}

// 加载我的成绩
const loadMyGrades = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    studentNumber.value = user.studentNumber || ''

    if (!studentNumber.value) {
      errorMessage.value = '未找到学号信息'
      myGrades.value = []
      return
    }

    const response = await gradeApi.getGradesByStudentNumber(studentNumber.value)
    myGrades.value = response.data || []
  } catch (error) {
    console.error('加载成绩失败:', error)
    errorMessage.value = '无法连接到后端服务'
    myGrades.value = []
  } finally {
    loading.value = false
  }
}

// 获取成绩样式
const getScoreClass = (score) => {
  if (score >= 90) return 'excellent'
  if (score >= 80) return 'good'
  if (score >= 60) return 'pass'
  return 'fail'
}

// 获取及格状态
const getPassStatus = (score) => {
  return score >= 60 ? 'pass' : 'fail'
}

onMounted(() => {
  loadStudentInfo()
  loadMyGrades()
})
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

.info-card {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  margin-bottom: 32px;
  overflow: hidden;
}

.info-header {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-hover) 100%);
  padding: 32px;
  display: flex;
  align-items: center;
  gap: 20px;
  color: white;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
}

.user-info h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
}

.student-number {
  font-size: 14px;
  opacity: 0.9;
}

.info-body {
  padding: 32px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 500;
}

.info-item span {
  font-size: 15px;
  color: var(--text-main);
  font-weight: 500;
}

.grades-section {
  background: var(--bg-card);
  border-radius: var(--radius-l);
  box-shadow: var(--shadow);
  padding: 32px;
}

.section-header {
  margin-bottom: 24px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-main);
}

.loading-container {
  text-align: center;
  padding: 60px 20px;
}

.loading-container i {
  font-size: 32px;
  color: var(--primary);
  margin-bottom: 16px;
}

.loading-container p {
  color: var(--text-secondary);
  font-size: 14px;
}

.error-banner {
  background: rgba(255, 59, 48, 0.1);
  border: 1px solid rgba(255, 59, 48, 0.3);
  border-radius: var(--radius-l);
  padding: 20px;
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

.grades-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.grade-card {
  border: 1px solid var(--border-color);
  border-radius: var(--radius-m);
  padding: 20px;
  transition: all 0.2s;
}

.grade-card:hover {
  box-shadow: var(--shadow);
  transform: translateY(-2px);
}

.grade-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.grade-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-main);
}

.score-badge {
  font-size: 20px;
  font-weight: 700;
  padding: 4px 12px;
  border-radius: 99px;
}

.score-badge.excellent {
  background: rgba(52, 199, 89, 0.1);
  color: #34C759;
}

.score-badge.good {
  background: rgba(0, 113, 227, 0.1);
  color: #0071E3;
}

.score-badge.pass {
  background: rgba(255, 159, 10, 0.1);
  color: #FF9F0A;
}

.score-badge.fail {
  background: rgba(255, 59, 48, 0.1);
  color: #FF3B30;
}

.grade-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.grade-info p {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.grade-info p.status.pass {
  color: var(--success);
}

.grade-info p.status.fail {
  color: var(--danger);
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 16px;
  margin: 0;
}
</style>
