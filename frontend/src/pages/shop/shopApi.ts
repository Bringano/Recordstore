import { API_URLS, apiFetch } from "@/api/client"
import { getMusicProduct, getMusicStock } from "@/api/productApi"
import type { MusicProductResponse, MusicStockResponse, PackagingProperty } from "@/types/product"

export type Track = {
    position: string | null
    title: string
    duration: string | null
    type: string | null
}

export type ShopRecord = Omit<MusicProductResponse, "packaging"> & {
    articleNumber: string
    albumInfo: string | null
    departments: string[]
    genres: string[]
    releaseYear: number | null
    media?: string | null
    coverImageUrl: string | null
    packaging: MusicProductResponse["packaging"] | null
    packagingProperty: PackagingProperty | null
    pressing: string | null
    recordLabels: string[]
    tracklist: Track[]
}

export type ShopStock = MusicStockResponse & {
    effectivePrice?: number
    campaignId?: number | null
}

export type CampaignRecord = {
    productId: number
    discountType: "PERCENTAGE" | "FIXED_AMOUNT" | "FIXED_PRICE"
    discountValue: number
}

export type Campaign = {
    id: number
    name: string
    startDate: string
    endDate: string
    products: CampaignRecord[]
}

export function getCatalog(signal: AbortSignal) {
    return apiFetch<ShopRecord[]>(`${API_URLS.product}/api/music-products`, { signal })
}

export function getShopRecord(id: number) {
    return getMusicProduct(id) as Promise<ShopRecord>
}

export function getShopStock(id: number) {
    return getMusicStock(id) as Promise<ShopStock[]>
}

export function getCampaigns(signal: AbortSignal) {
    return apiFetch<Campaign[]>(`${API_URLS.product}/api/campaigns`, { signal })
}
