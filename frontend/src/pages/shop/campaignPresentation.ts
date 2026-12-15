import { formatPrice } from "@/pages/cart/shared"
import type { Campaign, CampaignRecord, ShopRecord } from "./shopApi"

export function offerLabel(offer: CampaignRecord) {
    if (offer.discountType === "FIXED_PRICE") return `Fast pris ${formatPrice(offer.discountValue)}`
    if (offer.discountValue <= 0) return undefined
    return offer.discountType === "PERCENTAGE" ? `−${offer.discountValue} %` : `−${formatPrice(offer.discountValue)}`
}

export function recordsInCampaign(campaign: Campaign, catalog: ReadonlyMap<number, ShopRecord>) {
    return campaign.products.flatMap(offer => {
        const record = catalog.get(offer.productId)
        return record ? [{ record, offer }] : []
    })
}
