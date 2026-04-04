import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminRole, AdminRoleRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminRoleRequest = { code: '', name: '', active: true }

export function AdminRolesPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminRole | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminRoleRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-roles'], queryFn: adminApi.roles.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.roles.update(editing.id, form) : adminApi.roles.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-roles'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.roles.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-roles'] }),
  })

  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (r: AdminRole) => { setForm({ code: r.code, name: r.name, active: r.active }); setEditing(r); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }
  const tf = (k: keyof AdminRoleRequest) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((p) => ({ ...p, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }))

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Roles</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'code', header: 'Code' },
          { key: 'name', header: 'Name' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm(`Delete role "${r.code}"?`)) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Role' : 'New Role'} onClose={closeModal}>
          <div className="space-y-3">
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Code</label>
              <input value={form.code} onChange={tf('code')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">Name</label>
              <input value={form.name} onChange={tf('name')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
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
