import request from './request'

export const pageUsers = (params) => request.get('/system/users', { params })

export const getUser = (id) => request.get(`/system/users/${id}`)

export const createUser = (data) => request.post('/system/users', data)

export const updateUser = (id, data) => request.put(`/system/users/${id}`, data)

export const deleteUser = (id) => request.delete(`/system/users/${id}`)

export const resetPassword = (id, newPassword) =>
  request.put(`/system/users/${id}/password/reset`, { newPassword })
