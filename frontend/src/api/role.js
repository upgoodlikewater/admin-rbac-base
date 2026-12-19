import request from './request'

export const listRoles = (params) => request.get('/system/roles', { params })

export const createRole = (data) => request.post('/system/roles', data)

export const updateRole = (id, data) => request.put(`/system/roles/${id}`, data)

export const deleteRole = (id) => request.delete(`/system/roles/${id}`)
