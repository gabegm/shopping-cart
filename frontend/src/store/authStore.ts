import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface AuthState {
  username: string | null
  roles: string[]
  isAuthenticated: boolean
  setAuth: (username: string, roles: string[]) => void
  clearAuth: () => void
  isAdmin: () => boolean
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      username: null,
      roles: [],
      isAuthenticated: false,
      setAuth: (username, roles) => set({ username, roles, isAuthenticated: true }),
      clearAuth: () => set({ username: null, roles: [], isAuthenticated: false }),
      isAdmin: () => get().roles.includes('ADM'),
    }),
    { name: 'auth' },
  ),
)
