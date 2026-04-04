import { Link, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import { useAuthStore } from '../../store/authStore'
import { useCartStore } from '../../store/cartStore'
import { authApi } from '../../api/auth'

export function Navbar() {
  const { isAuthenticated, username, isAdmin, clearAuth } = useAuthStore()
  const itemCount = useCartStore((s) => s.itemCount)
  const navigate = useNavigate()
  const [query, setQuery] = useState('')

  const handleLogout = async () => {
    await authApi.logout()
    clearAuth()
    navigate('/')
  }

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    if (query.trim()) navigate(`/search?q=${encodeURIComponent(query.trim())}`)
  }

  return (
    <nav className="bg-white border-b border-gray-200 px-6 py-3 flex items-center gap-4">
      <Link to="/" className="text-xl font-semibold text-gray-800 shrink-0">
        ShoppingCart
      </Link>

      <form onSubmit={handleSearch} className="flex-1 max-w-sm">
        <input value={query} onChange={(e) => setQuery(e.target.value)}
          placeholder="Search products…"
          className="w-full border border-gray-300 rounded px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
      </form>

      <div className="flex items-center gap-4 text-sm ml-auto">
        <Link to="/products" className="text-gray-600 hover:text-gray-900">Products</Link>

        <Link to="/cart" className="relative text-gray-600 hover:text-gray-900">
          Cart
          {itemCount > 0 && (
            <span className="absolute -top-2 -right-3 bg-indigo-600 text-white text-xs rounded-full w-4 h-4 flex items-center justify-center">
              {itemCount}
            </span>
          )}
        </Link>

        {isAuthenticated ? (
          <>
            <Link to="/orders" className="text-gray-600 hover:text-gray-900">Orders</Link>
            <Link to="/profile" className="text-gray-600 hover:text-gray-900">Profile</Link>
            {isAdmin() && (
              <Link to="/admin" className="text-gray-600 hover:text-gray-900">Admin</Link>
            )}
            <span className="text-gray-400">|</span>
            <span className="text-gray-600">{username}</span>
            <button onClick={handleLogout} className="text-red-500 hover:text-red-700">Logout</button>
          </>
        ) : (
          <>
            <Link to="/login" className="text-gray-600 hover:text-gray-900">Login</Link>
            <Link to="/register"
              className="bg-indigo-600 text-white px-3 py-1.5 rounded hover:bg-indigo-700">
              Register
            </Link>
          </>
        )}
      </div>
    </nav>
  )
}
