import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminUser, AdminUserRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

export function AdminUsersPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminUser | null>(null)
  const [form, setForm] = useState<AdminUserRequest>({ active: true, userTypeId: '' })

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-users'], queryFn: adminApi.users.list })

  const save = useMutation({
    mutationFn: () => adminApi.users.update(editing!.id, form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-users'] }); setEditing(null) },
  })

  const openEdit = (u: AdminUser) => { setForm({ active: u.active, userTypeId: u.userTypeName }); setEditing(u) }

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800 mb-4">Users</h1>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'username', header: 'Username' },
          { key: 'email', header: 'Email' },
          { key: 'firstName', header: 'First name' },
          { key: 'lastName', header: 'Last name' },
          { key: 'userTypeName', header: 'Type' },
          { key: 'roles', header: 'Roles', render: (r) => r.roles.join(', ') },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} />
      )}
      {editing && (
        <Modal title={`Edit ${editing.username}`} onClose={() => setEditing(null)}>
          <div className="space-y-3">
            <label className="flex items-center gap-2 text-sm">
              <input type="checkbox" checked={form.active} onChange={(e) => setForm((p) => ({ ...p, active: e.target.checked }))} /> Active
            </label>
            <div><label className="block text-xs font-medium text-gray-600 mb-1">User Type ID</label>
              <input value={form.userTypeId} onChange={(e) => setForm((p) => ({ ...p, userTypeId: e.target.value }))}
                className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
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
