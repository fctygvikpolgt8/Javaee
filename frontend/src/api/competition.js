import request from './request'

// 创建竞赛
export function createCompetition(data) {
  return request({ url: '/competition', method: 'post', data })
}

// 查询竞赛详情
export function getCompetition(id) {
  return request({ url: `/competition/${id}`, method: 'get' })
}

// 竞赛分页列表
export function pageCompetition(params) {
  return request({ url: '/competition', method: 'get', params })
}

// 更新竞赛
export function updateCompetition(id, data) {
  return request({ url: `/competition/${id}`, method: 'put', data })
}

// 删除竞赛
export function deleteCompetition(id) {
  return request({ url: `/competition/${id}`, method: 'delete' })
}

// 发布竞赛
export function publishCompetition(id) {
  return request({ url: `/competition/${id}/publish`, method: 'put' })
}

// 下架竞赛
export function unpublishCompetition(id) {
  return request({ url: `/competition/${id}/unpublish`, method: 'put' })
}

// 开放报名
export function openRegistrationCompetition(id) {
  return request({ url: `/competition/${id}/open-registration`, method: 'put' })
}

// 开始竞赛
export function startCompetition(id) {
  return request({ url: `/competition/${id}/start`, method: 'put' })
}

// 结束竞赛
export function endCompetition(id) {
  return request({ url: `/competition/${id}/end`, method: 'put' })
}
