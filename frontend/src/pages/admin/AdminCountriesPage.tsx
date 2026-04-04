import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { adminApi } from '../../api/admin'
 import type { AdminCountry, AdminCountryRequest } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'
import { Modal } from '../../components/ui/Modal'

const blank: AdminCountryRequest = { name: '', active: true }

export function AdminCountriesPage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState<AdminCountry | null>(null)
  const [creating, setCreating] = useState(false)
  const [form, setForm] = useState<AdminCountryRequest>(blank)

  const { data = [], isLoading } = useQuery({ queryKey: ['admin-countries'], queryFn: adminApi.countries.list })
  const save = useMutation({
    mutationFn: () => editing ? adminApi.countries.update(editing.id, form) : adminApi.countries.create(form),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['admin-countries'] }); closeModal() },
  })
  const del = useMutation({
    mutationFn: (id: string) => adminApi.countries.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-countries'] }),
  })
  const openCreate = () => { setForm(blank); setCreating(true); setEditing(null) }
  const openEdit = (c: AdminCountry) => { setForm({ name: c.name, active: c.active }); setEditing(c); setCreating(false) }
  const closeModal = () => { setEditing(null); setCreating(false) }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-xl font-semibold text-gray-800">Countries</h1>
        <button onClick={openCreate} className="bg-indigo-600 text-white px-3 py-1.5 rounded text-sm hover:bg-indigo-700">+ New</button>
      </div>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'name', header: 'Name' },
          { key: 'active', header: 'Active', render: (r) => r.active ? '✓' : '✗' },
        ]} onEdit={openEdit} onDelete={(r) => { if (confirm(`Delete "${r.name}"?`)) del.mutate(r.id) }} />
      )}
      {(creating || editing) && (
        <Modal title={editing ? 'Edit Country' : 'New Country'} onClose={closeModal}>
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
