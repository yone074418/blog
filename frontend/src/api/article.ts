import request, { type PageQuery, type PageResult } from './request'
import type { Category } from './category'
import type { Tag } from './tag'

export interface ArticleSummary {
  id: number
  title: string
  summary?: string
  content?: string
  coverImage?: string
  authorId?: number
  authorNickname?: string
  category?: Category
  tags?: Tag[]
  status?: number
  viewCount?: number
  likeCount?: number
  favoriteCount?: number
  commentCount?: number
  publishTime?: string
  createTime?: string
  updateTime?: string
}

export interface ArticleDetail extends ArticleSummary {
  content: string
  liked?: boolean
  favorited?: boolean
}

export interface ArticleDraftPayload {
  title: string
  summary?: string
  content: string
  coverImage?: string
  categoryId?: number
  tagIds?: number[]
}

export interface ArticleSaved {
  id: number
  status: number
}

export function listPublicArticles(params: PageQuery) {
  return request.get<PageResult<ArticleSummary>, PageResult<ArticleSummary>>('/api/articles', { params })
}

export function getArticleDetail(id: number) {
  return request.get<ArticleDetail, ArticleDetail>(`/api/articles/${id}`)
}

export function saveDraft(data: ArticleDraftPayload) {
  return request.post<ArticleSaved, ArticleSaved>('/api/articles/drafts', data)
}

export function updateArticle(id: number, data: ArticleDraftPayload) {
  return request.put<ArticleSaved, ArticleSaved>(`/api/articles/${id}`, data)
}

export function previewArticle(data: ArticleDraftPayload) {
  return request.post<ArticleDetail, ArticleDetail>('/api/articles/preview', data)
}

export function publishArticle(id: number) {
  return request.post<ArticleSaved, ArticleSaved>(`/api/articles/${id}/publish`)
}

export function deleteArticle(id: number) {
  return request.delete<string, string>(`/api/articles/${id}`)
}

export function listMyArticles(params: PageQuery) {
  return request.get<PageResult<ArticleSummary>, PageResult<ArticleSummary>>('/api/users/me/articles', { params })
}

export function listMyFavorites(params: PageQuery) {
  return request.get<PageResult<ArticleSummary>, PageResult<ArticleSummary>>('/api/users/me/favorites', { params })
}
