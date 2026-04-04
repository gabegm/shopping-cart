import { create } from 'zustand'

interface CartState {
  itemCount: number
  setItemCount: (n: number) => void
  incrementBy: (n: number) => void
}

export const useCartStore = create<CartState>()((set) => ({
  itemCount: 0,
  setItemCount: (n) => set({ itemCount: n }),
  incrementBy: (n) => set((s) => ({ itemCount: s.itemCount + n })),
}))
