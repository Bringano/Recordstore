import { useEffect, useState } from "react"
import { getMyOrders } from "@/api/orderApi"
import type { OrderDto } from "@/types/order"
import StatusLabel from "@/pages/account/StatusLabel"
import { formatDate, formatPrice } from "@/pages/account/format"
import { labelClass, tagClass } from "@/pages/account/formStyles"

export default function OrderTable() {
    const [orders, setOrders] = useState<OrderDto[] | null>(null)
    const [error, setError] = useState("")

    useEffect(() => {
        getMyOrders()
            .then((data) => setOrders([...data].sort((a, b) => b.createdAt.localeCompare(a.createdAt))))
            .catch(() => setError("Kunde inte hämta dina ordrar."))
    }, [])

    return (
        <section className="mt-16">
            <h2 className="mb-6 font-display text-5xl font-extrabold uppercase leading-none text-outline">
                Mina ordrar
            </h2>

            {error && <p role="alert">{error}</p>}
            {!error && !orders && <p>Laddar...</p>}
            {orders && orders.length === 0 && <p>Inga ordrar än. Skivorna väntar.</p>}

            {orders && orders.length > 0 && (
                <table className="w-full">
                    <thead>
                        <tr className="border-y-[1.5px] border-ink text-left">
                            <th className={`${labelClass} py-3`}>Ordernummer</th>
                            <th className={`${labelClass} py-3`}>Datum</th>
                            <th className={`${labelClass} py-3`}>Status</th>
                            <th className={`${labelClass} py-3 text-right`}>Summa</th>
                        </tr>
                    </thead>
                    <tbody>
                        {orders.map((order) => (
                            <tr key={order.orderNumber} className="border-b border-line">
                                <td className="py-3">
                                    <span className={tagClass}>{order.orderNumber}</span>
                                </td>
                                <td className="py-3">{formatDate(order.createdAt)}</td>
                                <td className="py-3">
                                    <StatusLabel status={order.status} />
                                </td>
                                <td className="py-3 text-right">{formatPrice(order.total)}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            )}
        </section>
    )
}