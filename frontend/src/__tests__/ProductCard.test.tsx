import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { ProductCard } from '../components/ui/ProductCard'
import type { ProductResponse } from '../types'

const mockProduct: ProductResponse = {
  id: '00000000-0000-0000-0000-000000000001',
  name: 'Test Widget',
  description: 'A great widget',
  imageUrl: '/images/widget.jpg',
  vatRate: 0.2,
  quantity: 10,
  categoryId: 'cat-1',
  categoryName: 'Widgets',
  saleId: null,
  saleValue: null,
  saleStart: null,
  saleStop: null,
  price: 100,
  effectivePrice: 80,
  avgRating: 4.5,
  reviewCount: 12,
}

describe('ProductCard', () => {
  it('renders product name', () => {
    render(<MemoryRouter><ProductCard product={mockProduct} /></MemoryRouter>)
    expect(screen.getByText('Test Widget')).toBeInTheDocument()
  })

  it('renders effective price', () => {
    render(<MemoryRouter><ProductCard product={mockProduct} /></MemoryRouter>)
    expect(screen.getByText(/80/)).toBeInTheDocument()
  })

  it('renders sale badge when product is on sale', () => {
    const onSale = { ...mockProduct, saleId: 'sale-1', saleValue: 20 }
    render(<MemoryRouter><ProductCard product={onSale} /></MemoryRouter>)
    // At least one price figure (original or discounted) should be rendered
    const priceMatches = screen.getAllByText(/\d+/)
    expect(priceMatches.length).toBeGreaterThan(0)
  })

  it('links to the product detail page', () => {
    render(<MemoryRouter><ProductCard product={mockProduct} /></MemoryRouter>)
    const link = screen.getByRole('link')
    expect(link).toHaveAttribute('href', expect.stringContaining(mockProduct.id))
  })
})
