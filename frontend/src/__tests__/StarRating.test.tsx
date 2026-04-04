import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { StarRating } from '../components/ui/StarRating'

describe('StarRating', () => {
  it('renders 5 stars total', () => {
    render(<StarRating rating={3} />)
    // Each star is an SVG; there should be exactly 5
    const svgs = document.querySelectorAll('svg')
    expect(svgs).toHaveLength(5)
  })

  it('shows review count when provided', () => {
    render(<StarRating rating={4} count={42} />)
    expect(screen.getByText('(42)')).toBeInTheDocument()
  })

  it('hides count when not provided', () => {
    render(<StarRating rating={4} />)
    expect(screen.queryByText(/\(/)).not.toBeInTheDocument()
  })

  it('highlights correct number of filled stars at rating 5', () => {
    const { container } = render(<StarRating rating={5} />)
    const filled = container.querySelectorAll('.text-yellow-400')
    const empty  = container.querySelectorAll('.text-gray-200')
    expect(filled).toHaveLength(5)
    expect(empty).toHaveLength(0)
  })

  it('highlights correct number of filled stars at rating 1', () => {
    const { container } = render(<StarRating rating={1} />)
    const filled = container.querySelectorAll('.text-yellow-400')
    expect(filled).toHaveLength(1)
  })

  it('handles zero rating — no filled stars', () => {
    const { container } = render(<StarRating rating={0} />)
    const filled = container.querySelectorAll('.text-yellow-400')
    expect(filled).toHaveLength(0)
  })
})
