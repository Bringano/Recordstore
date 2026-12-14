import { Link, useSearchParams } from "react-router"
import { formatPrice, outlineButton, tag } from "@/pages/cart/shared"
import { RecordCard } from "./RecordCard"
import { ShopFeedback } from "./ShopFeedback"
import { getCampaigns, getCatalog, type CampaignRecord } from "./shopApi"
import { eyebrow, recordGrid, shopHeading, shopWidth } from "./shopPresentation"
import { useShopData } from "./useShopData"

const campaignDate = new Intl.DateTimeFormat("sv-SE", { timeZone: "UTC", day: "numeric", month: "long", year: "numeric" })

function displayDate(isoDate: string) {
    return campaignDate.format(new Date(isoDate))
}

function offerLabel(offer: CampaignRecord) {
    if (offer.discountType === "FIXED_PRICE") return `Fast pris ${formatPrice(offer.discountValue)}`
    if (offer.discountValue <= 0) return undefined
    return offer.discountType === "PERCENTAGE" ? `−${offer.discountValue} %` : `−${formatPrice(offer.discountValue)}`
}

export default function CampaignsPage() {
    const [params] = useSearchParams()
    const { data, error, loading, retry } = useShopData(getCampaigns)
    const catalog = useShopData(getCatalog)
    const active = data ?? []
    const campaign = active.find(item => String(item.id) === params.get("kampanj")) ?? active[0]
    const byId = new Map(catalog.data?.map(record => [record.id, record]))
    const records = campaign?.products.flatMap(offer => {
        const record = byId.get(offer.productId)
        return record ? [{ record, offer }] : []
    }) ?? []

    return (
        <div className={`${shopWidth} py-9 sm:py-12`}>
            <nav aria-label="Brödsmulor" className={eyebrow}><Link to="/" className="hover:text-orange">Skivhugget</Link> / Kampanjer</nav>
            <h1 className={`${shopHeading} mt-5 mb-8`}>Kampanjer</h1>
            {loading && <ShopFeedback>Hämtar kampanjer…</ShopFeedback>}
            {error && <ShopFeedback retry={retry}>Kampanjer kan inte visas just nu.</ShopFeedback>}
            {data && !campaign && <ShopFeedback>Det finns inga pågående kampanjer just nu.</ShopFeedback>}
            {active.length > 1 && (
                <nav aria-label="Pågående kampanjer" className="mb-6 flex flex-wrap gap-2">
                    {active.map(item => (
                        <Link
                            key={item.id}
                            to={{ search: new URLSearchParams({ kampanj: String(item.id) }).toString() }}
                            aria-current={item.id === campaign?.id ? "page" : undefined}
                            className={`${outlineButton} ${item.id === campaign?.id ? "bg-ink text-sand" : ""}`}
                        >
                            {item.name}
                        </Link>
                    ))}
                </nav>
            )}
            {campaign && (
                <>
                    <section className="border-b-8 border-jul-green bg-jul-red px-6 py-8 text-sand sm:p-12">
                        <p className={`${tag} border-sand!`}>Pågår nu · {displayDate(campaign.startDate)} – {displayDate(campaign.endDate)}</p>
                        <h2 className="mt-5 break-words font-display text-5xl leading-none font-extrabold uppercase sm:text-7xl">{campaign.name}</h2>
                        <a href="#kampanjskivor" className="mt-6 inline-flex min-h-11 items-center bg-jul-green px-5 font-display font-bold uppercase text-sand underline-offset-4 hover:underline">
                            Se kampanjskivorna
                        </a>
                    </section>
                    <section id="kampanjskivor" aria-labelledby="campaign-records-heading" className="mt-9">
                        <h2 id="campaign-records-heading" className={`${shopHeading} mb-6`}>I kampanjen</h2>
                        {catalog.loading && <ShopFeedback>Hämtar kampanjskivor…</ShopFeedback>}
                        {catalog.error && <ShopFeedback retry={catalog.retry}>Kampanjskivorna kunde inte hämtas.</ShopFeedback>}
                        {catalog.data && records.length === 0 && <ShopFeedback>Inga skivor visas för den här kampanjen just nu.</ShopFeedback>}
                        {records.length > 0 && (
                            <ul className={recordGrid}>
                                {records.map(({ record, offer }) => (
                                    <li key={record.id}><RecordCard record={record} campaignId={campaign.id} offer={offerLabel(offer)} /></li>
                                ))}
                            </ul>
                        )}
                    </section>
                </>
            )}
        </div>
    )
}
