import { describe, it, expect, vi, afterEach } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { ProtectedRoute, AdminRoute } from './ProtectedRoute'

const mockAuthStore = vi.hoisted(() => ({
  isAuthenticated: false,
  isAdmin: () => false,
}))

vi.mock('../../store/authStore', () => ({
  // Handle both useAuthStore(selector) and useAuthStore() (no selector)
  useAuthStore: (selector?: any) =>
    selector ? selector(mockAuthStore) : mockAuthStore,
}))

function wrap(ui: React.ReactElement, initialPath = '/') {
  return render(
    <MemoryRouter initialEntries={[initialPath]}>
      {ui}
    </MemoryRouter>
  )
}

describe('ProtectedRoute', () => {
  afterEach(() => {
    mockAuthStore.isAuthenticated = false
    mockAuthStore.isAdmin = () => false
    vi.clearAllMocks()
  })

  it('redirects to /login when not authenticated', () => {
    wrap(
      <Routes>
        <Route element={<ProtectedRoute />}>
          <Route path="/" element={<div>Protected</div>} />
        </Route>
        <Route path="/login" element={<div>Login Page</div>} />
      </Routes>
    )
    expect(screen.getByText('Login Page')).toBeInTheDocument()
    expect(screen.queryByText('Protected')).not.toBeInTheDocument()
  })

  it('renders outlet when authenticated', () => {
    mockAuthStore.isAuthenticated = true
    wrap(
      <Routes>
        <Route element={<ProtectedRoute />}>
          <Route path="/" element={<div>Protected</div>} />
        </Route>
        <Route path="/login" element={<div>Login Page</div>} />
      </Routes>
    )
    expect(screen.getByText('Protected')).toBeInTheDocument()
  })
})

describe('AdminRoute', () => {
  afterEach(() => {
    mockAuthStore.isAuthenticated = false
    mockAuthStore.isAdmin = () => false
    vi.clearAllMocks()
  })

  it('redirects to /login when not authenticated', () => {
    wrap(
      <Routes>
        <Route element={<AdminRoute />}>
          <Route path="/" element={<div>Admin Panel</div>} />
        </Route>
        <Route path="/login" element={<div>Login Page</div>} />
      </Routes>
    )
    expect(screen.getByText('Login Page')).toBeInTheDocument()
  })

  it('redirects to / when authenticated but not admin', () => {
    mockAuthStore.isAuthenticated = true
    mockAuthStore.isAdmin = () => false
    wrap(
      <Routes>
        <Route path="/" element={<div>Home</div>} />
        <Route element={<AdminRoute />}>
          <Route path="/admin" element={<div>Admin Panel</div>} />
        </Route>
        <Route path="/login" element={<div>Login Page</div>} />
      </Routes>,
      '/admin'
    )
    expect(screen.getByText('Home')).toBeInTheDocument()
    expect(screen.queryByText('Admin Panel')).not.toBeInTheDocument()
  })

  it('renders outlet when authenticated and admin', () => {
    mockAuthStore.isAuthenticated = true
    mockAuthStore.isAdmin = () => true
    wrap(
      <Routes>
        <Route path="/" element={<div>Home</div>} />
        <Route element={<AdminRoute />}>
          <Route path="/admin" element={<div>Admin Panel</div>} />
        </Route>
      </Routes>,
      '/admin'
    )
    expect(screen.getByText('Admin Panel')).toBeInTheDocument()
  })
})
