import api from './client'
import type { ProductResponse } from '../types'

export const searchApi = {
  search: (q: string) =>
    api.get<ProductResponse[]>('/search', { params: { q } }).then((r) => r.data),
}
