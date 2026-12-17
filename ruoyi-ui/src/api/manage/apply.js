import request from '@/utils/request'

// 查询场地申报单列表
export function listApply(query) {
  return request({
    url: '/manage/apply/list',
    method: 'get',
    params: query
  })
}

// 查询场地申报单详细
export function getApply(applyId) {
  return request({
    url: '/manage/apply/' + applyId,
    method: 'get'
  })
}

// 新增场地申报单
export function addApply(data) {
  return request({
    url: '/manage/apply',
    method: 'post',
    data: data
  })
}

// 提交场地申报（自动生成单号、填充申请人、校验冲突并写入审批记录）
export function submitApply(data) {
  return request({
    url: '/manage/apply/submit',
    method: 'post',
    data: data
  })
}

// 查询我的场地申报列表
export function listMyApply(query) {
  return request({
    url: '/manage/apply/my/list',
    method: 'get',
    params: query
  })
}

// 审批场地申报（status：1 通过 / 2 驳回）
export function approveApply(data) {
  return request({
    url: '/manage/apply/approve',
    method: 'put',
    data: data
  })
}

// 撤回场地申报
export function withdrawApply(applyId) {
  return request({
    url: '/manage/apply/withdraw/' + applyId,
    method: 'put'
  })
}

// 修改场地申报单
export function updateApply(data) {
  return request({
    url: '/manage/apply',
    method: 'put',
    data: data
  })
}

// 删除场地申报单
export function delApply(applyId) {
  return request({
    url: '/manage/apply/' + applyId,
    method: 'delete'
  })
}
