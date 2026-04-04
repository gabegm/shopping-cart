import '@testing-library/jest-dom'

// Zustand's persist middleware writes to localStorage; provide a simple in-memory mock
// so unit tests don't fail with "storage.setItem is not a function" in jsdom.
const storageMock = (() => {
  let store: Record<string, string> = {}
  return {
    getItem:    (key: string) => store[key] ?? null,
    setItem:    (key: string, value: string) => { store[key] = value },
    removeItem: (key: string) => { delete store[key] },
    clear:      () => { store = {} },
    get length() { return Object.keys(store).length },
    key:        (i: number) => Object.keys(store)[i] ?? null,
  }
})()

Object.defineProperty(window, 'localStorage', { value: storageMock, writable: true })
