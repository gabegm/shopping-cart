import { describe, it, expect, vi, afterEach } from 'vitest'
import { render, screen, waitFor, fireEvent } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { RegisterPage } from './RegisterPage'

const mockRegister = vi.fn()
const mockSetAuth  = vi.fn()
const mockNavigate = vi.fn()

vi.mock('../../api/auth', () => ({
  authApi: { register: (...args: unknown[]) => mockRegister(...args) },
}))

vi.mock('../../store/authStore', () => ({
  useAuthStore: (sel: (s: any) => any) => sel({ setAuth: mockSetAuth }),
}))

vi.mock('react-router-dom', async (importOriginal) => {
  const actual = await importOriginal<typeof import('react-router-dom')>()
  return { ...actual, useNavigate: () => mockNavigate }
})

function wrap() {
  return render(
    <MemoryRouter>
      <RegisterPage />
    </MemoryRouter>
  )
}

describe('RegisterPage', () => {
  afterEach(() => vi.clearAllMocks())

  it('renders heading and key form fields', () => {
    const { container } = wrap()
    expect(screen.getByRole('heading', { name: /create account/i })).toBeInTheDocument()
    expect(container.querySelector('input[name="firstName"]')).toBeInTheDocument()
    expect(container.querySelector('input[name="lastName"]')).toBeInTheDocument()
    expect(container.querySelector('input[name="email"]')).toBeInTheDocument()
    expect(container.querySelector('input[name="username"]')).toBeInTheDocument()
    expect(container.querySelector('input[name="password"]')).toBeInTheDocument()
  })

  it('has a link to the login page', () => {
    wrap()
    expect(screen.getByRole('link', { name: /sign in/i })).toHaveAttribute('href', '/login')
  })

  it('calls register, setAuth and navigates to / on success', async () => {
    mockRegister.mockResolvedValueOnce({ username: 'alice', roles: ['USR'] })
    const { container } = wrap()

    // Use fireEvent.submit to bypass HTML5 required-field validation in jsdom
    fireEvent.submit(container.querySelector('form')!)

    await waitFor(() => expect(mockRegister).toHaveBeenCalled())
    expect(mockSetAuth).toHaveBeenCalledWith('alice', ['USR'])
    expect(mockNavigate).toHaveBeenCalledWith('/')
  })

  it('shows server error detail when registration fails', async () => {
    mockRegister.mockRejectedValueOnce({
      response: { data: { detail: 'Username already taken' } },
    })
    const { container } = wrap()

    fireEvent.submit(container.querySelector('form')!)

    await waitFor(() =>
      expect(screen.getByText('Username already taken')).toBeInTheDocument()
    )
  })

  it('shows fallback error when response has no detail', async () => {
    mockRegister.mockRejectedValueOnce(new Error('Network error'))
    const { container } = wrap()

    fireEvent.submit(container.querySelector('form')!)

    await waitFor(() =>
      expect(screen.getByText('Registration failed')).toBeInTheDocument()
    )
  })
})
