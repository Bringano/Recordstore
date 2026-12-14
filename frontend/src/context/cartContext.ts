import { createContext, useContext } from "react"
import type { Condition } from "@/types/product"

export type CartItem = {
  productId: number
  stockItemId: number
  artists: string[]
  albumTitle: string
  articleNumber: string
  coverImageUrl: string | null
  mediaCondition: Condition
  sleeveCondition: Condition
  price: number
  quantity: number
}

export type CartContextValue = {
  items: CartItem[]
  totalCount: number
  totalPrice: number
  addToCart: (item: Omit<CartItem, "quantity">, quantity?: number) => void
  removeFromCart: (stockItemId: number) => void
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
