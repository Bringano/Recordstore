export const API_URLS = {
  user: import.meta.env.VITE_USER_API_URL,
  order: import.meta.env.VITE_ORDER_API_URL,
  product: import.meta.env.VITE_PRODUCT_API_URL,
}

export class ApiError extends Error {
  status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

function readErrorMessage(text: string): string {
  try {
    return JSON.parse(text).message ?? text
  } catch {
    return text
  }
}

export async function apiFetch<T>(url: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem("token")

  const headers = new Headers(options.headers)
  headers.set("Content-Type", "application/json")
  if (token) {
    headers.set("Authorization", `Bearer ${token}`)
  }

  const response = await fetch(url, { ...options, headers })

  if (response.status === 401 && token) {
    localStorage.removeItem("token")
    window.location.href = "/logga-in"
  }

  if (!response.ok) {
    const text = await response.text()
    throw new ApiError(response.status, readErrorMessage(text) || response.statusText)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}