import request from './request'

/**
 * 班级管理 API
 */
const classApi = {
  /**
   * 获取所有班级列表
   */
  getAllClasses() {
    return request({
      url: '/classes',
      method: 'get'
    })
  },

  /**
   * 根据ID查询班级
   */
  getClassById(id) {
    return request({
      url: `/classes/${id}`,
      method: 'get'
    })
  },

  /**
   * 创建班级
   */
  createClass(data) {
    return request({
      url: '/classes',
      method: 'post',
      data
    })
  },

  /**
   * 更新班级
   */
  updateClass(id, data) {
    return request({
      url: `/classes/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除班级
   */
  deleteClass(id) {
    return request({
      url: `/classes/${id}`,
      method: 'delete'
    })
  }
}

export default classApi
