import request from './request'

export function getDashboardStats() {
  return request.get('/api/admin/dashboard/stats')
}

export function getPackagePage(params) {
  return request.get('/api/admin/packages', { params })
}

export function getPackageDetail(id) {
  return request.get(`/api/admin/packages/${id}`)
}

export function inboundPackage(data) {
  return request.post('/api/admin/packages/inbound', data)
}

export function adminPickup(id) {
  return request.post(`/api/admin/packages/${id}/pickup`)
}

export function deletePackage(id) {
  return request.delete(`/api/admin/packages/${id}`)
}

export function getUserPage(params) {
  return request.get('/api/admin/users', { params })
}

export function saveUser(data) {
  return request.post('/api/admin/users', data)
}

export function updateUserStatus(id, status) {
  return request.put(`/api/admin/users/${id}/status`, { status })
}

export function deleteUser(id) {
  return request.delete(`/api/admin/users/${id}`)
}

export function getAdminCouriers() {
  return request.get('/api/admin/couriers')
}

export function saveCourier(data) {
  return request.post('/api/admin/couriers', data)
}

export function deleteCourier(id) {
  return request.delete(`/api/admin/couriers/${id}`)
}

export function getLogPage(params) {
  return request.get('/api/admin/logs', { params })
}
