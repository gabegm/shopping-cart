interface Column<T> {
  key: keyof T | string
  header: string
  render?: (row: T) => React.ReactNode
}

interface Props<T> {
  columns: Column<T>[]
  data: T[]
  onEdit?: (row: T) => void
  onDelete?: (row: T) => void
  onToggle?: (row: T) => void
  keyField?: keyof T
}

export function DataTable<T extends Record<string, any>>({
  columns, data, onEdit, onDelete, onToggle, keyField = 'id' as keyof T,
}: Props<T>) {
  if (!data.length) return <p className="text-gray-400 text-sm py-4">No records found.</p>

  return (
    <div className="overflow-x-auto rounded border border-gray-200">
      <table className="min-w-full text-sm">
        <thead className="bg-gray-50 border-b border-gray-200">
          <tr>
            {columns.map((c) => (
              <th key={String(c.key)} className="px-4 py-2 text-left font-medium text-gray-600 whitespace-nowrap">
                {c.header}
              </th>
            ))}
            {(onEdit || onDelete || onToggle) && (
              <th className="px-4 py-2 text-right font-medium text-gray-600">Actions</th>
            )}
          </tr>
        </thead>
        <tbody className="divide-y divide-gray-100">
          {data.map((row) => (
            <tr key={String(row[keyField])} className="hover:bg-gray-50">
              {columns.map((c) => (
                <td key={String(c.key)} className="px-4 py-2 text-gray-700">
                  {c.render ? c.render(row) : String(row[c.key as string] ?? '')}
                </td>
              ))}
              {(onEdit || onDelete || onToggle) && (
                <td className="px-4 py-2 text-right whitespace-nowrap space-x-2">
                  {onToggle && (
                    <button onClick={() => onToggle(row)}
                      className={`text-xs px-2 py-1 rounded ${row.active ? 'bg-green-100 text-green-700 hover:bg-green-200' : 'bg-gray-100 text-gray-500 hover:bg-gray-200'}`}>
                      {row.active ? 'Active' : 'Inactive'}
                    </button>
                  )}
                  {onEdit && (
                    <button onClick={() => onEdit(row)}
                      className="text-xs text-indigo-600 hover:text-indigo-800">Edit</button>
                  )}
                  {onDelete && (
                    <button onClick={() => onDelete(row)}
                      className="text-xs text-red-500 hover:text-red-700">Delete</button>
                  )}
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
