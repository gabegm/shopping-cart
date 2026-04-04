import { useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { productsApi } from '../../api/products'
import { cartApi } from '../../api/cart'
import { StarRating } from '../../components/ui/StarRating'
import { useAuthStore } from '../../store/authStore'
import { useCartStore } from '../../store/cartStore'

export function ProductDetailPage() {
  const { id } = useParams<{ id: string }>()
  const qc = useQueryClient()
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const setItemCount = useCartStore((s) => s.setItemCount)
  const [qty, setQty] = useState(1)
  const [reviewText, setReviewText] = useState('')
  const [reviewRating, setReviewRating] = useState(5)
  const [addedMsg, setAddedMsg] = useState('')

  const { data: product, isLoading } = useQuery({
    queryKey: ['product', id],
    queryFn: () => productsApi.get(id!),
    enabled: !!id,
  })

  const { data: reviews } = useQuery({
    queryKey: ['reviews', id],
    queryFn: () => productsApi.getReviews(id!),
    enabled: !!id,
  })

  const addToCart = useMutation({
    mutationFn: () => cartApi.add(id!, qty),
    onSuccess: (cart) => {
      setItemCount(cart.items.length)
      setAddedMsg('Added to cart!')
      setTimeout(() => setAddedMsg(''), 2000)
    },
  })

  const submitReview = useMutation({
    mutationFn: () => productsApi.addReview(id!, { description: reviewText, rating: reviewRating }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['reviews', id] })
      setReviewText('')
      setReviewRating(5)
    },
  })

  if (isLoading) return <p className="text-gray-400 text-sm">Loading…</p>
  if (!product) return <p className="text-red-500 text-sm">Product not found.</p>

  const hasDiscount = product.saleValue != null

  return (
    <div className="max-w-4xl mx-auto">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        {/* Image */}
        <div className="aspect-square bg-gray-100 rounded-lg overflow-hidden">
          <img src={`/images/${product.imageUrl}`} alt={product.name}
            className="w-full h-full object-cover"
            onError={(e) => { (e.target as HTMLImageElement).src = '/placeholder.png' }} />
        </div>

        {/* Info */}
        <div className="flex flex-col gap-4">
          <p className="text-sm text-gray-400">{product.categoryName}</p>
          <h1 className="text-2xl font-bold text-gray-800">{product.name}</h1>
          <StarRating rating={product.avgRating} count={product.reviewCount} />
          <p className="text-gray-600 text-sm">{product.description}</p>

          <div className="flex items-baseline gap-3">
            <span className="text-2xl font-bold text-gray-900">€{product.effectivePrice.toFixed(2)}</span>
            {hasDiscount && <>
              <span className="text-lg line-through text-gray-400">€{product.price.toFixed(2)}</span>
              <span className="text-sm text-green-600 font-medium">-{product.saleValue}%</span>
            </>}
          </div>
          <p className="text-xs text-gray-400">incl. {product.vatRate}% VAT</p>

          {product.quantity > 0 ? (
            <div className="flex items-center gap-3">
              <input type="number" min={1} max={product.quantity} value={qty}
                onChange={(e) => setQty(Number(e.target.value))}
                className="w-20 border border-gray-300 rounded px-2 py-1 text-sm" />
              <button onClick={() => addToCart.mutate()}
                disabled={addToCart.isPending}
                className="flex-1 bg-indigo-600 text-white py-2 rounded font-medium hover:bg-indigo-700 disabled:opacity-50">
                {addToCart.isPending ? 'Adding…' : addedMsg || 'Add to cart'}
              </button>
            </div>
          ) : (
            <p className="text-red-500 text-sm font-medium">Out of stock</p>
          )}
        </div>
      </div>

      {/* Reviews */}
      <section className="mt-12">
        <h2 className="text-lg font-semibold text-gray-800 mb-4">
          Reviews ({reviews?.length ?? 0})
        </h2>
        {reviews?.map((r) => (
          <div key={r.id} className="border-b border-gray-100 py-4">
            <div className="flex items-center gap-3 mb-1">
              <StarRating rating={r.rating} />
              <span className="text-sm font-medium text-gray-700">{r.username}</span>
              <span className="text-xs text-gray-400">{r.date}</span>
            </div>
            <p className="text-sm text-gray-600">{r.description}</p>
          </div>
        ))}

        {isAuthenticated && (
          <div className="mt-6">
            <h3 className="text-sm font-semibold text-gray-700 mb-2">Write a review</h3>
            <select value={reviewRating} onChange={(e) => setReviewRating(Number(e.target.value))}
              className="border border-gray-300 rounded px-2 py-1 text-sm mb-2">
              {[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{n} star{n > 1 ? 's' : ''}</option>)}
            </select>
            <textarea value={reviewText} onChange={(e) => setReviewText(e.target.value)}
              rows={3} placeholder="Share your experience…"
              className="w-full border border-gray-300 rounded px-3 py-2 text-sm mb-2" />
            <button onClick={() => submitReview.mutate()}
              disabled={!reviewText.trim() || submitReview.isPending}
              className="bg-indigo-600 text-white px-4 py-2 rounded text-sm hover:bg-indigo-700 disabled:opacity-50">
              {submitReview.isPending ? 'Submitting…' : 'Submit review'}
            </button>
          </div>
        )}
      </section>
    </div>
  )
}
