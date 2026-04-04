import { Link } from 'react-router-dom'
import { useAuthStore } from '../../store/authStore'
import { authApi } from '../../api/auth'

export function Navbar() {
  const { isAuthenticated, username, isAdmin, clearAuth } = useAuthStore()

  const handleLogout = async () => {
    await authApi.logout()
    clearAuth()
  }

  return (
    <nav className="bg-white border-b border-gray-200 px-6 py-3 flex items-center justify-between">
      <Link to="/" className="text-xl font-semibold text-gray-800">
        ShoppingCart
      </Link>
      <div className="flex items-center gap-4 text-sm">
        <Link to="/products" className="text-gray-600 hover:text-gray-900">Products</Link>
        <Link to="/cart" className="text-gray-600 hover:text-gray-900">Cart</Link>
        {isAuthenticated ? (
          <>
            <Link to="/orders" className="text-gray-600 hover:text-gray-900">Orders</Link>
            {isAdmin() && (
              <Link to="/admin" className="text-gray-600 hover:text-gray-900">Admin</Link>
            )}
            <span className="text-gray-400">|</span>
            <span className="text-gray-600">{username}</span>
            <button onClick={handleLogout} className="text-red-500 hover:text-red-700">
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="text-gray-600 hover:text-gray-900">Login</Link>
            <Link
              to="/register"
              className="bg-indigo-600 text-white px-3 py-1.5 rounded hover:bg-indigo-700"
            >
              Register
            </Link>
          </>
        )}
      </div>
    </nav>
  )
}
