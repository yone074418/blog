import request, { type PageQuery, type PageResult } from './request'

export interface Category {
  id: number
  categoryName: string
  description?: string
  sortOrder?: number
  status?: number
  createTime?: string
}

export function listCategories() {
  return request.get<Category[], Category[]>('/api/categories')
}

export function listAdminCategories(params: PageQuery) {
  return request.get<PageResult<Category>, PageResult<Category>>('/api/admin/categories', { params })
}

export function createCategory(data: Partial<Category>) {
  return request.post<Category, Category>('/api/admin/categories', data)
}

export function updateCategory(id: number, data: Partial<Category>) {
  return request.put<Category, Category>(`/api/admin/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return request.delete<string, string>(`/api/admin/categories/${id}`)
}
