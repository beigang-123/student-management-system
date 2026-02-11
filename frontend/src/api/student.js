import request from './request'

/**
 * 学生管理 API
 */
const studentApi = {
  /**
   * 获取所有学生列表
   */
  getAllStudents() {
    return request({
      url: '/students',
      method: 'get'
    })
  },

  /**
   * 根据ID查询学生
   */
  getStudentById(id) {
    return request({
      url: `/students/${id}`,
      method: 'get'
    })
  },

  /**
   * 根据学号查询学生
   */
  getStudentByNumber(studentNumber) {
    return request({
      url: `/students/number/${studentNumber}`,
      method: 'get'
    })
  },

  /**
   * 根据姓名模糊查询
   */
  searchByName(name) {
    return request({
      url: '/students/search',
      method: 'get',
      params: { name }
    })
  },

  /**
   * 根据专业查询
   */
  getStudentsByMajor(major) {
    return request({
      url: `/students/major/${major}`,
      method: 'get'
    })
  },

  /**
   * 根据班级查询
   */
  getStudentsByClass(className) {
    return request({
      url: `/students/class/${className}`,
      method: 'get'
    })
  },

  /**
   * 创建学生
   */
  createStudent(data) {
    return request({
      url: '/students',
      method: 'post',
      data
    })
  },

  /**
   * 更新学生信息
   */
  updateStudent(id, data) {
    return request({
      url: `/students/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除学生
   */
  deleteStudent(id) {
    return request({
      url: `/students/${id}`,
      method: 'delete'
    })
  },

  /**
   * 批量删除学生
   */
  batchDeleteStudents(ids) {
    return request({
      url: '/students/batch',
      method: 'delete',
      data: ids
    })
  },

  /**
   * 导出学生列表为Word文档
   */
  exportStudentsToWord() {
    return request({
      url: '/students/export',
      method: 'get',
      responseType: 'blob'
    })
  },

  /**
   * 修复学生账号（为现有学生创建用户账号）
   */
  fixStudentAccounts() {
    return request({
      url: '/students/fix-accounts',
      method: 'post'
    })
  }
}

export default studentApi
