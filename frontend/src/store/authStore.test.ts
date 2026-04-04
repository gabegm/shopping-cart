import { describe, it, expect, beforeEach } from 'vitest'
import { useAuthStore } from './authStore'

describe('authStore', () => {
  beforeEach(() => {
    // Reset state directly without going through persist middleware
    useAuthStore.setState({ username: null, roles: [], isAuthenticated: false })
  })

  it('initial state is unauthenticated', () => {
    const s = useAuthStore.getState()
    expect(s.isAuthenticated).toBe(false)
    expect(s.username).toBeNull()
    expect(s.roles).toEqual([])
  })

  it('setAuth sets username, roles, and isAuthenticated=true', () => {
    useAuthStore.getState().setAuth('alice', ['USR'])
    const s = useAuthStore.getState()
    expect(s.isAuthenticated).toBe(true)
    expect(s.username).toBe('alice')
    expect(s.roles).toEqual(['USR'])
  })

  it('clearAuth resets to initial state', () => {
    useAuthStore.getState().setAuth('alice', ['USR'])
    useAuthStore.getState().clearAuth()
    const s = useAuthStore.getState()
    expect(s.isAuthenticated).toBe(false)
    expect(s.username).toBeNull()
    expect(s.roles).toEqual([])
  })

  it('isAdmin returns false when role is USR', () => {
    useAuthStore.getState().setAuth('alice', ['USR'])
    expect(useAuthStore.getState().isAdmin()).toBe(false)
  })

  it('isAdmin returns true when role includes ADM', () => {
    useAuthStore.getState().setAuth('admin', ['ADM'])
    expect(useAuthStore.getState().isAdmin()).toBe(true)
  })

  it('isAdmin returns false when not authenticated', () => {
    expect(useAuthStore.getState().isAdmin()).toBe(false)
  })
})
