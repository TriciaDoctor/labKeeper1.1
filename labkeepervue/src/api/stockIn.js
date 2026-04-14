import request from '@/utils/request'

export function getStockInList(params) {
  return request.get('/stock-in', { params })
}

export function getStockInById(id) {
  return request.get(`/stock-in/${id}`)
}

export function createStockIn(data) {
  return request.post('/stock-in', data)
}

export function deleteStockIn(id) {
  return request.delete(`/stock-in/${id}`)
}
