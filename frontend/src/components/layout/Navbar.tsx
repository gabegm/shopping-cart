import { Link, useNavigate } from 'react-router-dom'
import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { useAuthStore } from '../../store/authStore'
import { useCartStore } from '../../store/cartStore'
import { authApi } from '../../api/auth'
import { getMenuTree } from '../../api/content'
import type { MenuTreeResponse } from '../../types'

/** Map legacy ASP.NET MVC controller/action names to React Router paths. */
function resolveMenuPath(item: MenuTreeResponse): string {
  const { id, controllerName, actionName } = item
  switch (controllerName) {
    case 'Products':
      return actionName === 'Category' ? `/products?category=${id}` : '/products'
    case 'Order':
      return '/orders'
    case 'User':
      return '/profile'
    default:
      return `/${id}`
  }
}

function MenuDropdown({ item }: { item: MenuTreeResponse }) {
  const [open, setOpen] = useState(false)
  if (item.children.length === 0) {
    return (
      <Link to={resolveMenuPath(item)} className="text-gray-600 hover:text-gray-900 text-sm">
        {item.name}
      </Link>
    )
  }
  return (
    <div className="relative" onMouseEnter={() => setOpen(true)} onMouseLeave={() => setOpen(false)}>
      <button className="text-gray-600 hover:text-gray-900 text-sm flex items-center gap-1">
        {item.name} <span className="text-xs">▾</span>
      </button>
      {open && (
        <div className="absolute top-full left-0 bg-white border border-gray-200 rounded shadow-lg z-50 min-w-[160px] py-1">
          {item.children.map(child => (
            <Link key={child.id} to={resolveMenuPath(child)}
              className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-50">
              {child.name}
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}

export function Navbar() {
  const { isAuthenticated, username, isAdmin, clearAuth } = useAuthStore()
  const itemCount = useCartStore((s) => s.itemCount)
  const navigate = useNavigate()
  const [query, setQuery] = useState('')

  const { data: menuTree = [] } = useQuery({
    queryKey: ['menu-tree'],
    queryFn: getMenuTree,
    staleTime: 5 * 60 * 1000,
  })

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

      {menuTree.length > 0 && (
        <div className="hidden md:flex items-center gap-4">
          {menuTree.map(item => <MenuDropdown key={item.id} item={item} />)}
        </div>
      )}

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
