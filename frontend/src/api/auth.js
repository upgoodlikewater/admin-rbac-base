import request from './request'

/** 登录，返回 { token, userId, username, nickname } */
export const login = (data) => request.post('/auth/login', data)

/** 退出登录 */
export const logout = () => request.post('/auth/logout')

/** 当前登录用户信息、角色、权限标识、菜单树 */
export const getMe = () => request.get('/auth/me')
