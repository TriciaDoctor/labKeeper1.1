import request from '@/utils/request'

export function getStockOutList(params) {
  return request.get('/stock-out', { params })
}

export function getStockOutById(id) {
  return request.get(`/stock-out/${id}`)
}

export function createStockOut(data) {
  return request.post('/stock-out', data)
}

export function deleteStockOut(id) {
  return request.delete(`/stock-out/${id}`)
}
