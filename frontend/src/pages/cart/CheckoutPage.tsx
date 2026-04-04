import { useQuery, useMutation } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { cartApi } from '../../api/cart'
import { ordersApi } from '../../api/orders'
import { useCartStore } from '../../store/cartStore'

export function CheckoutPage() {
  const navigate = useNavigate()
  const setItemCount = useCartStore((s) => s.setItemCount)

  const { data: cart, isLoading } = useQuery({
    queryKey: ['cart'],
    queryFn: cartApi.get,
  })

  const checkout = useMutation({
    mutationFn: ordersApi.checkout,
    onSuccess: (order) => {
      setItemCount(0)
      navigate(`/orders/${order.id}`)
    },
  })

  if (isLoading) return <p className="text-gray-400 text-sm">Loading…</p>

  const items = cart?.items ?? []

  return (
    <div className="max-w-lg mx-auto">
      <h1 className="text-2xl font-bold text-gray-800 mb-6">Checkout</h1>

      {items.length === 0 ? (
        <p className="text-gray-400 text-sm">Nothing to check out.</p>
      ) : (
        <>
          <ul className="divide-y divide-gray-100 mb-6">
            {items.map((item) => (
              <li key={item.id} className="py-3 flex justify-between text-sm">
                <span className="text-gray-700">
                  {item.productName} × {item.quantity}
                </span>
                <span className="font-medium text-gray-800">€{item.lineTotal.toFixed(2)}</span>
              </li>
            ))}
          </ul>

          <div className="border-t border-gray-200 pt-4 space-y-1 text-sm mb-6">
            <div className="flex justify-between text-gray-600">
              <span>Subtotal</span><span>€{cart?.subtotal.toFixed(2)}</span>
            </div>
            <div className="flex justify-between text-gray-600">
              <span>VAT</span><span>€{cart?.vat.toFixed(2)}</span>
            </div>
            <div className="flex justify-between font-bold text-gray-800 text-base pt-2 border-t border-gray-200">
              <span>Total</span><span>€{cart?.total.toFixed(2)}</span>
            </div>
          </div>

          {checkout.isError && (
            <p className="text-red-500 text-sm mb-4">Checkout failed. Please try again.</p>
          )}

          <button onClick={() => checkout.mutate()}
            disabled={checkout.isPending}
            className="w-full bg-indigo-600 text-white py-3 rounded font-medium hover:bg-indigo-700 disabled:opacity-50">
            {checkout.isPending ? 'Placing order…' : 'Place order'}
          </button>
        </>
      )}
    </div>
  )
}
