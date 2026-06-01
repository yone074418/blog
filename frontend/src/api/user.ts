import request, { type PageQuery, type PageResult } from './request'
import type { UserInfo } from './auth'

export interface UserProfilePayload {
  nickname?: string
  email?: string
  avatar?: string
  bio?: string
}

export interface AdminUser extends UserInfo {
  status?: number
}

export function updateProfile(data: UserProfilePayload) {
  return request.put<UserInfo, UserInfo>('/api/users/me', data)
}

export function listAdminUsers(params: PageQuery) {
  return request.get<PageResult<AdminUser>, PageResult<AdminUser>>('/api/admin/users', { params })
}

export function updateAdminUserStatus(id: number, status: number) {
  return request.put<string, string>(`/api/admin/users/${id}/status`, { status })
}

export function updateAdminUserRoles(id: number, roleIds: number[]) {
  return request.put<string, string>(`/api/admin/users/${id}/roles`, { roleIds })
}
