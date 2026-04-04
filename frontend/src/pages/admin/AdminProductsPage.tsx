import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminProduct, AdminProductRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminProductRequest = {
  name: '', description: '', imageUrl: '', vatRate: 0, quantity: 0, active: true, categoryId: '', saleId: undefined,
}

export function AdminProductsPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminProduct | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminProductRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-products'], queryFn: adminApi.products.list })

  const save = useMutation({
    mutationFn: () => editing
      ? adminApi.products.update(editing.id, form)
      : adminApi.products.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-products'] }); closeModal() },
  })

  const del = useMutation({
    mutationFn: (id: string) => adminApi.products.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-products'] }),
  })

  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (p: AdminProduct) => { setForm({ name: p.name, description: p.description, imageUrl: p.imageUrl, vatRate: p.vatRate, quantity: p.quantity, active: p.active, categoryId: p.categoryId, saleId: p.saleId ?? undefined }); setEditing(p); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }
  const f = (k: keyof AdminProductRequest) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
    setForm((prev) => ({ ...prev, [k]: e.target.type === 'checkbox' ? (e.target as HTMLInputElement).checked : e.target.type === 'number' ? Number(e.target.value) : e.target.value }))

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Products</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable
          data={data}
          columns={[
            { key: 'name', header: 'Name' },
            { key: 'categoryId', header: 'Category' },
            { key: 'quantity', header: 'Qty' },
            { key: 'vatRate', header: 'VAT %' },
            { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
          ]}
          onEdit={openEdit}
          onDelete={(r) => { if (confirm(`Delete "${r.name}"?`)) del.mutate(r.id) }}
        />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Product' : 'New Product'} onClose={closeModal}>
          <div className="space-y-3">
            {(['name', 'imageUrl', 'categoryId'] as const).map((k) => (
              <div key={k}>
                <label className="block text-xs font-medium text-gray-600 mb-1 capitalize">{k}</label>
                <input value={form[k] as string} onChange={f(k)} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" />
              </div>
            ))}
            <div>
              <label className="block text-xs font-medium text-gray-600 mb-1">Description</label>
              <textarea value={form.description} onChange={f('description')} rows={3} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div><label className="block text-xs font-medium text-gray-600 mb-1">VAT %</label>
                <input type="number" value={form.vatRate} onChange={f('vatRate')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
              <div><label className="block text-xs font-medium text-gray-600 mb-1">Quantity</label>
                <input type="number" value={form.quantity} onChange={f('quantity')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            </div>
            <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={form.active} onChange={f('active')} /> Active</label>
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
