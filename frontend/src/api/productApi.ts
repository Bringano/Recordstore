import type {
    AlbumResponse,
    CreateAlbumRequest,
    CreateMusicProductRequest,
    MusicProductResponse,
    MusicStockResponse,
} from "@/types/product"
import { API_URLS, apiFetch } from "./client"

export function getMusicProduct(id: number) {
    return apiFetch<MusicProductResponse>(`${API_URLS.product}/api/music-products/${id}`)
}

export function getMusicStock(id: number) {
    return apiFetch<MusicStockResponse[]>(`${API_URLS.product}/api/music-products/${id}/stock`)
}

export function createMusicProduct(request: CreateMusicProductRequest) {
    return apiFetch<MusicProductResponse>(`${API_URLS.product}/api/music-products`, {
        method: "POST",
        body: JSON.stringify(request),
    })
}

export function createAlbum(request: CreateAlbumRequest) {
    return apiFetch<AlbumResponse>(`${API_URLS.product}/api/albums`, {
        method: "POST",
        body: JSON.stringify(request),
    })
}