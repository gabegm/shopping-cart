import { useQuery } from '@tanstack/react-query'
import { useSearchParams } from 'react-router-dom'
import { productsApi, categoriesApi } from '../../api/products'
import { ProductCard } from '../../components/ui/ProductCard'

export function ProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const category = searchParams.get('category') ?? undefined

  const { data: products, isLoading } = useQuery({
    queryKey: ['products', category],
    queryFn: () => productsApi.list({ category }),
  })

  const { data: categories } = useQuery({
    queryKey: ['categories'],
    queryFn: categoriesApi.list,
  })

  return (
    <div className="flex gap-6">
      {/* Sidebar */}
      <aside className="w-48 shrink-0">
        <h2 className="text-sm font-semibold text-gray-600 uppercase tracking-wide mb-3">Categories</h2>
        <ul className="space-y-1">
          <li>
            <button
              onClick={() => setSearchParams({})}
              className={`text-sm w-full text-left px-2 py-1 rounded ${!category ? 'bg-indigo-50 text-indigo-700 font-medium' : 'text-gray-600 hover:bg-gray-100'}`}
            >
              All products
            </button>
          </li>
          {categories?.map((c) => (
            <li key={c.id}>
              <button
                onClick={() => setSearchParams({ category: c.id })}
                className={`text-sm w-full text-left px-2 py-1 rounded ${category === c.id ? 'bg-indigo-50 text-indigo-700 font-medium' : 'text-gray-600 hover:bg-gray-100'}`}
              >
                {c.name}
              </button>
            </li>
          ))}
        </ul>
      </aside>

      {/* Grid */}
      <div className="flex-1">
        {isLoading ? (
          <p className="text-gray-400 text-sm">Loading…</p>
        ) : !products?.length ? (
          <p className="text-gray-400 text-sm">No products found.</p>
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
            {products.map((p) => <ProductCard key={p.id} product={p} />)}
          </div>
        )}
      </div>
    </div>
  )
}
