import request from './request'

// 分页查询报名列表
export function pageRegistration(params) {
  return request({ url: '/registration', method: 'get', params })
}

// 导出报名名单
export function exportRegistration(competitionId) {
  return request({ url: `/registration/export/${competitionId}`, method: 'get' })
}
