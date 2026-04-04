import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminMenu, AdminMenuRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminMenuRequest = { id: '', name: '', active: true, actionName: '', controllerName: '' }

export function AdminMenusPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminMenu | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminMenuRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-menus'], queryFn: adminApi.menus.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.menus.update(editing.id, form) : adminApi.menus.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-menus'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.menus.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-menus'] }),
  })
  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (m: AdminMenu) => { setForm({ id: m.id, name: m.name, active: m.active, actionName: m.actionName, controllerName: m.controllerName, parentId: m.parentId ?? undefined }); setEditing(m); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }
  const tf = (k: keyof AdminMenuRequest) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((p) => ({ ...p, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value }))

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Menus</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'id', header: 'ID' },
          { key: 'name', header: 'Name' },
          { key: 'actionName', header: 'Action' },
          { key: 'controllerName', header: 'Controller' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm(`Delete menu "${r.id}"?`)) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Menu' : 'New Menu'} onClose={closeModal}>
          <div className="space-y-3">
            {!editing && <div><label className="block text-xs font-medium text-gray-600 mb-1">ID</label>
              <input value={form.id} onChange={tf('id')} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>}
            {(['name', 'actionName', 'controllerName', 'parentId'] as const).map((k) => (
              <div key={k}><label className="block text-xs font-medium text-gray-600 mb-1 capitalize">{k}</label>
                <input value={form[k] as string ?? ''} onChange={tf(k)} className="w-full border border-gray-300 rounded px-2 py-1.5 text-sm" /></div>
            ))}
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
