import { useState } from "react"
import { Link } from "react-router"
import { artistNames, formatPrice, tag } from "@/pages/cart/shared"
import type { ShopRecord } from "./shopApi"
import { hasDiscount, stockPrice } from "./stockPrice"
import { useRecordPrice } from "./useShopData"

export function RecordCover({ record, eager = false, className = "aspect-square w-full border border-line" }: {
    record: ShopRecord
    eager?: boolean
    className?: string
}) {
    const [failedUrl, setFailedUrl] = useState<string | null>(null)
    const url = record.coverImageUrl

    return (
        <div className={`${className} overflow-hidden bg-sand-dark`}>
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

// Alla format ritas i en ruta med samma proportioner, så att omslaget/fodralet
// alltid är lika högt (78 % av bredden). Måtten följer riktiga fodral:
// CD-fodral 142×125 mm med skiva 120 mm, kassettfodral 70×110 mm med kassett 63×100 mm.
const sleeveBox = "relative isolate aspect-[100/78] w-full"

function Vinyl({ record }: { record: ShopRecord }) {
    return (
        <div className={sleeveBox}>
            <div aria-hidden="true" className="absolute top-[3%] right-0 -z-10 aspect-square w-[73.3%] rounded-full bg-ink" />
            <div className="absolute inset-y-0 left-0 w-[78%]">
                <RecordCover record={record} eager className="aspect-square w-full" />
            </div>
        </div>
    )
}

function CdCase({ record }: { record: ShopRecord }) {
    return (
        <div className={sleeveBox}>
            <div
                aria-hidden="true"
                className="absolute top-1/2 right-0 -z-10 aspect-square w-[74.9%] -translate-y-1/2 rounded-full border-[1.5px] border-ink bg-line [mask-image:radial-gradient(circle,transparent_7%,black_7.5%)]"
            >
                <div className="absolute inset-[8%] rounded-full border border-dashed border-ink/40" />
                <div className="absolute inset-[34%] rounded-full border-[1.5px] border-ink bg-paper" />
            </div>
            <div className="absolute inset-y-0 left-0 flex w-[88.6%] border border-ink/25">
                <div aria-hidden="true" className="flex w-[7%] shrink-0 justify-center border-r border-ink/20 bg-paper/35">
                    <div className="h-full w-2/5 border-x border-ink/25" />
                </div>
                <RecordCover record={record} eager className="h-full flex-1" />
                <span aria-hidden="true" className="absolute top-[8%] right-[1.5%] h-[7%] w-[2.5%] border border-ink/50 bg-paper/70" />
                <span aria-hidden="true" className="absolute right-[1.5%] bottom-[8%] h-[7%] w-[2.5%] border border-ink/50 bg-paper/70" />
            </div>
        </div>
    )
}

function CassetteCase({ record }: { record: ShopRecord }) {
    return (
        <div className={sleeveBox}>
            <div
                aria-hidden="true"
                className="absolute top-1/2 left-[29.6%] -z-10 aspect-[63/100] w-[44.7%] -translate-y-1/2 border-[1.5px] border-ink bg-ink"
            >
                <div className="absolute inset-[7%] border border-line/40" />
                <div className="absolute top-1/2 left-1/2 flex h-[44%] w-[40%] -translate-x-1/2 -translate-y-1/2 flex-col items-center justify-around border-[1.5px] border-ink bg-line/30">
                    <span className="aspect-square w-3/5 rounded-full border-[1.5px] border-ink bg-sand-dark" />
                    <span className="aspect-square w-3/5 rounded-full border-[1.5px] border-ink bg-sand-dark" />
                </div>
            </div>
            <div className="absolute inset-y-0 left-0 w-[49.6%]">
                <RecordCover record={record} eager className="size-full" />
            </div>
        </div>
    )
}

export function RecordSleeve({ record }: { record: ShopRecord }) {
    if (record.media === "CD") return <CdCase record={record} />
    if (record.media === "CASSETTE") return <CassetteCase record={record} />
    return <Vinyl record={record} />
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
