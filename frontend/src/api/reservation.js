import request from '@/utils/request'

export function getReservationPage(params) {
  return request.get('/reservation/page', { params })
}

export function getReservationById(id) {
  return request.get(`/reservation/${id}`)
}

export function getReservationsByDate(date) {
  return request.get('/reservation/by-date', { params: { date } })
}

export function getReservationsByLabAndDate(laboratoryId, date) {
  return request.get('/reservation/by-lab-date', { params: { laboratoryId, date } })
}

export function checkConflict(params) {
  return request.get('/reservation/check-conflict', { params })
}

export function getAvailableTimeSlots(laboratoryId, date) {
  return request.get('/reservation/available-slots', { params: { laboratoryId, date } })
}

export function addReservation(data) {
  return request.post('/reservation', data)
}

export function updateReservation(data) {
  return request.put('/reservation', data)
}

export function cancelReservation(id, userId) {
  return request.post(`/reservation/cancel/${id}`, null, { params: { userId } })
}

export function getPendingApprovals(params) {
  return request.get('/approval/pending', { params })
}

export function approve(data) {
  return request.post('/approval/approve', data)
}

export function reject(data) {
  return request.post('/approval/reject', data)
}

export function changeReservation(data) {
  return request.post('/approval/change', data)
}

export function completeReservation(id) {
  return request.post(`/approval/complete/${id}`)
}

export function getMyReservations(params) {
  return request.get('/approval/my-reservations', { params })
}
