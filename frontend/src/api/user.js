import request from '@/utils/request'

export function login(data) {
  return request.post('/user/login', data)
}

export function getUserList(params) {
  return request.get('/user/page', { params })
}

export function getUserById(id) {
  return request.get(`/user/${id}`)
}

export function addUser(data) {
  return request.post('/user', data)
}

export function updateUser(data) {
  return request.put('/user', data)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

export function resetPassword(id) {
  return request.post(`/user/reset-password/${id}`)
}

export function getRoleList() {
  return request.get('/role/list')
}

export function getRolePage(params) {
  return request.get('/role/page', { params })
}

export function getRoleById(id) {
  return request.get(`/role/${id}`)
}

export function addRole(data) {
  return request.post('/role', data)
}

export function updateRole(data) {
  return request.put('/role', data)
}

export function deleteRole(id) {
  return request.delete(`/role/${id}`)
}
