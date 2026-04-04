import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { userApi } from '../../api/user'
import type { UpdateProfileRequest } from '../../api/user'
import type { UserProfileResponse } from '../../types'

export function ProfilePage() {
  const qc = useQueryClient()
  const [editing, setEditing] = useState(false)
  const [form, setForm] = useState<UpdateProfileRequest | null>(null)
  const [saved, setSaved] = useState(false)

  const { data: profile, isLoading } = useQuery({
    queryKey: ['profile'],
    queryFn: userApi.getProfile,
  })

  const save = useMutation({
    mutationFn: () => userApi.updateProfile(form!),
    onSuccess: (updated) => {
      qc.setQueryData(['profile'], updated)
      setEditing(false)
      setSaved(true)
      setTimeout(() => setSaved(false), 2000)
    },
  })

  const startEdit = (p: UserProfileResponse) => {
    setForm({ email: p.email, contact: p.contact, house: p.house, street: p.street, townId: p.townId })
    setEditing(true)
  }

  if (isLoading) return <p className="text-gray-400 text-sm">Loading…</p>
  if (!profile) return null

  return (
    <div className="max-w-lg mx-auto">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">My Profile</h1>
        {!editing && (
          <button onClick={() => startEdit(profile)}
            className="text-sm text-indigo-600 hover:underline">Edit</button>
        )}
      </div>

      {saved && <p className="mb-4 text-sm text-green-600">Profile updated!</p>}

      {!editing ? (
        <dl className="space-y-3 text-sm">
          {([
            ['Username', profile.username],
            ['Name', `${profile.firstName} ${profile.lastName}`],
            ['Email', profile.email],
            ['Date of birth', profile.dob],
            ['Gender', profile.gender],
            ['Phone', String(profile.contact)],
            ['Address', `${profile.house}, ${profile.street}`],
            ['Town', profile.townName],
            ['User type', profile.userTypeName],
          ] as [string, string][]).map(([label, value]) => (
            <div key={label} className="flex justify-between border-b border-gray-100 pb-2">
              <dt className="font-medium text-gray-600">{label}</dt>
              <dd className="text-gray-800">{value}</dd>
            </div>
          ))}
        </dl>
      ) : (
        <form onSubmit={(e) => { e.preventDefault(); save.mutate() }} className="space-y-3">
          {([
            ['email', 'Email', 'email'],
            ['contact', 'Phone', 'tel'],
            ['house', 'House / number', 'text'],
            ['street', 'Street', 'text'],
            ['townId', 'Town ID', 'text'],
          ] as [keyof UpdateProfileRequest, string, string][]).map(([k, label, type]) => (
            <div key={k}>
              <label className="block text-xs font-medium text-gray-600 mb-1">{label}</label>
              <input type={type} value={String(form![k])}
                onChange={(e) => setForm((p) => ({ ...p!, [k]: type === 'tel' ? Number(e.target.value) : e.target.value }))}
                className="w-full border border-gray-300 rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
            </div>
          ))}
          <div className="flex gap-3 pt-2">
            <button type="submit" disabled={save.isPending}
              className="flex-1 bg-indigo-600 text-white py-2 rounded text-sm hover:bg-indigo-700 disabled:opacity-50">
              {save.isPending ? 'Saving…' : 'Save changes'}
            </button>
            <button type="button" onClick={() => setEditing(false)}
              className="flex-1 border border-gray-300 text-gray-600 py-2 rounded text-sm hover:bg-gray-50">
              Cancel
            </button>
          </div>
        </form>
      )}
    </div>
  )
}
