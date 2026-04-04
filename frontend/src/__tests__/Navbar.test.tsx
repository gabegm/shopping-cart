import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { Navbar } from '../components/layout/Navbar'

vi.mock('../api/content', () => ({
  getMenuTree: vi.fn().mockResolvedValue([]),
}))

vi.mock('../api/auth', () => ({
  authApi: { logout: vi.fn() },
}))

// Factory mock — lets each test control the returned state
const mockAuthStore = vi.hoisted(() => ({
  isAuthenticated: false,
  username: null as string | null,
  isAdmin: () => false,
  clearAuth: vi.fn(),
}))

vi.mock('../store/authStore', () => ({
  useAuthStore: () => mockAuthStore,
}))

vi.mock('../store/cartStore', () => ({
  useCartStore: () => 0,
}))

function wrap(ui: React.ReactElement) {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(
    <QueryClientProvider client={qc}>
      <MemoryRouter>{ui}</MemoryRouter>
    </QueryClientProvider>
  )
}

describe('Navbar', () => {
  it('shows Login and Register links when not authenticated', () => {
    mockAuthStore.isAuthenticated = false
    mockAuthStore.username = null
    wrap(<Navbar />)
    expect(screen.getByRole('link', { name: /login/i })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /register/i })).toBeInTheDocument()
  })

  it('shows username and Logout button when authenticated', () => {
    mockAuthStore.isAuthenticated = true
    mockAuthStore.username = 'alice'
    wrap(<Navbar />)
    expect(screen.getByText('alice')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /logout/i })).toBeInTheDocument()
  })

  it('renders a search input', () => {
    mockAuthStore.isAuthenticated = false
    wrap(<Navbar />)
    expect(screen.getByPlaceholderText(/search/i)).toBeInTheDocument()
  })
})

