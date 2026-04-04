import api from './client'
import type { OrderResponse } from '../types'

export const ordersApi = {
  list: () =>
    api.get<OrderResponse[]>('/orders').then((r) => r.data),

  get: (id: string) =>
    api.get<OrderResponse>(`/orders/${id}`).then((r) => r.data),

  checkout: () =>
    api.post<OrderResponse>('/orders/checkout').then((r) => r.data),
}
