import api from './client'
import type { CartResponse } from '../types'

export const cartApi = {
  get: () =>
    api.get<CartResponse>('/cart').then((r) => r.data),

  add: (productId: string, quantity: number) =>
    api.post<CartResponse>('/cart', { productId, quantity }).then((r) => r.data),

  update: (productId: string, quantity: number) =>
    api.put<CartResponse>(`/cart/${productId}`, { productId, quantity }).then((r) => r.data),

  remove: (productId: string) =>
    api.delete<CartResponse>(`/cart/${productId}`).then((r) => r.data),
}
