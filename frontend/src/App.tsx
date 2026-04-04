import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { RootLayout } from './components/layout/RootLayout'
import { ProtectedRoute, AdminRoute } from './components/layout/ProtectedRoute'
import { LoginPage } from './pages/auth/LoginPage'
import { RegisterPage } from './pages/auth/RegisterPage'
import { HomePage } from './pages/HomePage'
import { NotFoundPage } from './pages/static/NotFoundPage'

const queryClient = new QueryClient()

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route element={<RootLayout />}>
            <Route index element={<HomePage />} />
            <Route path="login" element={<LoginPage />} />
            <Route path="register" element={<RegisterPage />} />

            {/* Authenticated routes */}
            <Route element={<ProtectedRoute />}>
              <Route path="cart" element={<div>Cart — Phase 2</div>} />
              <Route path="orders" element={<div>Orders — Phase 2</div>} />
              <Route path="checkout" element={<div>Checkout — Phase 2</div>} />
            </Route>

            {/* Admin routes */}
            <Route path="admin" element={<AdminRoute />}>
              <Route index element={<div>Admin Dashboard — Phase 3</div>} />
            </Route>

            {/* Public product routes */}
            <Route path="products" element={<div>Products — Phase 2</div>} />
            <Route path="products/:id" element={<div>Product Detail — Phase 2</div>} />
            <Route path="search" element={<div>Search — Phase 2</div>} />

            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  )
}

export default App
