import request from './request'

/**
 * 获取操作日志列表
 */
export function getOperationLogList() {
  return request({
    url: '/log/list',
    method: 'get'
  })
}
