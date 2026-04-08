export interface CartItem {
  id: string
  name: string
  price: number
  currency: string
  quantity: number
  imageUrl?: string
}

export interface Customer {
  id: string
  merchantId: string
  email: string
  name: string
}

export interface Product {
  id: string
  name: string
  description?: string
  price: number
  currency: string
  imageUrl?: string
}

export interface CartContextType {
  items: CartItem[]
  addItem: (product: CartItem) => void
  removeItem: (id: string) => void
  updateQuantity: (id: string, quantity: number) => void
  clearCart: () => void
  total: number
}