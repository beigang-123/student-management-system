import request from './request'

/**
 * 用户管理 API
 */
const userApi = {
  /**
   * 获取所有用户列表
   */
  getAllUsers() {
    return request({
      url: '/users',
      method: 'get'
    })
  },

  /**
   * 根据角色获取用户
   */
  getUsersByRole(role) {
    return request({
      url: `/users/role/${role}`,
      method: 'get'
    })
  },

  /**
   * 根据ID查询用户
   */
  getUserById(id) {
    return request({
      url: `/users/${id}`,
      method: 'get'
    })
  },

  /**
   * 创建用户
   */
  createUser(data) {
    return request({
      url: '/users',
      method: 'post',
      data
    })
  },

  /**
   * 更新用户
   */
  updateUser(id, data) {
    return request({
      url: `/users/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除用户
   */
  deleteUser(id) {
    return request({
      url: `/users/${id}`,
      method: 'delete'
    })
  },

  /**
   * 修改密码
   */
  changePassword(data) {
    return request({
      url: '/auth/change-password',
      method: 'post',
      data
    })
  }
}

export default userApi
