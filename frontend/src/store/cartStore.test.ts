import { describe, it, expect, beforeEach } from 'vitest'
import { useCartStore } from './cartStore'

describe('cartStore', () => {
  beforeEach(() => {
    useCartStore.getState().setItemCount(0)
  })

  it('initial itemCount is 0', () => {
    expect(useCartStore.getState().itemCount).toBe(0)
  })

  it('setItemCount sets the count', () => {
    useCartStore.getState().setItemCount(5)
    expect(useCartStore.getState().itemCount).toBe(5)
  })

  it('incrementBy adds to current count', () => {
    useCartStore.getState().setItemCount(3)
    useCartStore.getState().incrementBy(2)
    expect(useCartStore.getState().itemCount).toBe(5)
  })

  it('incrementBy with negative decrements count', () => {
    useCartStore.getState().setItemCount(10)
    useCartStore.getState().incrementBy(-3)
    expect(useCartStore.getState().itemCount).toBe(7)
  })
})
