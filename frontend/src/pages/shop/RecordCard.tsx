import { useState } from "react"
import { Link } from "react-router"
import { artistNames, formatPrice, tag } from "@/pages/cart/shared"
import type { ShopRecord } from "./shopApi"
import { hasDiscount, stockPrice } from "./stockPrice"
import { useRecordPrice } from "./useShopData"

export function RecordCover({ record, eager = false }: { record: ShopRecord; eager?: boolean }) {
    const [failedUrl, setFailedUrl] = useState<string | null>(null)
    const url = record.coverImageUrl

    return (
        <div className="aspect-square w-full overflow-hidden border border-line bg-sand-dark">
            {url && failedUrl !== url ? (
                <img
                    src={url}
                    alt={`Omslag till ${record.albumTitle}`}
                    width={520}
                    height={520}
                    loading={eager ? "eager" : "lazy"}
                    className="size-full object-cover"
                    onError={() => setFailedUrl(url)}
                />
            ) : (
                <div role="img" aria-label="Omslag saknas" className="grid size-full place-items-center bg-sand-dark">
                    <div aria-hidden="true" className="grid size-2/3 place-items-center rounded-full bg-ink">
                        <span className="grid size-1/3 place-items-center rounded-full bg-terracotta">
                            <span className="size-1/5 rounded-full bg-ink" />
                        </span>
                    </div>
                </div>
            )}
        </div>
    )
}

export function RecordSleeve({ record }: { record: ShopRecord }) {
    return (
        <div className="relative isolate pr-[18%]">
            <div aria-hidden="true" className="absolute inset-y-[3%] right-0 -z-10 aspect-square rounded-full bg-ink" />
            <RecordCover record={record} eager />
        </div>
    )
}

export function RecordCard({ record, campaignId, offer }: {
    record: ShopRecord
    campaignId?: number
    offer?: string
}) {
    const price = useRecordPrice(record.id, campaignId)
    const discounted = price ? hasDiscount(price) : false
    const campaignPrice = campaignId !== undefined && price?.campaignId === campaignId && discounted

    return (
        <Link to={`/skivor/${record.id}`} className="group block min-w-0 outline-offset-4 focus-visible:outline-2 focus-visible:outline-ink">
            <div className="relative">
                <RecordCover record={record} />
                {offer && campaignPrice && <span className="absolute top-2 left-2 bg-jul-red px-2 py-1 font-display text-sm font-bold uppercase text-sand">{offer}</span>}
            </div>
            <p className="mt-2 font-display text-[19px] font-bold leading-tight uppercase group-hover:text-orange">
                {artistNames(record.artists)}
            </p>
            <p className="break-words">{record.albumTitle}</p>
            <div className="mt-2 flex flex-wrap items-center gap-x-3 gap-y-1">
                <span className={tag}>{record.articleNumber}</span>
                {price === null && <span className="text-sm text-orange">Slutsåld</span>}
                {price && (
                    <span className="flex flex-wrap gap-x-2 text-sm">
                        {discounted && <span className="text-ink/75"><span className="sr-only">Ordinarie pris </span><del>{formatPrice(price.price)}</del></span>}
                        <span className={`font-bold ${discounted ? "text-jul-red" : "text-orange"}`}>{campaignPrice ? "kampanj från" : "från"} {formatPrice(stockPrice(price))}</span>
                    </span>
                )}
            </div>
        </Link>
    )
}
