import { useEffect, useState } from "react"
import type { ReactNode } from "react"
import { CartContext } from "./cartContext"
import type { CartItem } from "./cartContext"

function readStoredCart(): CartItem[] {
  try {
    return JSON.parse(localStorage.getItem("cart") ?? "[]")
  } catch {
    return []
  }
}

export function CartProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<CartItem[]>(readStoredCart)

  useEffect(() => {
    localStorage.setItem("cart", JSON.stringify(items))
  }, [items])

  function addItem(newItem: CartItem) {
    setItems((current) => {
      const existing = current.find((item) => item.stockItemId === newItem.stockItemId)
      if (existing) {
        return current.map((item) =>
          item.stockItemId === newItem.stockItemId
            ? { ...item, quantity: item.quantity + newItem.quantity }
            : item
        )
      }
      return [...current, newItem]
    })
  }

  function removeItem(stockItemId: number) {
    setItems((current) => current.filter((item) => item.stockItemId !== stockItemId))
  }

  function clearCart() {
    setItems([])
  }

  const totalCount = items.reduce((sum, item) => sum + item.quantity, 0)
  const totalPrice = items.reduce((sum, item) => sum + item.price * item.quantity, 0)

  return (
    <CartContext value={{ items, totalCount, totalPrice, addItem, removeItem, clearCart }}>
      {children}
    </CartContext>
  )
}