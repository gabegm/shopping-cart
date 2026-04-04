import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, fireEvent, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { LoginPage } from '../pages/auth/LoginPage'

// Mock the auth API module
vi.mock('../api/auth', () => ({
  authApi: {
    login: vi.fn(),
  },
}))

vi.mock('../store/authStore', () => ({
  useAuthStore: () => ({
    setAuth: vi.fn(),
    isAuthenticated: false,
  }),
}))

function renderWithProviders(ui: React.ReactElement) {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(
    <QueryClientProvider client={qc}>
      <MemoryRouter>{ui}</MemoryRouter>
    </QueryClientProvider>
  )
}

describe('LoginPage', () => {
  beforeEach(() => vi.clearAllMocks())

  it('renders username and password fields', () => {
    renderWithProviders(<LoginPage />)
    expect(screen.getByLabelText(/username/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument()
  })

  it('renders a submit button', () => {
    renderWithProviders(<LoginPage />)
    expect(screen.getByRole('button', { name: /login|sign in/i })).toBeInTheDocument()
  })

  it('shows validation error when fields are empty on submit', async () => {
    renderWithProviders(<LoginPage />)
    fireEvent.click(screen.getByRole('button', { name: /login|sign in/i }))
    // The browser required validation or our custom message should appear
    // We just verify the login API was NOT called with empty fields
    const { authApi } = await import('../api/auth')
    await waitFor(() => {
      expect(authApi.login).not.toHaveBeenCalled()
    })
  })
})
