import request, { type PageQuery, type PageResult } from './request'
import type { ArticleSummary } from './article'

export interface Dashboard {
  userTotal: number
  articleTotal: number
  commentTotal: number
  todayNewUsers?: number
  todayNewArticles?: number
  hotArticles?: ArticleSummary[]
}

export interface Role {
  id: number
  roleName?: string
  roleKey?: string
  description?: string
  permissions?: Permission[]
}

export interface Permission {
  id: number
  permissionName?: string
  permissionKey?: string
  permissionCode?: string
  description?: string
}

export function getDashboard() {
  return request.get<Dashboard, Dashboard>('/api/admin/dashboard')
}

export function listAdminArticles(params: PageQuery) {
  return request.get<PageResult<ArticleSummary>, PageResult<ArticleSummary>>('/api/admin/articles', { params })
}

export function offlineAdminArticle(id: number) {
  return request.put<string, string>(`/api/admin/articles/${id}/offline`)
}

export function restoreAdminArticle(id: number) {
  return request.put<string, string>(`/api/admin/articles/${id}/restore`)
}

export function deleteAdminArticle(id: number) {
  return request.delete<string, string>(`/api/admin/articles/${id}`)
}

export function listRoles() {
  return request.get<Role[], Role[]>('/api/admin/roles')
}

export function listPermissions() {
  return request.get<Permission[], Permission[]>('/api/admin/permissions')
}

export function updateRolePermissions(id: number, permissionIds: number[]) {
  return request.put<string, string>(`/api/admin/roles/${id}/permissions`, { permissionIds })
}
