import { useParams, Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ordersApi } from '../../api/orders'

export function OrderDetailPage() {
  const { id } = useParams<{ id: string }>()

  const { data: order, isLoading } = useQuery({
    queryKey: ['order', id],
    queryFn: () => ordersApi.get(id!),
    enabled: !!id,
  })

  if (isLoading) return <p className="text-gray-400 text-sm">Loading…</p>
  if (!order) return <p className="text-red-500 text-sm">Order not found.</p>

  return (
    <div className="max-w-2xl mx-auto">
      <div className="flex items-center gap-2 mb-6">
        <Link to="/orders" className="text-indigo-600 hover:underline text-sm">← Orders</Link>
      </div>
      <h1 className="text-2xl font-bold text-gray-800 mb-1">Order #{order.number}</h1>
      <p className="text-sm text-gray-400 mb-6">{order.date}</p>

      <span className={`text-xs px-2 py-1 rounded-full mb-6 inline-block ${
        order.status === 'PENDING' ? 'bg-yellow-100 text-yellow-700' :
        order.status === 'SHIPPED' ? 'bg-blue-100 text-blue-700' :
        'bg-green-100 text-green-700'}`}>
        {order.status}
      </span>

      <ul className="divide-y divide-gray-100 mt-4">
        {order.items.map((item, i) => (
          <li key={i} className="py-4 flex justify-between items-center">
            <div>
              <p className="text-sm font-medium text-gray-800">{item.productName}</p>
              <p className="text-xs text-gray-400">
                {item.quantity} × €{item.unitPrice.toFixed(2)} + {item.vatRate}% VAT
              </p>
            </div>
            <p className="text-sm font-semibold text-gray-800">€{item.lineTotal.toFixed(2)}</p>
          </li>
        ))}
      </ul>

      <div className="border-t border-gray-200 mt-4 pt-4 text-right">
        <p className="text-lg font-bold text-gray-800">Total: €{order.total.toFixed(2)}</p>
      </div>
    </div>
  )
}
