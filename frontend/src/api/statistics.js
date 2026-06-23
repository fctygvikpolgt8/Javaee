import request from './request'

// 获取竞赛概览统计
export function getStatisticsOverview() {
  return request({ url: '/statistics/overview', method: 'get' })
}

// 获取获奖统计
export function getAwardStatistics() {
  return request({ url: '/statistics/awards', method: 'get' })
}

// 获取热门竞赛排行
export function getPopularCompetitions(params) {
  return request({ url: '/statistics/popular', method: 'get', params })
}
