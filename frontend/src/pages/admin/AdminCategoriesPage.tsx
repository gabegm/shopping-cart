import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminCategory, AdminCategoryRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminCategoryRequest = { id: '', name: '', active: true }

export function AdminCategoriesPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminCategory | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminCategoryRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-categories'], queryFn: adminApi.categories.list })

  const save = useMutation({
    mutationFn: () => editing
      ? adminApi.categories.update(editing.id, form)
      : adminApi.categories.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-categories'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.categories.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-categories'] }),
  })

  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (c: AdminCategory) => { setForm({ id: c.id, name: c.name, active: c.active, parentId: c.parentId ?? undefined }); setEditing(c); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }
  const f = (k: keyof AdminCategoryRequest) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((p) => ({ ...p, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }))

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Categories</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'id', header: 'ID' },
          { key: 'name', header: 'Name' },
          { key: 'parentId', header: 'Parent' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm(`Delete "${r.name}"?`)) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Category' : 'New Category'} onClose={closeModal}>
          <div className="space-y-3">
            {!editing && <div><label className="block text-xs font-medium text-gray-600 mb-1">ID</label>
              <input value={form.id} onChange={f('id')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>}
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Name</label>
              <input value={form.name} onChange={f('name')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Parent ID</label>
              <input value={form.parentId ?? ''} onChange={f('parentId')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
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
