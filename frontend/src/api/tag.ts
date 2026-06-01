import request, { type PageQuery, type PageResult } from './request'

export interface Tag {
  id: number
  tagName: string
  status?: number
  createTime?: string
}

export function listTags() {
  return request.get<Tag[], Tag[]>('/api/tags')
}

export function listAdminTags(params: PageQuery) {
  return request.get<PageResult<Tag>, PageResult<Tag>>('/api/admin/tags', { params })
}

export function createTag(data: Partial<Tag>) {
  return request.post<Tag, Tag>('/api/admin/tags', data)
}

export function updateTag(id: number, data: Partial<Tag>) {
  return request.put<Tag, Tag>(`/api/admin/tags/${id}`, data)
}

export function deleteTag(id: number) {
  return request.delete<string, string>(`/api/admin/tags/${id}`)
}
