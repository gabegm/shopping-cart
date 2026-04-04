import type { MenuTreeResponse, CarouselItem } from '../types'
import api from './client'

export const getMenuTree = (): Promise<MenuTreeResponse[]> =>
  api.get<MenuTreeResponse[]>('/menus').then(r => r.data)

export const getCarouselItems = (): Promise<CarouselItem[]> =>
  api.get<CarouselItem[]>('/carousel').then(r => r.data)
