import request from './request'

/** 登录 {username, password} -> {token, user} */
export const login = (data) => request.post('/auth/login', data)

/** 取当前登录用户 */
export const getMe = () => request.get('/auth/me')

/** 退出登录 */
export const logout = () => request.post('/auth/logout')
