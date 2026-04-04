import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminCarousel, AdminCarouselRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminCarouselRequest = { imageUrl: '', description: '', active: true }

export function AdminCarouselPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminCarousel | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminCarouselRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-carousel'], queryFn: adminApi.carousel.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.carousel.update(editing.id, form) : adminApi.carousel.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-carousel'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.carousel.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-carousel'] }),
  })
  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (c: AdminCarousel) => { setForm({ imageUrl: c.imageUrl, description: c.description, active: c.active }); setEditing(c); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }
  const tf = (k: keyof AdminCarouselRequest) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((p) => ({ ...p, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }))

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Carousel Items</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'description', header: 'Description' },
          { key: 'imageUrl', header: 'Image URL' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm('Delete carousel item?')) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Item' : 'New Carousel Item'} onClose={closeModal}>
          <div className="space-y-3">
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Image URL</label>
              <input value={form.imageUrl} onChange={tf('imageUrl')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Description</label>
              <input value={form.description} onChange={tf('description')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={form.active} onChange={tf('active')} /> Active</label>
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
