import { useQuery } from '@tanstack/react-query'
import { useSearchParams } from 'react-router-dom'
import { searchApi } from '../../api/search'
import { ProductCard } from '../../components/ui/ProductCard'

export function SearchPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const q = searchParams.get('q') ?? ''

  const { data: results, isLoading } = useQuery({
    queryKey: ['search', q],
    queryFn: () => searchApi.search(q),
    enabled: q.length > 1,
  })

  return (
    <div>
      <div className="mb-6 max-w-xl">
        <form onSubmit={(e) => {
          e.preventDefault()
          const val = (e.currentTarget.elements.namedItem('q') as HTMLInputElement).value
          setSearchParams(val ? { q: val } : {})
        }}>
          <div className="flex gap-2">
            <input name="q" defaultValue={q} placeholder="Search products…"
              className="flex-1 border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
            <button type="submit"
              className="bg-indigo-600 text-white px-4 py-2 rounded text-sm hover:bg-indigo-700">
              Search
            </button>
          </div>
        </form>
      </div>

      {q.length <= 1 ? (
        <p className="text-gray-400 text-sm">Enter at least 2 characters to search.</p>
      ) : isLoading ? (
        <p className="text-gray-400 text-sm">Searching…</p>
      ) : !results?.length ? (
        <p className="text-gray-500 text-sm">No results for "<strong>{q}</strong>".</p>
      ) : (
        <>
          <p className="text-sm text-gray-500 mb-4">{results.length} result{results.length !== 1 ? 's' : ''} for "<strong>{q}</strong>"</p>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4">
            {results.map((p) => <ProductCard key={p.id} product={p} />)}
          </div>
        </>
      )}
    </div>
  )
}
