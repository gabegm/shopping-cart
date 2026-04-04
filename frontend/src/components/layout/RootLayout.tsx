import { Outlet } from 'react-router-dom'
import { Navbar } from './Navbar'

export function RootLayout() {
  return (
    <div className="min-h-screen bg-gray-50 flex flex-col">
      <Navbar />
      <main className="flex-1 container mx-auto px-4 py-8 max-w-7xl">
        <Outlet />
      </main>
      <footer className="border-t border-gray-200 py-4 text-center text-sm text-gray-400">
        © {new Date().getFullYear()} ShoppingCart
      </footer>
    </div>
  )
}
