import request from '@/utils/request'

// 查询场地申报审批记录列表
export function listApproval(query) {
  return request({
    url: '/manage/approval/list',
    method: 'get',
    params: query
  })
}

// 查询场地申报审批记录详细
export function getApproval(approvalId) {
  return request({
    url: '/manage/approval/' + approvalId,
    method: 'get'
  })
}

// 新增场地申报审批记录
export function addApproval(data) {
  return request({
    url: '/manage/approval',
    method: 'post',
    data: data
  })
}

// 修改场地申报审批记录
export function updateApproval(data) {
  return request({
    url: '/manage/approval',
    method: 'put',
    data: data
  })
}

// 删除场地申报审批记录
export function delApproval(approvalId) {
  return request({
    url: '/manage/approval/' + approvalId,
    method: 'delete'
  })
}
