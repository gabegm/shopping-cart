import api from './client'
import type { ProductResponse, ReviewResponse, ReviewRequest } from '../types'

export const productsApi = {
  list: (params?: { category?: string; userTypeId?: string }) =>
    api.get<{ content: ProductResponse[] }>('/products', { params }).then((r) => r.data.content),

  get: (id: string) =>
    api.get<ProductResponse>(`/products/${id}`).then((r) => r.data),

  getReviews: (id: string) =>
    api.get<{ content: ReviewResponse[] }>(`/products/${id}/reviews`).then((r) => r.data.content),

  addReview: (id: string, data: ReviewRequest) =>
    api.post(`/products/${id}/reviews`, data),
}

export const categoriesApi = {
  list: () =>
    api.get<CategoryItem[]>('/categories').then((r) => r.data),
}

export interface CategoryItem {
  id: string
  name: string
  active: boolean
  parentId: string | null
}
