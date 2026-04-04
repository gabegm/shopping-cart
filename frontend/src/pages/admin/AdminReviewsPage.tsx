import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { adminApi } from '../../api/admin'
import type { AdminReview } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { StarRating } from '../../components/ui/StarRating'

export function AdminReviewsPage() {
  const qc = useQueryClient()
  const { data = [], isLoading } = useQuery({ queryKey: ['admin-reviews'], queryFn: adminApi.reviews.list })

  const toggle = useMutation({
    mutationFn: (r: AdminReview) => adminApi.reviews.setActive(r.id, !r.active),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-reviews'] }),
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.reviews.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-reviews'] }),
  })

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800 mb-4">Reviews</h1>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'username', header: 'User' },
          { key: 'productId', header: 'Product ID' },
          { key: 'rating', header: 'Rating', render: (r) => <StarRating rating={r.rating} /> },
          { key: 'description', header: 'Review', render: (r) => <span className="line-clamp-1 max-w-xs block">{r.description}</span> },
          { key: 'date', header: 'Date' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]}
        onToggle={(r) => toggle.mutate(r)}
        onDelete={(r) => { if (confirm('Delete review?')) del.mutate(r.id) }}
        />
      )}
    </div>
  )
}
