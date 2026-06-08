import request from './request'

export function getLogList() {
  return request({
    url: '/log/list',
    method: 'get'
  })
}
