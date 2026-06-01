import request from './request'

export function likeArticle(articleId: number) {
  return request.post<string, string>(`/api/articles/${articleId}/like`)
}

export function unlikeArticle(articleId: number) {
  return request.delete<string, string>(`/api/articles/${articleId}/like`)
}

export function favoriteArticle(articleId: number) {
  return request.post<string, string>(`/api/articles/${articleId}/favorite`)
}

export function unfavoriteArticle(articleId: number) {
  return request.delete<string, string>(`/api/articles/${articleId}/favorite`)
}
