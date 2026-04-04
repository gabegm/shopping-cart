import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
import type { AdminOrder } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const STATUSES = ['PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED']

export function AdminOrdersPage() {
  const qc = useQueryClient()
  const [viewing, setViewing] = useState<AdminOrder | null>(null)
  const [editStatus, setEditStatus] = useState<AdminOrder | null>(null)
  const [status, setStatus] = useState('')

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-orders'], queryFn: adminApi.orders.list })

  const updateStatus = useMutation({
    mutationFn: () => adminApi.orders.updateStatus(editStatus!.id, status),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-orders'] }); setEditStatus(null) },
  })

  const openStatus = (o: AdminOrder) => { setStatus(o.status); setEditStatus(o) }

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800 mb-4">Orders</h1>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'number', header: '#' },
          { key: 'date', header: 'Date' },
          { key: 'status', header: 'Status', render: (r) => (
            <span className={`text-xs px-2 py-0.5 rounded-full ${r.status === 'PENDING' ? 'bg-yellow-100 text-yellow-700' : r.status === 'SHIPPED' ? 'bg-blue-100 text-blue-700' : 'bg-green-100 text-green-700'}`}>{r.status}</span>
          )},
          { key: 'total', header: 'Total', render: (r) => `€${r.total.toFixed(2)}` },
        ]}
        onEdit={openStatus}
        onToggle={(r) => setViewing(r)}
        />
      )}
      {editStatus && (
        <Modal title={`Order #${editStatus.number} — Update Status`} onClose={() => setEditStatus(null)}>
          <div className="space-y-3">
            <select value={status} onChange={(e) => setStatus(e.target.value)}
              className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm">
              {STATUSES.map((s) => <option key={s}>{s}</option>)}
            </select>
            <button onClick={() => updateStatus.mutate()} disabled={updateStatus.isPending}
              className="w-full bg-indigo-600 text-white py-2 rounded text-sm hover:bg-indigo-700 disabled:opacity-50">
              {updateStatus.isPending ? 'Saving…' : 'Update'}
            </button>
          </div>
        </Modal>
      )}
      {viewing && (
        <Modal title={`Order #${viewing.number}`} onClose={() => setViewing(null)}>
          <ul className="divide-y text-sm">
            {viewing.items.map((item, i) => (
              <li key={i} className="py-2 flex justify-between">
                <span>{item.productName} × {item.quantity}</span>
                <span>€{item.lineTotal.toFixed(2)}</span>
              </li>
            ))}
          </ul>
          <p className="mt-3 text-right font-semibold">Total: €{viewing.total.toFixed(2)}</p>
        </Modal>
      )}
    </div>
  )
}
