import request from './request'

export function getNotebookList() {
  return request.get('/notebook/list')
}

export function createNotebook(data) {
  return request.post('/notebook/create', data)
}

export function updateNotebook(data) {
  return request.put('/notebook/update', data)
}

export function deleteNotebook(id) {
  return request.delete(`/notebook/delete/${id}`)
}

export function updateNotebookSort(data) {
  return request.put('/notebook/sort', data)
}
