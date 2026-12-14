import { useEffect, useState } from "react"
import { getMyReceipts } from "@/api/orderApi"
import type { ReceiptDto } from "@/types/order"
import ReceiptModal from "@/pages/account/ReceiptModal"
import { formatDate, formatPrice } from "@/pages/account/format"
import { tagClass } from "@/pages/account/formStyles"

export default function ReceiptList() {
    const [receipts, setReceipts] = useState<ReceiptDto[] | null>(null)
    const [selected, setSelected] = useState<ReceiptDto | null>(null)
    const [error, setError] = useState("")

    useEffect(() => {
        getMyReceipts()
            .then((data) => setReceipts([...data].sort((a, b) => b.issuedAt.localeCompare(a.issuedAt))))
            .catch(() => setError("Kunde inte hämta dina kvitton."))
    }, [])

    return (
        <section className="mt-16">
            <h2 className="mb-6 font-display text-5xl font-extrabold uppercase leading-none text-outline">
                Mina kvitton
            </h2>

            {error && <p role="alert">{error}</p>}
            {!error && !receipts && <p>Laddar...</p>}
            {receipts && receipts.length === 0 && <p>Inga kvitton än. De dyker upp här när du har betalat.</p>}

            {receipts && receipts.length > 0 && (
                <ul className="grid grid-cols-3 gap-6">
                    {receipts.map((receipt) => (
                        <li key={receipt.receiptNumber}>
                            <button
                                type="button"
                                onClick={() => setSelected(receipt)}
                                className="w-full border-[1.5px] border-ink bg-paper p-6 text-left transition-colors hover:bg-sand-dark focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-orange"
                            >
                                <span className="mb-4 flex items-center justify-between border-b-[1.5px] border-ink pb-3">
                                    <span className="font-display text-2xl font-extrabold uppercase">Kvitto</span>
                                    <span className={tagClass}>{receipt.receiptNumber}</span>
                                </span>
                                <span className="flex justify-between text-sm">
                                    <span>{formatDate(receipt.issuedAt)}</span>
                                    <span>Order {receipt.orderNumber}</span>
                                </span>
                                <span className="mt-2 block text-right font-display text-4xl font-extrabold text-orange">
                                    {formatPrice(receipt.total)}
                                </span>
                            </button>
                        </li>
                    ))}
                </ul>
            )}

            <ReceiptModal receipt={selected} onClose={() => setSelected(null)} />
        </section>
    )
}