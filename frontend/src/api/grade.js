import request from './request'

/**
 * 成绩管理 API
 */
const gradeApi = {
  /**
   * 获取所有成绩列表
   */
  getAllGrades() {
    return request({
      url: '/grades',
      method: 'get'
    })
  },

  /**
   * 根据ID查询成绩
   */
  getGradeById(id) {
    return request({
      url: `/grades/${id}`,
      method: 'get'
    })
  },

  /**
   * 根据学号查询成绩
   */
  getGradesByStudentNumber(studentNumber) {
    return request({
      url: `/grades/student/${studentNumber}`,
      method: 'get'
    })
  },

  /**
   * 根据课程名称查询成绩
   */
  getGradesByCourse(courseName) {
    return request({
      url: `/grades/course/${courseName}`,
      method: 'get'
    })
  },

  /**
   * 创建成绩
   */
  createGrade(data) {
    return request({
      url: '/grades',
      method: 'post',
      data
    })
  },

  /**
   * 更新成绩
   */
  updateGrade(id, data) {
    return request({
      url: `/grades/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除成绩
   */
  deleteGrade(id) {
    return request({
      url: `/grades/${id}`,
      method: 'delete'
    })
  },

  /**
   * 批量删除成绩
   */
  batchDeleteGrades(ids) {
    return request({
      url: '/grades/batch',
      method: 'delete',
      data: ids
    })
  },

  /**
   * 根据学年查询成绩
   */
  getGradesByAcademicYear(academicYear) {
    return request({
      url: `/grades/academic-year/${academicYear}`,
      method: 'get'
    })
  },

  /**
   * 获取成绩统计信息
   */
  getGradeStatistics() {
    return request({
      url: '/grades/statistics',
      method: 'get'
    })
  },

  /**
   * 导出成绩为Word文档
   */
  exportGradesToWord() {
    return request({
      url: '/grades/export',
      method: 'get',
      responseType: 'blob'
    })
  }
}

export default gradeApi
