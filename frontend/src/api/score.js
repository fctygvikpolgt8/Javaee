import request from './request'

// 录入成绩
export function createScore(data) {
  return request({ url: '/score', method: 'post', data })
}

// 修改成绩
export function updateScore(id, data) {
  return request({ url: `/score/${id}`, method: 'put', data })
}

// 删除成绩
export function deleteScore(id) {
  return request({ url: `/score/${id}`, method: 'delete' })
}

// 查询成绩详情
export function getScore(id) {
  return request({ url: `/score/${id}`, method: 'get' })
}

// 成绩分页列表
export function pageScore(params) {
  return request({ url: '/score', method: 'get', params })
}

// 批量导入成绩
export function importScore(data) {
  return request({ url: '/score/import', method: 'post', data })
}

// 发布成绩
export function publishScore(competitionId) {
  return request({ url: `/score/publish/${competitionId}`, method: 'put' })
}

// 发布获奖名单
export function publishAwards(competitionId) {
  return request({ url: `/score/publish-awards/${competitionId}`, method: 'put' })
}
