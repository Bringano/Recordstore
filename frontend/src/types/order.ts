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
  total: number
}

export type ErrorResponse = {
  timestamp: string
  status: number
  error: string
  message: string
}