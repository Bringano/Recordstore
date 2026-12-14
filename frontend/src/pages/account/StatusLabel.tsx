import type { OrderStatus } from "@/types/order"
import { tagClass } from "@/pages/account/formStyles"

const labels: Record<OrderStatus, { text: string; className: string }> = {
    CREATED: { text: "Reserverad", className: "bg-mustard" },
    CONFIRMED: { text: "Betald", className: "bg-ink text-sand" },
    COMPLETED: { text: "Betald", className: "bg-ink text-sand" },
    CANCELLED: { text: "Avbruten", className: "" },
}

export default function StatusLabel({ status }: { status: OrderStatus }) {
    const label = labels[status]

    return <span className={`${tagClass} ${label.className}`}>{label.text}</span>
}