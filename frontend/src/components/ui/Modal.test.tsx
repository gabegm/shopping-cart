import { describe, it, expect, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { Modal } from './Modal'

describe('Modal', () => {
  it('renders title and children', () => {
    render(
      <Modal title="Confirm Delete" onClose={vi.fn()}>
        <p>Are you sure?</p>
      </Modal>
    )
    expect(screen.getByText('Confirm Delete')).toBeInTheDocument()
    expect(screen.getByText('Are you sure?')).toBeInTheDocument()
  })

  it('calls onClose when the × button is clicked', async () => {
    const onClose = vi.fn()
    render(
      <Modal title="Test" onClose={onClose}>
        <span>content</span>
      </Modal>
    )
    await userEvent.click(screen.getByRole('button'))
    expect(onClose).toHaveBeenCalledOnce()
  })

  it('calls onClose when Escape key is pressed', async () => {
    const onClose = vi.fn()
    render(
      <Modal title="Test" onClose={onClose}>
        <span>content</span>
      </Modal>
    )
    await userEvent.keyboard('{Escape}')
    expect(onClose).toHaveBeenCalledOnce()
  })

  it('does not call onClose for other keys', async () => {
    const onClose = vi.fn()
    render(
      <Modal title="Test" onClose={onClose}>
        <span>content</span>
      </Modal>
    )
    await userEvent.keyboard('{Enter}')
    expect(onClose).not.toHaveBeenCalled()
  })
})
