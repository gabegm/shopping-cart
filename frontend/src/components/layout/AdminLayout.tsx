import { NavLink, Outlet } from 'react-router-dom'

const sections = [
  { to: '/admin/products',   label: 'Products' },
  { to: '/admin/categories', label: 'Categories' },
  { to: '/admin/users',      label: 'Users' },
  { to: '/admin/orders',     label: 'Orders' },
  { to: '/admin/sales',      label: 'Sales' },
  { to: '/admin/reviews',    label: 'Reviews' },
  { to: '/admin/roles',      label: 'Roles' },
  { to: '/admin/user-types', label: 'User Types' },
  { to: '/admin/countries',  label: 'Countries' },
  { to: '/admin/towns',      label: 'Towns' },
  { to: '/admin/menus',      label: 'Menus' },
  { to: '/admin/carousel',   label: 'Carousel' },
  { to: '/admin/audits',     label: 'Audits' },
]

export function AdminLayout() {
  return (
    <div className="flex gap-6 min-h-[calc(100vh-120px)]">
      <aside className="w-44 shrink-0">
        <p className="text-xs font-semibold text-gray-400 uppercase tracking-wide mb-2">Admin</p>
        <nav className="space-y-0.5">
          {sections.map((s) => (
            <NavLink key={s.to} to={s.to}
              className={({ isActive }) =>
                `block text-sm px-3 py-1.5 rounded ${isActive
                  ? 'bg-indigo-600 text-white font-medium'
                  : 'text-gray-600 hover:bg-gray-100'}`}>
              {s.label}
            </NavLink>
          ))}
        </nav>
      </aside>
      <div className="flex-1 min-w-0">
        <Outlet />
      </div>
    </div>
  )
}
