import { useEffect, useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { getCarouselItems } from '../api/content'
import { productsApi } from '../api/products'
import { ProductCard } from '../components/ui/ProductCard'
import type { CarouselItem } from '../types'

function Carousel({ items }: { items: CarouselItem[] }) {
  const [current, setCurrent] = useState(0)

  useEffect(() => {
    if (items.length <= 1) return
    const id = setInterval(() => setCurrent(c => (c + 1) % items.length), 4000)
    return () => clearInterval(id)
  }, [items.length])

  if (items.length === 0) return null

  const item = items[current]
  return (
    <div className="relative w-full h-72 md:h-96 overflow-hidden rounded-xl shadow">
      <img src={item.imageUrl} alt={item.description}
        className="w-full h-full object-cover transition-all duration-500" />
      <div className="absolute inset-0 bg-black/30 flex items-end p-6">
        <p className="text-white text-xl font-semibold drop-shadow">{item.description}</p>
      </div>
      {items.length > 1 && (
        <div className="absolute bottom-3 left-1/2 -translate-x-1/2 flex gap-2">
          {items.map((_, i) => (
            <button key={i} onClick={() => setCurrent(i)}
              className={`w-2.5 h-2.5 rounded-full transition-colors ${i === current ? 'bg-white' : 'bg-white/50'}`} />
          ))}
        </div>
      )}
    </div>
  )
}

export function HomePage() {
  const { data: carouselItems = [] } = useQuery({
    queryKey: ['carousel'],
    queryFn: getCarouselItems,
    staleTime: 10 * 60 * 1000,
  })

  const { data: allProducts = [] } = useQuery({
    queryKey: ['products-featured'],
    queryFn: () => productsApi.list(),
    staleTime: 5 * 60 * 1000,
  })
  const featuredProducts = allProducts.slice(0, 8)

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 space-y-12">
      <Carousel items={carouselItems} />

      <section>
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold text-gray-800">Featured Products</h2>
          <Link to="/products" className="text-indigo-600 hover:underline text-sm">View all →</Link>
        </div>
        {featuredProducts.length === 0 ? (
          <p className="text-gray-400 text-center py-8">No products available yet.</p>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
            {featuredProducts.map(p => <ProductCard key={p.id} product={p} />)}
          </div>
        )}
      </section>
    </div>
  )
}

