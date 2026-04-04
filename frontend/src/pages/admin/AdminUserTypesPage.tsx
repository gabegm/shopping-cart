import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminUserType, AdminUserTypeRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminUserTypeRequest = { name: '', active: true }

export function AdminUserTypesPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminUserType | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminUserTypeRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-user-types'], queryFn: adminApi.userTypes.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.userTypes.update(editing.id, form) : adminApi.userTypes.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-user-types'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.userTypes.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-user-types'] }),
  })
  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (t: AdminUserType) => { setForm({ name: t.name, active: t.active }); setEditing(t); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">User Types</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'name', header: 'Name' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm(`Delete "${r.name}"?`)) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit User Type' : 'New User Type'} onClose={closeModal}>
          <div className="space-y-3">
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Name</label>
              <input value={form.name} onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))}
                className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <label className="flex items-center gap-2 text-sm">
              <input type="checkbox" checked={form.active} onChange={(e) => setForm((p) => ({ ...p, active: e.target.checked }))} /> Active
            </label>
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
