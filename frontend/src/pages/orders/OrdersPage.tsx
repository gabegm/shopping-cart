import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { ordersApi } from '../../api/orders'

export function OrdersPage() {
  const { data: orders, isLoading } = useQuery({
    queryKey: ['orders'],
    queryFn: ordersApi.list,
  })

  if (isLoading) return <p className="text-gray-400 text-sm">Loading…</p>

  return (
    <div className="max-w-2xl mx-auto">
      <h1 className="text-2xl font-bold text-gray-800 mb-6">Your orders</h1>
      {!orders?.length ? (
        <p className="text-gray-400 text-sm">No orders yet.</p>
      ) : (
        <ul className="space-y-3">
          {orders.map((o) => (
            <li key={o.id}>
              <Link to={`/orders/${o.id}`}
                className="flex items-center justify-between border border-gray-200 rounded-lg px-4 py-3 hover:bg-gray-50 transition-colors">
                <div>
                  <p className="text-sm font-medium text-gray-800">Order #{o.number}</p>
                  <p className="text-xs text-gray-400">{o.date}</p>
                </div>
                <div className="text-right">
                  <p className="text-sm font-semibold text-gray-800">€{o.total.toFixed(2)}</p>
                  <span className={`text-xs px-2 py-0.5 rounded-full ${
                    o.status === 'PENDING' ? 'bg-yellow-100 text-yellow-700' :
                    o.status === 'SHIPPED' ? 'bg-blue-100 text-blue-700' :
                    'bg-green-100 text-green-700'}`}>
                    {o.status}
                  </span>
                </div>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
