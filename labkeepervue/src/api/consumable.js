import request from '@/utils/request'

export function getConsumableList(params) {
  return request.get('/consumables', { params })
}

export function getConsumableById(id) {
  return request.get(`/consumables/${id}`)
}

export function createConsumable(data) {
  return request.post('/consumables', data)
}

export function updateConsumable(id, data) {
  return request.put(`/consumables/${id}`, data)
}

export function deleteConsumable(id) {
  return request.delete(`/consumables/${id}`)
}
