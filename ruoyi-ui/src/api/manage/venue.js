import request from '@/utils/request'

// 查询场地信息列表
export function listVenue(query) {
  return request({
    url: '/manage/venue/list',
    method: 'get',
    params: query
  })
}

// 查询场地信息详细
export function getVenue(venueId) {
  return request({
    url: '/manage/venue/' + venueId,
    method: 'get'
  })
}

// 新增场地信息
export function addVenue(data) {
  return request({
    url: '/manage/venue',
    method: 'post',
    data: data
  })
}

// 修改场地信息
export function updateVenue(data) {
  return request({
    url: '/manage/venue',
    method: 'put',
    data: data
  })
}

// 删除场地信息
export function delVenue(venueId) {
  return request({
    url: '/manage/venue/' + venueId,
    method: 'delete'
  })
}
