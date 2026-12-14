import type { CreateOrderRequest, OrderDto, ReceiptDto } from "@/types/order"
import { API_URLS, apiFetch } from "./client"

export function createOrder(request: CreateOrderRequest) {
    return apiFetch<OrderDto>(`${API_URLS.order}/api/orders`, {
        method: "POST",
        body: JSON.stringify(request),
    })
}

export function confirmOrder(orderNumber: string) {
    return apiFetch<OrderDto>(`${API_URLS.order}/api/orders/${orderNumber}/confirm`, {
        method: "POST",
    })
}

export function cancelOrder(orderNumber: string) {
    return apiFetch<OrderDto>(`${API_URLS.order}/api/orders/${orderNumber}/cancel`, {
        method: "POST",
    })
}

export function getMyOrders() {
    return apiFetch<OrderDto[]>(`${API_URLS.order}/api/orders/my`)
}

export function getOrder(orderNumber: string) {
    return apiFetch<OrderDto>(`${API_URLS.order}/api/orders/${orderNumber}`)
}

export function getAllOrders() {
    return apiFetch<OrderDto[]>(`${API_URLS.order}/api/orders`)
}

export function createReceipt(orderNumber: string) {
    return apiFetch<ReceiptDto>(`${API_URLS.order}/api/receipts/${orderNumber}`, {
        method: "POST",
    })
}

export function getMyReceipts() {
    return apiFetch<ReceiptDto[]>(`${API_URLS.order}/api/receipts/my`)
}

export function getReceipt(orderNumber: string) {
    return apiFetch<ReceiptDto>(`${API_URLS.order}/api/receipts/${orderNumber}`)
}