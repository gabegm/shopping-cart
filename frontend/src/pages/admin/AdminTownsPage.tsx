import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminTown, AdminTownRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminTownRequest = { name: '', active: true, countryId: '' }

export function AdminTownsPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminTown | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminTownRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-towns'], queryFn: adminApi.towns.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.towns.update(editing.id, form) : adminApi.towns.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-towns'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.towns.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-towns'] }),
  })
  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (t: AdminTown) => { setForm({ name: t.name, active: t.active, countryId: t.countryId }); setEditing(t); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }
  const tf = (k: keyof AdminTownRequest) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((p) => ({ ...p, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }))

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Towns</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'name', header: 'Name' },
          { key: 'countryId', header: 'Country ID' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm(`Delete "${r.name}"?`)) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Town' : 'New Town'} onClose={closeModal}>
          <div className="space-y-3">
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Name</label>
              <input value={form.name} onChange={tf('name')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Country ID</label>
              <input value={form.countryId} onChange={tf('countryId')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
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
