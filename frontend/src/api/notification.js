import request from './request'

// 创建公告
export function createNotification(data) {
  return request({ url: '/notification', method: 'post', data })
}

// 更新公告
export function updateNotification(id, data) {
  return request({ url: `/notification/${id}`, method: 'put', data })
}

// 删除公告
export function deleteNotification(id) {
  return request({ url: `/notification/${id}`, method: 'delete' })
}

// 查询公告详情
export function getNotification(id) {
  return request({ url: `/notification/${id}`, method: 'get' })
}

// 公告分页列表
export function pageNotification(params) {
  return request({ url: '/notification', method: 'get', params })
}
