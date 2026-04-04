import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { LoginPage } from '../pages/auth/LoginPage'

const mockLogin  = vi.fn()
const mockSetAuth = vi.fn()
const mockNavigate = vi.fn()

vi.mock('../api/auth', () => ({ authApi: { login: (...args: unknown[]) => mockLogin(...args) } }))
vi.mock('../store/authStore', () => ({ useAuthStore: (sel: (s: any) => any) => sel({ setAuth: mockSetAuth, isAuthenticated: false }) }))
vi.mock('react-router-dom', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router-dom')>()
  return { ...actual, useNavigate: () => mockNavigate }
})

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(
    <QueryClientProvider client={qc}>
      <MemoryRouter><LoginPage /></MemoryRouter>
    </QueryClientProvider>
  )
}

describe('LoginPage', () => {
  beforeEach(() => { vi.clearAllMocks() })

  it('renders username and password fields', () => {
    renderPage()
    expect(screen.getByLabelText(/username/i)).toBeInTheDocument()
    expect(screen.getByLabelText(/password/i)).toBeInTheDocument()
  })

  it('renders a submit button', () => {
    renderPage()
    expect(screen.getByRole('button', { name: /sign in/i })).toBeInTheDocument()
  })

  it('calls authApi.login with entered credentials and navigates home', async () => {
    mockLogin.mockResolvedValueOnce({ username: 'alice', roles: ['USR'] })
    renderPage()

    await userEvent.type(screen.getByLabelText(/username/i), 'alice')
    await userEvent.type(screen.getByLabelText(/password/i), 'secret')
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))

    await waitFor(() => expect(mockLogin).toHaveBeenCalledWith({ username: 'alice', password: 'secret' }))
    expect(mockSetAuth).toHaveBeenCalledWith('alice', ['USR'])
    expect(mockNavigate).toHaveBeenCalledWith('/')
  })

  it('shows error message when login fails', async () => {
    mockLogin.mockRejectedValueOnce({ response: { data: { detail: 'Invalid credentials' } } })
    renderPage()

    await userEvent.type(screen.getByLabelText(/username/i), 'wrong')
    await userEvent.type(screen.getByLabelText(/password/i), 'wrongpw')
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))

    await waitFor(() => expect(screen.getByText('Invalid credentials')).toBeInTheDocument())
    expect(mockNavigate).not.toHaveBeenCalled()
  })

  it('shows a fallback error when response has no detail', async () => {
    mockLogin.mockRejectedValueOnce(new Error('Network error'))
    renderPage()
    await userEvent.type(screen.getByLabelText(/username/i), 'alice')
    await userEvent.type(screen.getByLabelText(/password/i), 'pass')
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))
    await waitFor(() => expect(screen.getByText('Invalid username or password')).toBeInTheDocument())
  })

  it('disables the submit button while loading', async () => {
    mockLogin.mockImplementationOnce(() => new Promise(() => {})) // never resolves
    renderPage()

    await userEvent.type(screen.getByLabelText(/username/i), 'alice')
    await userEvent.type(screen.getByLabelText(/password/i), 'pass')
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }))

    expect(screen.getByRole('button', { name: /signing in/i })).toBeDisabled()
  })
})

