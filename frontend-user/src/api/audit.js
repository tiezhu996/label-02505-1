import request from './request'

export function getAuditLogList() {
  return request({
    url: '/audit/list',
    method: 'get'
  })
}
