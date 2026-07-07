import request from './request'

export function getNoteList(params) {
  return request.get('/note/list', { params })
}

export function getNotesByTag(params) {
  return request.get('/note/byTag', { params })
}

export function getNoteDetail(id) {
  return request.get(`/note/detail/${id}`)
}

export function createNote(data) {
  return request.post('/note/create', data)
}

export function updateNote(data) {
  return request.put('/note/update', data)
}

export function deleteNote(id) {
  return request.delete(`/note/delete/${id}`)
}

export function restoreNote(id) {
  return request.put(`/note/restore/${id}`)
}

export function forceDeleteNote(id) {
  return request.delete(`/note/forceDelete/${id}`)
}

export function clearTrash() {
  return request.delete('/note/clearTrash')
}

export function togglePin(id) {
  return request.put(`/note/togglePin/${id}`)
}

export function getTrashList(params) {
  return request.get('/note/trash', { params })
}

export function searchNotes(params) {
  return request.get('/note/search', { params })
}
