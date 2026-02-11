import request from './request'

/**
 * 认证 API
 */
const authApi = {
  /**
   * 用户登录
   */
  login(data) {
    return request({
      url: '/auth/login',
      method: 'post',
      data
    })
  },

  /**
   * 验证Token
   */
  validateToken(token) {
    return request({
      url: '/auth/validate',
      method: 'get',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
  }
}

export default authApi
