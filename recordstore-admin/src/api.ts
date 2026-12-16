export interface Product {
  id: number
  articleNumber: string
  albumId: number
  albumTitle: string
  artists: string[]
  discogsReleaseId: number | null
  packaging: string | null
  packagingProperty: string | null
  pressing: string | null
  releaseYear: number | null
  coverImageUrl: string | null
  discogsMasterId: number | null
  albumInfo: string | null
  departments: string[]
  genres: string[]
  recordLabels: string[]
  tracklist: { position: string; title: string; duration: string | null; type: string | null }[]
}

export interface Stock {
  stockItemId: number
  itemType?: StockInput['itemType']
  mediaCondition: string | null
  sleeveCondition: string | null
  price: number
  quantity: number
  reservedQuantity: number
  availableQuantity: number
}

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message)
  }
}

async function fetchApi(path: string, method: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE', token?: string, body?: object, signal?: AbortSignal): Promise<Response> {
  const headers = new Headers({ Accept: 'application/json' })
  if (token) headers.set('Authorization', 'Bearer ' + token)
  if (body) headers.set('Content-Type', 'application/json')

  let response: Response
  try {
    response = await fetch(path, { method, headers, body: body && JSON.stringify(body), signal })
  } catch {
    throw new ApiError(0, '')
  }
  if (response.ok) return response

  const data = await response.json().catch(() => null)
  const message = [data?.message, data?.detail, data?.error]
    .filter((value) => typeof value === 'string').join(' ')
  throw new ApiError(response.status === 500 && data === null ? 502 : response.status, message)
}

async function request<T>(path: string, method: 'GET' | 'POST' | 'PUT', token?: string, body?: object, signal?: AbortSignal): Promise<T> {
  const response = await fetchApi(path, method, token, body, signal)
  const data = await response.json().catch(() => null)
  if (data === null) throw new ApiError(response.status, '')
  return data as T
}

export function login(email: string, password: string) {
  return request<{ token: string }>('/api/auth/login', 'POST', undefined, { email, password })
}

const productsPath = '/api/music-products'

const releasesPath = '/api/discogs/releases'

export interface ReleaseSummary {
  id: number
  title: string
  year: number | null
  country: string | null
  thumb: string | null
  format: string[] | null
  label: string[] | null
  catno: string | null
}

export interface Release {
  id: number
  title: string
  year: number | null
  artists: { name: string }[] | null
  formats: { name: string | null; descriptions: string[] | null }[] | null
  images: { type: string; uri: string }[] | null
}

export interface ReleaseQuery {
  artist: string
  album: string
  format: string
  country: string
  year: string
}

export interface ReleaseSearch {
  results: ReleaseSummary[]
  pagination: { page: number; pages: number }
}

export function searchReleases(query: ReleaseQuery, page: number, token: string) {
  const params = new URLSearchParams({ page: String(page) })
  if (query.artist.trim()) params.set('artist', query.artist.trim())
  if (query.album.trim()) params.set('album', query.album.trim())
  if (query.format) params.set('format', query.format)
  if (query.country.trim()) params.set('country', query.country.trim())
  if (query.year) params.set('year', query.year)
  return request<ReleaseSearch>(releasesPath + '?' + params, 'GET', token)
}

export function getRelease(id: number, token: string) {
  return request<Release>(releasesPath + '/' + id, 'GET', token)
}

export function getProducts(token: string, signal?: AbortSignal) {
  return request<Product[]>(productsPath, 'GET', token, undefined, signal)
}

export type DiscountType = 'PERCENTAGE' | 'FIXED_AMOUNT' | 'FIXED_PRICE'
export type DefaultDiscountType = Exclude<DiscountType, 'FIXED_PRICE'>

interface CampaignDates {
  name: string
  startDate: string
  endDate: string
}

export interface CampaignInput extends CampaignDates {
  products: CampaignProduct[]
}

export interface CampaignProduct {
  productId: number
  discountType: DiscountType
  discountValue: number
}

export interface CampaignUpdate extends CampaignDates {
  defaultDiscountType: DefaultDiscountType | null
  defaultDiscountValue: number | null
}

export interface Campaign extends CampaignInput, CampaignUpdate {
  id: number
}

const campaignsPath = '/api/campaigns'

export function getActiveCampaigns(token: string, signal?: AbortSignal) {
  return request<Campaign[]>(campaignsPath, 'GET', token, undefined, signal)
}

export function getAllCampaigns(token: string, signal: AbortSignal) {
  return request<Campaign[]>(`${campaignsPath}/all`, 'GET', token, undefined, signal)
}

export function getCampaign(id: number, token: string, signal: AbortSignal) {
  return request<Campaign>(`${campaignsPath}/${id}`, 'GET', token, undefined, signal)
}

export async function createCampaign(campaign: CampaignInput, token: string) {
  const created = await request<{ id: number }>(campaignsPath, 'POST', token, campaign)
  if (!Number.isSafeInteger(created.id) || created.id < 1) throw new Error('Product Service did not return a campaign ID')
  return created
}

export async function addCampaignProducts(id: number, products: CampaignInput['products'], token: string) {
  const updated = await request<Campaign>(`${campaignsPath}/${id}/products`, 'POST', token, { products })
  if (updated.id !== id) throw new Error('Product Service returned a different campaign ID')
  return updated
}

export async function removeCampaignProduct(campaignId: number, productId: number, token: string): Promise<void> {
  await fetchApi(`${campaignsPath}/${campaignId}/products/${productId}`, 'DELETE', token)
}

export async function updateCampaignProduct(campaignId: number, productId: number, discount: Omit<CampaignProduct, 'productId'>, token: string) {
  const updated = await request<CampaignProduct>(`${campaignsPath}/${campaignId}/products/${productId}`, 'PUT', token, discount)
  if (updated.productId !== productId) throw new Error('Product Service returned a different product ID')
  return updated
}

export async function updateCampaign(id: number, campaign: CampaignUpdate, token: string) {
  const updated = await request<Campaign>(`${campaignsPath}/${id}`, 'PUT', token, campaign)
  if (updated.id !== id) throw new Error('Product Service returned a different campaign ID')
  return updated
}

export async function findProductByRelease(id: number, token: string) {
  const products = await getProducts(token)
  return products.find(product => product.discogsReleaseId === id) ?? null
}

export interface ProductInput {
  discogsReleaseId: number
  albumId: number | null
  packaging: string | null
  packagingProperty: string | null
  pressing: string | null
}

export function createProduct(product: ProductInput, token: string) {
  return request<Product>(productsPath, 'POST', token, product)
}

export interface ManualProductInput {
  albumId: number | null
  albumTitle: string | null
  albumInfo: string | null
  artists: string[]
  departments: string[]
  genres: string[]
  releaseYear: number | null
  media: string
  packaging: string | null
  packagingProperty: string | null
  pressing: string | null
  coverImageUrl: string | null
  recordLabels: string[]
  tracklist: { position: string | null; title: string; duration: string | null; type: string }[]
}

export async function createManualProduct(product: ManualProductInput, token: string) {
  const created = await request<Product>(`${productsPath}/manual`, 'POST', token, product)
  if (!Number.isSafeInteger(created.id) || created.id < 1) throw new Error('Product Service did not return a product ID')
  return created
}

export async function updateAlbumInfo(id: number, info: string, token: string): Promise<void> {
  await fetchApi('/api/albums/' + id, 'PATCH', token, { info })
}

export interface StockInput {
  itemType: 'NEW' | 'SECOND_HAND'
  quantity: number
  mediaCondition: string | null
  sleeveCondition: string | null
  price: number
}

export async function registerMusicStock(id: number, stock: StockInput, token: string): Promise<void> {
  await fetchApi(productsPath + '/' + id + '/stock', 'POST', token, stock)
}

export function getProduct(id: number, token: string) {
  return request<Product>(productsPath + '/' + id, 'GET', token)
}

export function getStock(id: number, token: string, signal?: AbortSignal) {
  return request<Stock[]>(productsPath + '/' + id + '/stock', 'GET', token, undefined, signal)
}

export function describeError(error: unknown, action: 'login' | 'import' | 'product' | 'stock') {
  if (!(error instanceof ApiError)) return 'Något gick fel. Försök igen.'
  const { status, message } = error
  if (action === 'login' && [400, 401, 403].includes(status)) return 'Kontrollera e-postadressen och lösenordet.'
  if (status === 401) return 'Sessionen har gått ut. Logga in igen.'
  if (status === 403) return 'Du behöver administratörsbehörighet för att göra detta.'
  if (status === 0 || [502, 503, 504].includes(status)) {
    return action === 'login' ? 'User Service svarar inte. Försök igen senare.' : 'Product Service svarar inte. Försök igen senare.'
  }
  if (action === 'login') return 'Inloggningen misslyckades. Försök igen.'
  if (action === 'import') {
    if (status === 409 || /already exists|duplicate/i.test(message)) return 'Den här utgåvan finns redan i katalogen.'
    if (status === 429) return 'För många anrop. Vänta en stund och försök igen.'
    if (status >= 500) return 'Utgåvan kunde inte registreras. Den kan redan finnas eller inte gå att hämta från Discogs.'
    return 'Utgåvan kunde inte hämtas från Discogs. Kontrollera release-ID:t och försök igen.'
  }
  if (action === 'product') {
    if (status === 404 || /not found/i.test(message)) return 'Produkten hittades inte. Kontrollera produkt-ID:t.'
    return 'Produktinformationen kunde inte hämtas. Kontrollera produkt-ID:t och försök igen.'
  }
  return 'Lagersaldot kunde inte hämtas. Försök igen.'
}
