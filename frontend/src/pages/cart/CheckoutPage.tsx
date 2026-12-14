import { useState } from "react"
import { cancelOrder, confirmOrder, createOrder, createReceipt } from "@/api/orderApi"
import { ApiError } from "@/api/client"
import { useCart } from "@/context/cartContext"
import { Button } from "@/components/ui/button"
import type { OrderDto, ReceiptDto } from "@/types/order"

export default function CheckoutPage() {
    const { items, clearCart } = useCart()
    const [order, setOrder] = useState<OrderDto | null>(null)
    const [receipt, setReceipt] = useState<ReceiptDto | null>(null)
    const [error, setError] = useState("")
    const [isWorking, setIsWorking] = useState(false)

    async function handleReserve() {
        setError("")
        setIsWorking(true)
        try {
            const lines = items.map((item) => ({
                productId: item.productId,
                stockItemId: item.stockItemId,
                quantity: item.quantity,
            }))
            setOrder(await createOrder({ lines }))
        } catch (err) {
            setError(err instanceof ApiError ? err.message : "Något gick fel")
        } finally {
            setIsWorking(false)
        }
    }

    async function handlePay() {
        if (!order) return
        setError("")
        setIsWorking(true)
        try {
            await confirmOrder(order.orderNumber)
            setReceipt(await createReceipt(order.orderNumber))
            clearCart()
        } catch (err) {
            setError(err instanceof ApiError ? err.message : "Något gick fel")
        } finally {
            setIsWorking(false)
        }
    }

    async function handleCancel() {
        if (!order) return
        setError("")
        setIsWorking(true)
        try {
            await cancelOrder(order.orderNumber)
            setOrder(null)
        } catch (err) {
            setError(err instanceof ApiError ? err.message : "Något gick fel")
        } finally {
            setIsWorking(false)
        }
    }

    if (receipt) {
        return (
            <div className="space-y-2">
                <h1 className="text-2xl font-bold">Tack för ditt köp!</h1>
                <p>Kvittonummer: {receipt.receiptNumber}</p>
                <p>Summa: {receipt.total} kr</p>
            </div>
        )
    }

    if (!order) {
        if (items.length === 0) return <p>Varukorgen är tom.</p>
        return (
            <div className="max-w-lg space-y-4">
                <h1 className="text-2xl font-bold">Kassa</h1>
                <p>Dina varor reserveras i 15 minuter medan du betalar.</p>
                <Button onClick={handleReserve} disabled={isWorking}>Reservera varor</Button>
                {error && <p className="text-red-600">{error}</p>}
            </div>
        )
    }

    return (
        <div className="max-w-lg space-y-4">
            <h1 className="text-2xl font-bold">Order {order.orderNumber}</h1>
            <ul className="space-y-1">
                {order.lines.map((line) => (
                    <li key={line.stockItemId}>
                        {line.productName} × {line.quantity} = {line.price * line.quantity} kr
                    </li>
                ))}
            </ul>
            <p className="font-bold">Summa: {order.total} kr</p>
            <div className="flex gap-2">
                <Button onClick={handlePay} disabled={isWorking}>Betala</Button>
                <Button variant="outline" onClick={handleCancel} disabled={isWorking}>Avbryt</Button>
            </div>
            {error && <p className="text-red-600">{error}</p>}
        </div>
    )
}