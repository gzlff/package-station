import request from './request'

export function login(data) {
  return request.post('/api/auth/login', data)
}

export function getUserInfo() {
  return request.get('/api/auth/info')
}

export function updatePassword(data) {
  return request.put('/api/auth/password', data)
}

export function uploadFiles(files) {
  const formData = new FormData()
  files.forEach(file => formData.append('files', file))
  return request.post('/api/common/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getCouriers() {
  return request.get('/api/common/couriers')
}
