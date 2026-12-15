import { useEffect, useRef } from "react"
import type { MouseEvent } from "react"
import type { ReceiptDto } from "@/types/order"
import { formatDate, formatPrice } from "@/pages/account/format"
import { labelClass, tagClass } from "@/pages/account/formStyles"

type Props = {
    receipt: ReceiptDto | null
    onClose: () => void
}

export default function ReceiptModal({ receipt, onClose }: Props) {
    const dialogRef = useRef<HTMLDialogElement>(null)

    useEffect(() => {
        if (receipt) {
            dialogRef.current?.showModal()
        } else {
            dialogRef.current?.close()
        }
    }, [receipt])

    function handleBackdropClick(event: MouseEvent<HTMLDialogElement>) {
        if (event.target === event.currentTarget) {
            onClose()
        }
    }

    return (
        <dialog
            ref={dialogRef}
            onClose={onClose}
            onClick={handleBackdropClick}
            aria-labelledby="receipt-title"
            className="m-auto w-full max-w-[560px] border-[1.5px] border-ink bg-paper p-0 text-ink backdrop:bg-ink/60"
        >
            {receipt && (
                <div className="p-8">
                    <div className="mb-6 flex items-center justify-between border-b-[1.5px] border-ink pb-4">
                        <h2 id="receipt-title" className="font-display text-3xl font-extrabold uppercase">Kvitto</h2>
                        <span className={tagClass}>{receipt.receiptNumber}</span>
                    </div>

                    <dl className="mb-6 grid grid-cols-[120px_1fr] gap-y-2 text-sm">
                        <dt className={labelClass}>Datum</dt>
                        <dd>{formatDate(receipt.issuedAt)}</dd>
                        <dt className={labelClass}>Order</dt>
                        <dd>{receipt.orderNumber}</dd>
                    </dl>

                    <table className="w-full text-sm">
                        <thead>
                            <tr className="border-y-[1.5px] border-ink text-left">
                                <th className={`${labelClass} py-2`}>Skiva</th>
                                <th className={`${labelClass} py-2 text-right`}>Antal</th>
                                <th className={`${labelClass} py-2 text-right`}>Styckpris</th>
                                <th className={`${labelClass} py-2 text-right`}>Summa</th>
                            </tr>
                        </thead>
                        <tbody>
                            {receipt.lines.map((line, index) => (
                                <tr key={index} className="border-b border-line">
                                    <td className="py-2 pr-4">{line.productName}</td>
                                    <td className="py-2 text-right">{line.quantity}</td>
                                    <td className="py-2 text-right">{formatPrice(line.unitPrice)}</td>
                                    <td className="py-2 text-right">{formatPrice(line.lineTotal)}</td>
                                </tr>
                            ))}
                            {receipt.shippingCost != null && (
                                <tr className="border-b border-line">
                                    <td className="py-2 pr-4">Frakt</td>
                                    <td className="py-2 text-right" />
                                    <td className="py-2 text-right" />
                                    <td className="py-2 text-right">{formatPrice(receipt.shippingCost)}</td>
                                </tr>
                            )}
                        </tbody>
                    </table>

                    <div className="mt-6 flex items-end justify-between">
                        <button
                            type="button"
                            onClick={onClose}
                            className="h-11 border-[1.5px] border-ink px-5 font-display font-bold uppercase hover:bg-ink hover:text-sand"
                        >
                            Stäng
                        </button>
                        <p className="font-display text-4xl font-extrabold text-orange">{formatPrice(receipt.total)}</p>
                    </div>
                </div>
            )}
        </dialog>
    )
}