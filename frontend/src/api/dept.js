import request from './request'

export const getDeptTree = () => request.get('/system/depts')

export const createDept = (data) => request.post('/system/depts', data)

export const updateDept = (id, data) => request.put(`/system/depts/${id}`, data)

export const deleteDept = (id) => request.delete(`/system/depts/${id}`)
