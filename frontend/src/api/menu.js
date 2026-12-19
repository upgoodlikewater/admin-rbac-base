import request from './request'

export const getMenuTree = () => request.get('/system/menus/tree')

export const createMenu = (data) => request.post('/system/menus', data)

export const updateMenu = (id, data) => request.put(`/system/menus/${id}`, data)

export const deleteMenu = (id) => request.delete(`/system/menus/${id}`)
