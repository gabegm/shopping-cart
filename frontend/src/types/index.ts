// ---- Auth ----
export interface AuthResponse {
  username: string
  roles: string[]
}

// ---- User Profile ----
export interface UserProfileResponse {
  id: string
  username: string
  email: string
  firstName: string
  lastName: string
  contact: number
  dob: string
  gender: string
  house: string
  street: string
  townId: string
  townName: string
  userTypeId: string
  userTypeName: string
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

// ---- Menu ----
export interface MenuTreeResponse {
  id: string
  name: string
  actionName: string
  controllerName: string
  children: MenuTreeResponse[]
}

// ---- Carousel ----
export interface CarouselItem {
  id: string
  imageUrl: string
  description: string
  active: boolean
}
