export interface Product {
  id: number
  albumId: number
  albumTitle: string
  artists: string[]
  discogsReleaseId: number
  packaging: string | null
}

export interface Stock {
  stockItemId: number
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

async function request<T>(path: string, method: 'GET' | 'POST', token?: string, body?: object): Promise<T> {
  const headers = new Headers({ Accept: 'application/json' })
  if (token) headers.set('Authorization', 'Bearer ' + token)
  if (body) headers.set('Content-Type', 'application/json')

  let response: Response
  try {
    response = await fetch(path, { method, headers, body: body && JSON.stringify(body) })
  } catch {
    throw new ApiError(0, '')
  }

  const data = await response.json().catch(() => null)
  if (response.status === 500 && data === null) throw new ApiError(502, '')
  if (!response.ok || data === null) {
    const message = [data?.message, data?.detail, data?.error]
      .filter((value) => typeof value === 'string').join(' ')
    throw new ApiError(response.status, message)
  }
  return data as T
}

export function login(email: string, password: string) {
  return request<{ token: string }>('/api/auth/login', 'POST', undefined, { email, password })
}

const productsPath = '/api/music-products'

export function createProduct(releaseId: number, token: string) {
  // Field name from CreateMusicProductRequest in Product Service.
  return request<Product>(productsPath, 'POST', token, { discogsReleasId: releaseId })
}

export function getProduct(id: number, token: string) {
  return request<Product>(productsPath + '/' + id, 'GET', token)
}

export function getStock(id: number, token: string) {
  return request<Stock[]>(productsPath + '/' + id + '/stock', 'GET', token)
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
