import { createContext, useContext } from "react"

export type CartItem = {
  productId: number
  stockItemId: number
  productName: string
  price: number
  quantity: number
}

export type CartContextValue = {
  items: CartItem[]
  totalCount: number
  totalPrice: number
  addItem: (item: CartItem) => void
  removeItem: (stockItemId: number) => void
  clearCart: () => void
}

export const CartContext = createContext<CartContextValue | null>(null)

export function useCart() {
  const context = useContext(CartContext)
  if (!context) {
    throw new Error("useCart must be used inside CartProvider")
  }
  return context
}