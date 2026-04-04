import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Link, useNavigate } from 'react-router-dom'
import { cartApi } from '../../api/cart'
import { useCartStore } from '../../store/cartStore'

export function CartPage() {
  const qc = useQueryClient()
  const setItemCount = useCartStore((s) => s.setItemCount)
  const navigate = useNavigate()

  const { data: cart, isLoading } = useQuery({
    queryKey: ['cart'],
    queryFn: cartApi.get,
  })

  const update = useMutation({
    mutationFn: ({ productId, qty }: { productId: string; qty: number }) =>
      cartApi.update(productId, qty),
    onSuccess: (data) => {
      qc.setQueryData(['cart'], data)
      setItemCount(data.items.length)
    },
  })

  const remove = useMutation({
    mutationFn: (productId: string) => cartApi.remove(productId),
    onSuccess: (data) => {
      qc.setQueryData(['cart'], data)
      setItemCount(data.items.length)
    },
  })

  if (isLoading) return <p className="text-gray-400 text-sm">Loading cart…</p>

  const items = cart?.items ?? []

  return (
    <div className="max-w-2xl mx-auto">
      <h1 className="text-2xl font-bold text-gray-800 mb-6">Your cart</h1>

      {items.length === 0 ? (
        <div className="text-center py-16">
          <p className="text-gray-400 mb-4">Your cart is empty.</p>
          <Link to="/products" className="text-indigo-600 hover:underline text-sm">Browse products</Link>
        </div>
      ) : (
        <>
          <ul className="divide-y divide-gray-100">
            {items.map((item) => (
              <li key={item.id} className="py-4 flex gap-4 items-center">
                <img src={`/images/${item.imageUrl}`} alt={item.productName}
                  className="w-16 h-16 object-cover rounded border border-gray-100"
                  onError={(e) => { (e.target as HTMLImageElement).src = '/placeholder.png' }} />
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-800 truncate">{item.productName}</p>
                  <p className="text-xs text-gray-400">€{item.effectiveUnitPrice.toFixed(2)} each</p>
                </div>
                <input type="number" min={1} max={item.stock} value={item.quantity}
                  onChange={(e) => update.mutate({ productId: item.productId, qty: Number(e.target.value) })}
                  className="w-16 border border-gray-300 rounded px-2 py-1 text-sm text-center" />
                <p className="w-20 text-right text-sm font-medium text-gray-800">
                  €{item.lineTotal.toFixed(2)}
                </p>
                <button onClick={() => remove.mutate(item.productId)}
                  className="text-red-400 hover:text-red-600 text-xs ml-2">Remove</button>
              </li>
            ))}
          </ul>

          <div className="mt-6 border-t border-gray-200 pt-4 space-y-1 text-sm">
            <div className="flex justify-between text-gray-600">
              <span>Subtotal</span><span>€{cart?.subtotal.toFixed(2)}</span>
            </div>
            <div className="flex justify-between text-gray-600">
              <span>VAT</span><span>€{cart?.vat.toFixed(2)}</span>
            </div>
            <div className="flex justify-between font-semibold text-gray-800 text-base pt-2 border-t border-gray-200">
              <span>Total</span><span>€{cart?.total.toFixed(2)}</span>
            </div>
          </div>

          <button onClick={() => navigate('/checkout')}
            className="mt-6 w-full bg-indigo-600 text-white py-3 rounded font-medium hover:bg-indigo-700">
            Proceed to checkout
          </button>
        </>
      )}
    </div>
  )
}
