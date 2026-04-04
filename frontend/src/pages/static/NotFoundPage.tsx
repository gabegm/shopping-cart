import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <div className="text-center py-24">
      <h1 className="text-6xl font-bold text-gray-300 mb-4">404</h1>
      <p className="text-gray-500 mb-6">Page not found</p>
      <Link to="/" className="text-indigo-600 hover:underline text-sm">Back to home</Link>
    </div>
  )
}
