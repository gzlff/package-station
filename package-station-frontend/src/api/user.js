import request from './request'

export function getPendingPackages(phone) {
  return request.get('/api/user/packages/pending', { params: { phone } })
}

export function getHistoryPackages(params) {
  return request.get('/api/user/packages/history', { params })
}

export function userPickup(id) {
  return request.post(`/api/user/packages/${id}/pickup`)
}

export function getUserPackageDetail(id) {
  return request.get(`/api/user/packages/${id}`)
}
