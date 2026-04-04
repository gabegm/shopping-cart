import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { authApi } from '../../api/auth'
import { useAuthStore } from '../../store/authStore'

export function RegisterPage() {
  const navigate = useNavigate()
  const setAuth = useAuthStore((s) => s.setAuth)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    const f = new FormData(e.currentTarget)
    try {
      const res = await authApi.register({
        username: f.get('username') as string,
        password: f.get('password') as string,
        email: f.get('email') as string,
        firstName: f.get('firstName') as string,
        lastName: f.get('lastName') as string,
        dob: f.get('dob') as string,
        gender: f.get('gender') as string,
        contact: Number(f.get('contact')),
        house: f.get('house') as string,
        street: f.get('street') as string,
        townId: f.get('townId') as string,
      })
      setAuth(res.username, res.roles)
      navigate('/')
    } catch (err: any) {
      setError(err.response?.data?.detail ?? 'Registration failed')
    } finally {
      setLoading(false)
    }
  }

  const field = (name: string, label: string, type = 'text', required = true) => (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
      <input
        name={name} type={type} required={required}
        className="w-full border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
      />
    </div>
  )

  return (
    <div className="max-w-lg mx-auto mt-12">
      <h2 className="text-2xl font-semibold text-gray-800 mb-6">Create account</h2>
      {error && <p className="mb-4 text-sm text-red-600">{error}</p>}
      <form onSubmit={handleSubmit} className="space-y-4">
        <div className="grid grid-cols-2 gap-4">
          {field('firstName', 'First name')}
          {field('lastName', 'Last name')}
        </div>
        {field('email', 'Email', 'email')}
        {field('username', 'Username')}
        {field('password', 'Password (min 8 chars)', 'password')}
        {field('dob', 'Date of birth', 'date')}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Gender</label>
          <select name="gender" required className="w-full border border-gray-300 rounded px-3 py-2 text-sm">
            <option value="">Select…</option>
            <option value="Male">Male</option>
            <option value="Female">Female</option>
            <option value="Other">Other</option>
          </select>
        </div>
        {field('contact', 'Phone number', 'tel')}
        <div className="grid grid-cols-2 gap-4">
          {field('house', 'House / number')}
          {field('street', 'Street')}
        </div>
        {field('townId', 'Town ID')}
        <button
          type="submit" disabled={loading}
          className="w-full bg-indigo-600 text-white py-2 rounded text-sm font-medium hover:bg-indigo-700 disabled:opacity-50"
        >
          {loading ? 'Creating account…' : 'Create account'}
        </button>
      </form>
      <p className="mt-4 text-sm text-gray-500">
        Already have an account?{' '}
        <Link to="/login" className="text-indigo-600 hover:underline">Sign in</Link>
      </p>
    </div>
  )
}
