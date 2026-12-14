import { useState } from "react"
import { Link } from "react-router"
import { useCart } from "@/context/cartContext"
import { formatPrice, primaryButton, tag, textLink } from "@/pages/cart/shared"
import type { ShopRecord, ShopStock } from "./shopApi"
import { conditionLabels, eyebrow, shopHeading } from "./shopPresentation"
import { hasDiscount, stockPrice } from "./stockPrice"

export function RecordStock({ record, stock }: { record: ShopRecord; stock: ShopStock[] }) {
    const { items, addToCart, removeFromCart } = useCart()
    const [added, setAdded] = useState<{ stockItemId: number; quantity: number } | null>(null)
    const available = stock.filter(row => row.availableQuantity > 0).sort((a, b) => stockPrice(a) - stockPrice(b))

    if (!available.length) {
        return (
            <section className="flex flex-wrap items-center gap-6 border-y-[1.5px] border-ink py-8">
                <span aria-hidden="true" className="font-display text-outline text-8xl leading-none font-extrabold">0</span>
                <div>
                    <h2 className="font-display text-4xl font-extrabold uppercase">Slutsåld</h2>
                    <p className="mt-1">Alla exemplar är slut.</p>
                    <Link to="/skivor" className={`${primaryButton} mt-4 w-fit`}>Bläddra vidare</Link>
                </div>
            </section>
        )
    }

    return (
        <section aria-labelledby="record-stock-heading">
            <h2 id="record-stock-heading" className={`${shopHeading} mb-5`}>I lager</h2>
            <div className="border-y-[1.5px] border-ink">
                <table role="table" className="block w-full text-left md:table">
                    <thead className={`${eyebrow} sr-only md:not-sr-only md:table-header-group`}>
                        <tr className="border-b-[1.5px] border-ink">
                            <th scope="col" className="py-2 pr-4">Skick, skiva</th>
                            <th scope="col" className="py-2 pr-4">Skick, omslag</th>
                            <th scope="col" className="py-2 pr-4">Pris</th>
                            <th scope="col" className="py-2 pr-4">Kvar</th>
                            <th scope="col"><span className="sr-only">Köp</span></th>
                        </tr>
                    </thead>
                    <tbody role="rowgroup" className="block md:table-row-group">
                        {available.map(row => {
                            const existing = items.find(item => item.stockItemId === row.stockItemId)
                            const inCart = existing?.quantity ?? 0
                            const atLimit = inCart >= row.availableQuantity
                            const price = stockPrice(row)
                            const discounted = hasDiscount(row)
                            return (
                                <tr role="row" key={row.stockItemId} className="grid grid-cols-2 gap-3 border-b border-line py-3 last:border-b-0 min-[460px]:grid-cols-4 md:table-row md:py-0">
                                    {[row.mediaCondition, row.sleeveCondition].map((condition, index) => (
                                        <td role="cell" key={index} className="md:py-3 md:pr-4">
                                            <span aria-hidden="true" className={`${eyebrow} mb-1 block md:hidden`}>{index === 0 ? "Skick, skiva" : "Skick, omslag"}</span>
                                            <span className={`${tag} ${condition === "NEW" || condition === "MINT" ? "bg-mustard" : ""}`}>
                                                {conditionLabels[condition] ?? "Ej angivet"}
                                            </span>
                                        </td>
                                    ))}
                                    <td role="cell" className="md:pr-4">
                                        <span aria-hidden="true" className={`${eyebrow} mb-1 block md:hidden`}>Pris</span>
                                        <span className="flex flex-wrap gap-x-2">
                                            {discounted && <span className="whitespace-nowrap text-ink/75"><span className="sr-only">Ordinarie pris </span><del>{formatPrice(row.price)}</del></span>}
                                            <span className={`font-bold whitespace-nowrap ${discounted ? "text-jul-red" : "text-orange"}`}>
                                                {discounted && <span className="sr-only">Kampanjpris </span>}
                                                {formatPrice(price)}
                                            </span>
                                        </span>
                                    </td>
                                    <td role="cell" className="whitespace-nowrap md:pr-4">
                                        <span aria-hidden="true" className={`${eyebrow} mb-1 block md:hidden`}>Kvar</span>
                                        {row.availableQuantity} st{row.availableQuantity === 1 && ", sista"}
                                    </td>
                                    <td role="cell" className="col-span-full md:py-2 md:text-right">
                                        <button
                                            type="button"
                                            className={`${primaryButton} w-full whitespace-nowrap md:ml-auto md:w-fit`}
                                            disabled={atLimit}
                                            onClick={() => {
                                                const priceChanged = existing && existing.price !== price
                                                if (priceChanged) removeFromCart(row.stockItemId)
                                                addToCart({
                                                    stockItemId: row.stockItemId,
                                                    productId: record.id,
                                                    artists: record.artists,
                                                    albumTitle: record.albumTitle,
                                                    articleNumber: record.articleNumber,
                                                    coverImageUrl: record.coverImageUrl,
                                                    mediaCondition: row.mediaCondition,
                                                    sleeveCondition: row.sleeveCondition,
                                                    price,
                                                }, priceChanged ? inCart + 1 : 1)
                                                setAdded({ stockItemId: row.stockItemId, quantity: inCart + 1 })
                                            }}
                                        >
                                            {atLimit ? "Maxantal i varukorgen" : "Lägg i varukorgen"}
                                        </button>
                                    </td>
                                </tr>
                            )
                        })}
                    </tbody>
                </table>
            </div>
            <p className={`${eyebrow} mt-3`}>Skalan: {Object.values(conditionLabels).join(" · ")}</p>
            <div role="status" aria-live="polite">
                {added && <p key={`${added.stockItemId}-${added.quantity}`} className="mt-4">
                    Ett exemplar lades i varukorgen. <Link className={textLink} to="/varukorg">Visa varukorgen</Link>
                </p>}
            </div>
        </section>
    )
}
