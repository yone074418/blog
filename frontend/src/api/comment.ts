import request, { type PageQuery, type PageResult } from './request'

export interface Comment {
  id: number
  articleId: number
  userId?: number
  userNickname?: string
  userAvatar?: string
  content: string
  status?: number
  createTime?: string
}

export interface AdminComment extends Comment {
  articleTitle?: string
}

export function listArticleComments(articleId: number, params: PageQuery) {
  return request.get<PageResult<Comment>, PageResult<Comment>>(`/api/articles/${articleId}/comments`, { params })
}

export function createComment(articleId: number, content: string) {
  return request.post<Comment, Comment>(`/api/articles/${articleId}/comments`, { content })
}

export function deleteComment(id: number) {
  return request.delete<string, string>(`/api/comments/${id}`)
}

export function listAdminComments(params: PageQuery) {
  return request.get<PageResult<AdminComment>, PageResult<AdminComment>>('/api/admin/comments', { params })
}

export function deleteAdminComment(id: number) {
  return request.delete<string, string>(`/api/admin/comments/${id}`)
}
