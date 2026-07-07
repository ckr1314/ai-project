import request from './request'

export function getTagList() {
  return request.get('/tag/list')
}

export function createTag(data) {
  return request.post('/tag/create', data)
}

export function updateTag(data) {
  return request.put('/tag/update', data)
}

export function deleteTag(id) {
  return request.delete(`/tag/delete/${id}`)
}
