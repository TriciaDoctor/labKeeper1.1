import request from '@/utils/request'

export function getUserList(params) {
  return request.get('/users', { params })
}

export function getUserById(id) {
  return request.get(`/users/${id}`)
}

export function createUser(data) {
  return request.post('/users', data)
}

export function updateUser(id, data) {
  return request.put(`/users/${id}`, data)
}

export function updateUserStatus(id, status) {
  return request.put(`/users/${id}/status`, { status })
}

export function deleteUser(id) {
  return request.delete(`/users/${id}`)
}

export function changePassword(data) {
  return request.put('/users/change-password', data)
}
