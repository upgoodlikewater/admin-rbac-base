import request from './request'

export const pageDicts = (params) => request.get('/system/dicts', { params })

export const createDict = (data) => request.post('/system/dicts', data)

export const updateDict = (id, data) => request.put(`/system/dicts/${id}`, data)

export const deleteDict = (id) => request.delete(`/system/dicts/${id}`)
