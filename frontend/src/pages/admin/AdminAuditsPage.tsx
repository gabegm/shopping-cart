import { useQuery } from '@tanstack/react-query'
import { adminApi } from '../../api/admin'
import { DataTable } from '../../components/ui/DataTable'

export function AdminAuditsPage() {
  const { data = [], isLoading } = useQuery({ queryKey: ['admin-audits'], queryFn: adminApi.audits.list })

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800 mb-4">Audit Log</h1>
      {isLoading ? <p className="text-gray-400 text-sm">Loading…</p> : (
        <DataTable data={data} columns={[
          { key: 'type', header: 'Type' },
          { key: 'description', header: 'Description' },
          { key: 'userId', header: 'User ID' },
        ]} />
      )}
    </div>
  )
}
