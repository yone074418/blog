import request from './request'

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  email?: string
  avatar?: string
  status?: number
  roles: string[]
  createTime?: string
}

export interface LoginPayload {
  username: string
  password: string
}

export interface RegisterPayload extends LoginPayload {
  nickname?: string
  email?: string
}

export interface LoginResponse {
  token: string
  tokenType?: string
  user: UserInfo
}

export function loginApi(payload: LoginPayload) {
  return request.post<LoginResponse, LoginResponse>('/api/auth/login', payload)
}

export function registerApi(payload: RegisterPayload) {
  return request.post<UserInfo, UserInfo>('/api/auth/register', payload)
}

export function fetchCurrentUserApi() {
  return request.get<UserInfo, UserInfo>('/api/users/me')
}
