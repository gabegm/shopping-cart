// ---- Auth ----
export interface AuthResponse {
  username: string
  roles: string[]
}

// ---- Products ----
export interface ProductResponse {
  id: string
  name: string
  description: string
  imageUrl: string
  vatRate: number
  quantity: number
  categoryId: string
  categoryName: string
  saleId: string | null
  saleValue: number | null
  saleStart: string | null
  saleStop: string | null
  price: number
  effectivePrice: number
  avgRating: number
  reviewCount: number
}

export interface ReviewResponse {
  id: string
  description: string
  rating: number
  date: string
  username: string
}

export interface ReviewRequest {
  description: string
  rating: number
}

// ---- Cart ----
export interface CartItemResponse {
  id: string
  quantity: number
  productId: string
  productName: string
  imageUrl: string
  unitPrice: number
  effectiveUnitPrice: number
  vatRate: number
  lineTotal: number
  stock: number
}

export interface CartResponse {
  items: CartItemResponse[]
  subtotal: number
  vat: number
  total: number
}

// ---- Orders ----
export interface OrderItemResponse {
  productId: string
  productName: string
  quantity: number
  unitPrice: number
  vatRate: number
  lineTotal: number
}

export interface OrderResponse {
  id: string
  number: number
  date: string
  status: string
  items: OrderItemResponse[]
  total: number
}
