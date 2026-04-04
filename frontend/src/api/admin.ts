import api from './client'

// ---- Types ----
export interface AdminProduct {
  id: string; name: string; description: string; imageUrl: string
  vatRate: number; quantity: number; active: boolean; categoryId: string; saleId: string | null
}
export interface AdminProductRequest {
  name: string; description: string; imageUrl: string; vatRate: number
  quantity: number; active: boolean; categoryId: string; saleId?: string
}
export interface AdminUser {
  id: string; username: string; email: string; firstName: string
  lastName: string; active: boolean; userTypeName: string; roles: string[]
}
export interface AdminUserRequest { active: boolean; userTypeId: string }
export interface AdminOrder {
  id: string; number: number; date: string; status: string; total: number; items: AdminOrderItem[]
}
export interface AdminOrderItem {
  productId: string; productName: string; quantity: number
  unitPrice: number; vatRate: number; lineTotal: number
}
export interface AdminSale {
  id: string; value: number; startDate: string; stopDate: string; active: boolean
}
export interface AdminSaleRequest {
  value: number; startDate: string; stopDate: string; active: boolean
}
export interface AdminCategory {
  id: string; name: string; active: boolean; parentId: string | null
}
export interface AdminCategoryRequest {
  id: string; name: string; active: boolean; parentId?: string
}
export interface AdminRole {
  id: string; code: string; name: string; active: boolean
}
export interface AdminRoleRequest { code: string; name: string; active: boolean }
export interface AdminUserType {
  id: string; name: string; active: boolean
}
export interface AdminUserTypeRequest { name: string; active: boolean }
export interface AdminCountry { id: string; name: string; active: boolean }
export interface AdminCountryRequest { name: string; active: boolean }
export interface AdminTown { id: string; name: string; active: boolean; countryId: string }
export interface AdminTownRequest { name: string; active: boolean; countryId: string }
export interface AdminMenu {
  id: string; name: string; active: boolean; actionName: string; controllerName: string; parentId: string | null
}
export interface AdminMenuRequest {
  id: string; name: string; active: boolean; actionName: string; controllerName: string; parentId?: string
}
export interface AdminCarousel { id: string; imageUrl: string; description: string; active: boolean }
export interface AdminCarouselRequest { imageUrl: string; description: string; active: boolean }
export interface AdminReview {
  id: string; description: string; rating: number; date: string; active: boolean
  username: string; productId: string
}
export interface AdminAudit {
  id: string; description: string; type: string; userId: string | null
}

// ---- API helpers ----
const a = (path: string) => `/admin${path}`

const crud = <T, R = Partial<T>>(path: string) => ({
  list:   ()              => api.get<T[]>(a(path)).then(r => r.data),
  get:    (id: string)    => api.get<T>(a(`${path}/${id}`)).then(r => r.data),
  create: (data: R)       => api.post<T>(a(path), data).then(r => r.data),
  update: (id: string, data: R) => api.put<T>(a(`${path}/${id}`), data).then(r => r.data),
  remove: (id: string)    => api.delete(a(`${path}/${id}`)),
})

export const adminApi = {
  products: {
    ...crud<AdminProduct, AdminProductRequest>('/products'),
    list: () => api.get<{ content: AdminProduct[] }>(a('/products')).then(r => r.data.content),
  },
  categories:crud<AdminCategory, AdminCategoryRequest>('/categories'),
  users: {
    list:   ()                                   => api.get<AdminUser[]>(a('/users')).then(r => r.data),
    update: (id: string, data: AdminUserRequest) => api.put<AdminUser>(a(`/users/${id}`), data).then(r => r.data),
  },
  orders: {
    list:         ()           => api.get<{ content: AdminOrder[] }>(a('/orders')).then(r => r.data.content),
    get:          (id: string) => api.get<AdminOrder>(a(`/orders/${id}`)).then(r => r.data),
    updateStatus: (id: string, status: string) =>
      api.put(a(`/orders/${id}/status`), { status }),
  },
  sales:     crud<AdminSale,     AdminSaleRequest>('/sales'),
  roles:     crud<AdminRole,     AdminRoleRequest>('/roles'),
  userTypes: crud<AdminUserType, AdminUserTypeRequest>('/user-types'),
  countries: crud<AdminCountry,  AdminCountryRequest>('/countries'),
  towns:     crud<AdminTown,     AdminTownRequest>('/towns'),
  menus:     crud<AdminMenu,     AdminMenuRequest>('/menus'),
  carousel:  crud<AdminCarousel, AdminCarouselRequest>('/carousel'),
  reviews: {
    list:      ()                               => api.get<{ content: AdminReview[] }>(a('/reviews')).then(r => r.data.content),
    setActive: (id: string, active: boolean)    => api.put(a(`/reviews/${id}/active`), { active }),
    remove:    (id: string)                     => api.delete(a(`/reviews/${id}`)),
  },
  audits: {
    list: () => api.get<AdminAudit[]>(a('/audits')).then(r => r.data),
  },
}
