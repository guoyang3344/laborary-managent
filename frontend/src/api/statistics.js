import request from '@/utils/request'

export function getOverview() {
  return request.get('/statistics/overview')
}

export function getLaboratoryStatistics(params) {
  return request.get('/statistics/laboratory', { params })
}

export function getMonthlyStatistics(params) {
  return request.get('/statistics/monthly', { params })
}

export function getUtilizationRate(laboratoryId, params) {
  return request.get(`/statistics/utilization/${laboratoryId}`, { params })
}

export function getTopLaboratories(limit) {
  return request.get('/statistics/top-laboratories', { params: { limit } })
}

export function getUserUsageStatistics(userId) {
  return request.get(`/statistics/user-usage/${userId}`)
}

export function getUsageRecordPage(params) {
  return request.get('/usage-record/page', { params })
}

export function getUsageRecordById(id) {
  return request.get(`/usage-record/${id}`)
}

export function addUsageRecord(data) {
  return request.post('/usage-record', data)
}

export function updateUsageRecord(data) {
  return request.put('/usage-record', data)
}

export function deleteUsageRecord(id) {
  return request.delete(`/usage-record/${id}`)
}

export function getViolationPage(params) {
  return request.get('/violation/page', { params })
}

export function getViolationById(id) {
  return request.get(`/violation/${id}`)
}

export function addViolation(data) {
  return request.post('/violation', data)
}

export function handleViolation(id, data) {
  return request.post(`/violation/handle/${id}`, data)
}
