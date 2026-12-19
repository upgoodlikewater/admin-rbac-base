import request from './request'

export const pageLogs = (params) => request.get('/system/oper-logs', { params })
