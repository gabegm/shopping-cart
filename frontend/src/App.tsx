import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { RootLayout } from './components/layout/RootLayout'
import { AdminLayout } from './components/layout/AdminLayout'
import { ProtectedRoute, AdminRoute } from './components/layout/ProtectedRoute'
import { LoginPage } from './pages/auth/LoginPage'
import { RegisterPage } from './pages/auth/RegisterPage'
import { HomePage } from './pages/HomePage'
import { ProductsPage } from './pages/products/ProductsPage'
import { ProductDetailPage } from './pages/products/ProductDetailPage'
import { CartPage } from './pages/cart/CartPage'
import { CheckoutPage } from './pages/cart/CheckoutPage'
import { OrdersPage } from './pages/orders/OrdersPage'
import { OrderDetailPage } from './pages/orders/OrderDetailPage'
import { SearchPage } from './pages/search/SearchPage'
import { ProfilePage } from './pages/profile/ProfilePage'
import { AdminProductsPage } from './pages/admin/AdminProductsPage'
import { AdminCategoriesPage } from './pages/admin/AdminCategoriesPage'
import { AdminUsersPage } from './pages/admin/AdminUsersPage'
import { AdminOrdersPage } from './pages/admin/AdminOrdersPage'
import { AdminSalesPage } from './pages/admin/AdminSalesPage'
import { AdminReviewsPage } from './pages/admin/AdminReviewsPage'
import { AdminRolesPage } from './pages/admin/AdminRolesPage'
import { AdminUserTypesPage } from './pages/admin/AdminUserTypesPage'
import { AdminCountriesPage } from './pages/admin/AdminCountriesPage'
import { AdminTownsPage } from './pages/admin/AdminTownsPage'
import { AdminMenusPage } from './pages/admin/AdminMenusPage'
import { AdminCarouselPage } from './pages/admin/AdminCarouselPage'
import { AdminAuditsPage } from './pages/admin/AdminAuditsPage'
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
            <Route path="products" element={<ProductsPage />} />
            <Route path="products/:id" element={<ProductDetailPage />} />
            <Route path="search" element={<SearchPage />} />

            <Route element={<ProtectedRoute />}>
              <Route path="cart" element={<CartPage />} />
              <Route path="checkout" element={<CheckoutPage />} />
              <Route path="orders" element={<OrdersPage />} />
              <Route path="orders/:id" element={<OrderDetailPage />} />
              <Route path="profile" element={<ProfilePage />} />
            </Route>

            <Route path="admin" element={<AdminRoute />}>
              <Route element={<AdminLayout />}>
                <Route index element={<AdminProductsPage />} />
                <Route path="products"   element={<AdminProductsPage />} />
                <Route path="categories" element={<AdminCategoriesPage />} />
                <Route path="users"      element={<AdminUsersPage />} />
                <Route path="orders"     element={<AdminOrdersPage />} />
                <Route path="sales"      element={<AdminSalesPage />} />
                <Route path="reviews"    element={<AdminReviewsPage />} />
                <Route path="roles"      element={<AdminRolesPage />} />
                <Route path="user-types" element={<AdminUserTypesPage />} />
                <Route path="countries"  element={<AdminCountriesPage />} />
                <Route path="towns"      element={<AdminTownsPage />} />
                <Route path="menus"      element={<AdminMenusPage />} />
                <Route path="carousel"   element={<AdminCarouselPage />} />
                <Route path="audits"     element={<AdminAuditsPage />} />
              </Route>
            </Route>

            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  )
}

export default App
