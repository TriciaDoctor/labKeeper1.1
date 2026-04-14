import request from '@/utils/request'

export function getTopConsumed() {
  return request({
    url: '/dashboard/top-consumed',
    method: 'get'
  })
}

export function getExpiringItems() {
  return request({
    url: '/dashboard/expiring-items',
    method: 'get'
  })
}
