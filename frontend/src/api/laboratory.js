import request from '@/utils/request'

export function getLaboratoryList() {
  return request.get('/laboratory/list')
}

export function getLaboratoryPage(params) {
  return request.get('/laboratory/page', { params })
}

export function getLaboratoryById(id) {
  return request.get(`/laboratory/${id}`)
}

export function addLaboratory(data) {
  return request.post('/laboratory', data)
}

export function updateLaboratory(data) {
  return request.put('/laboratory', data)
}

export function deleteLaboratory(id) {
  return request.delete(`/laboratory/${id}`)
}

export function getEquipmentList() {
  return request.get('/equipment/list')
}

export function getEquipmentPage(params) {
  return request.get('/equipment/page', { params })
}

export function getEquipmentById(id) {
  return request.get(`/equipment/${id}`)
}

export function getEquipmentByLabId(laboratoryId) {
  return request.get(`/equipment/by-lab/${laboratoryId}`)
}

export function addEquipment(data) {
  return request.post('/equipment', data)
}

export function updateEquipment(data) {
  return request.put('/equipment', data)
}

export function deleteEquipment(id) {
  return request.delete(`/equipment/${id}`)
}
