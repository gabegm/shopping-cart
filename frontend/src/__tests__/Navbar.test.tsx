import { describe, it, expect, vi, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { Navbar } from '../components/layout/Navbar'

vi.mock('../api/content', () => ({ getMenuTree: vi.fn().mockResolvedValue([]) }))
vi.mock('../api/auth',    () => ({ authApi: { logout: vi.fn().mockResolvedValue(undefined) } }))

const mockNavigate  = vi.fn()

const mockAuthStore = vi.hoisted(() => ({
  isAuthenticated: false,
  username: null as string | null,
  isAdmin: () => false,
  clearAuth: vi.fn(),
}))

vi.mock('../store/authStore', () => ({ useAuthStore: () => mockAuthStore }))
vi.mock('../store/cartStore', () => ({ useCartStore: () => 0 }))
vi.mock('react-router-dom', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router-dom')>()
  return { ...actual, useNavigate: () => mockNavigate }
})

function wrap(ui: React.ReactElement) {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(<QueryClientProvider client={qc}><MemoryRouter>{ui}</MemoryRouter></QueryClientProvider>)
}

describe('Navbar', () => {
  afterEach(() => {
    mockAuthStore.isAuthenticated = false
    mockAuthStore.username = null
    mockAuthStore.isAdmin = () => false
    vi.clearAllMocks()
  })

  it('shows Login and Register links when not authenticated', () => {
    mockAuthStore.isAuthenticated = false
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

  it('calls logout and navigates home when Logout is clicked', async () => {
    mockAuthStore.isAuthenticated = true
    mockAuthStore.username = 'alice'
    wrap(<Navbar />)
    await userEvent.click(screen.getByRole('button', { name: /logout/i }))
    expect(mockAuthStore.clearAuth).toHaveBeenCalled()
    expect(mockNavigate).toHaveBeenCalledWith('/')
  })

  it('shows Admin link when user is admin', () => {
    mockAuthStore.isAuthenticated = true
    mockAuthStore.username = 'admin'
    mockAuthStore.isAdmin = () => true
    wrap(<Navbar />)
    expect(screen.getByRole('link', { name: /admin/i })).toBeInTheDocument()
  })

  it('hides Admin link for non-admin users', () => {
    mockAuthStore.isAuthenticated = true
    mockAuthStore.username = 'alice'
    mockAuthStore.isAdmin = () => false
    wrap(<Navbar />)
    expect(screen.queryByRole('link', { name: /^admin$/i })).not.toBeInTheDocument()
  })

  it('renders a search input', () => {
    wrap(<Navbar />)
    expect(screen.getByPlaceholderText(/search/i)).toBeInTheDocument()
  })

  it('shows cart link', () => {
    wrap(<Navbar />)
    expect(document.querySelector('a[href="/cart"]')).toBeInTheDocument()
  })
})

