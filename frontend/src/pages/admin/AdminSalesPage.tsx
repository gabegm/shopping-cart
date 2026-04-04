import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminSale, AdminSaleRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminSaleRequest = { value: 0, startDate: '', stopDate: '', active: true }

export function AdminSalesPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminSale | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminSaleRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-sales'], queryFn: adminApi.sales.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.sales.update(editing.id, form) : adminApi.sales.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-sales'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.sales.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-sales'] }),
  })

  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (s: AdminSale) => { setForm({ value: s.value, startDate: s.startDate, stopDate: s.stopDate, active: s.active }); setEditing(s); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Sales</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'value', header: 'Discount %' },
          { key: 'startDate', header: 'Start' },
          { key: 'stopDate', header: 'End' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm('Delete sale?')) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Sale' : 'New Sale'} onClose={closeModal}>
          <div className="space-y-3">
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Discount %</label>
              <input type="number" value={form.value} onChange={(e) => setForm((p) => ({ ...p, value: Number(e.target.value) }))}
                className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Start date</label>
              <input type="date" value={form.startDate} onChange={(e) => setForm((p) => ({ ...p, startDate: e.target.value }))}
                className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">End date</label>
              <input type="date" value={form.stopDate} onChange={(e) => setForm((p) => ({ ...p, stopDate: e.target.value }))}
                className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={form.active} onChange={(e) => setForm((p) => ({ ...p, active: e.target.checked }))} /> Active</label>
            <button onClick={() => save.mutate()} disabled={save.isPending}
              className="w-full bg-indigo-600 text-white py-2 rounded text-sm hover:bg-indigo-700 disabled:opacity-50">
              {save.isPending ? 'Saving…' : 'Save'}
            </button>
          </div>
        </Modal>
      )}
    </div>
  )
}
