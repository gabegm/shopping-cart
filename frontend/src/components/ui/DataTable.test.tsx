import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { DataTable } from './DataTable'

type Item = { id: string; name: string; active: boolean }

const columns = [
  { key: 'name' as keyof Item, header: 'Name' },
]

const data: Item[] = [
  { id: '1', name: 'Widget A', active: true },
  { id: '2', name: 'Widget B', active: false },
]

describe('DataTable', () => {
  it('renders empty state when data is empty', () => {
    render(<DataTable columns={columns} data={[]} />)
    expect(screen.getByText('No records found.')).toBeInTheDocument()
  })

  it('renders column headers', () => {
    render(<DataTable columns={columns} data={data} />)
    expect(screen.getByText('Name')).toBeInTheDocument()
  })

  it('renders a row for each data item', () => {
    render(<DataTable columns={columns} data={data} />)
    expect(screen.getByText('Widget A')).toBeInTheDocument()
    expect(screen.getByText('Widget B')).toBeInTheDocument()
  })

  it('calls onEdit with correct row when Edit button clicked', async () => {
    const onEdit = vi.fn()
    render(<DataTable columns={columns} data={data} onEdit={onEdit} />)
    const editButtons = screen.getAllByText('Edit')
    await userEvent.click(editButtons[0])
    expect(onEdit).toHaveBeenCalledWith(data[0])
  })

  it('calls onDelete with correct row when Delete button clicked', async () => {
    const onDelete = vi.fn()
    render(<DataTable columns={columns} data={data} onDelete={onDelete} />)
    const deleteButtons = screen.getAllByText('Delete')
    await userEvent.click(deleteButtons[1])
    expect(onDelete).toHaveBeenCalledWith(data[1])
  })

  it('shows Active/Inactive toggle buttons when onToggle provided', () => {
    render(<DataTable columns={columns} data={data} onToggle={vi.fn()} />)
    expect(screen.getByText('Active')).toBeInTheDocument()
    expect(screen.getByText('Inactive')).toBeInTheDocument()
  })

  it('calls onToggle with correct row when toggle clicked', async () => {
    const onToggle = vi.fn()
    render(<DataTable columns={columns} data={data} onToggle={onToggle} />)
    await userEvent.click(screen.getByText('Active'))
    expect(onToggle).toHaveBeenCalledWith(data[0])
  })

  it('does not render action column when no callbacks provided', () => {
    render(<DataTable columns={columns} data={data} />)
    expect(screen.queryByText('Edit')).not.toBeInTheDocument()
    expect(screen.queryByText('Delete')).not.toBeInTheDocument()
  })

  it('uses custom render function when provided', () => {
    const cols = [
      { key: 'name' as keyof Item, header: 'Name', render: (row: Item) => <strong>{row.name.toUpperCase()}</strong> },
    ]
    render(<DataTable columns={cols} data={[data[0]]} />)
    expect(screen.getByText('WIDGET A')).toBeInTheDocument()
  })
})
