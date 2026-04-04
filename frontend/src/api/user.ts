import api from './client'
import type { UserProfileResponse } from '../types'

export const userApi = {
  getProfile: () =>
    api.get<UserProfileResponse>('/users/me').then((r) => r.data),

  updateProfile: (data: UpdateProfileRequest) =>
    api.put<UserProfileResponse>('/users/me', data).then((r) => r.data),
}

export interface UpdateProfileRequest {
  email: string
  contact: number
  house: string
  street: string
  townId: string
}
