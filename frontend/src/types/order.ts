import type { Condition } from "./product"

export type OrderStatus = "CREATED" | "CONFIRMED" | "CANCELLED" | "COMPLETED"

export type OrderLineRequest = {
  productId: number
  stockItemId: number
  quantity: number
}

export type CreateOrderRequest = {
  lines: OrderLineRequest[]
}

export type OrderLineDto = {
  productId: number
  stockItemId: number
  reservationId: number
  reservationExpiresAt: string
  productName: string
  articleNumber: string | null
  albumTitle: string | null
  artists: string[]
  coverImageUrl: string | null
  mediaCondition: Condition | null
  sleeveCondition: Condition | null
  quantity: number
  price: number
}

export type OrderDto = {
  id: number
  orderNumber: string
  userId: number
  createdAt: string
  status: OrderStatus
  lines: OrderLineDto[]
  subtotal?: number
  shippingCost?: number
  total: number
}

export type ReceiptLineDto = {
  productName: string
  quantity: number
  unitPrice: number
  lineTotal: number
}

export type ReceiptDto = {
  id: number
  receiptNumber: string
  orderNumber: string
  issuedAt: string
  userId: number
  lines: ReceiptLineDto[]
  shippingCost?: number
  total: number
}

export type ErrorResponse = {
  timestamp: string
  status: number
  error: string
  message: string
}