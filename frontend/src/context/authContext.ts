import { createContext, useContext } from "react"

type TokenPayload = {
  sub: string
  role: string
  exp: number
}

export type AuthUser = {
  id: number
  role: string
}

export type AuthContextValue = {
  token: string | null
  user: AuthUser | null
  isAuthenticated: boolean
  isAdmin: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider")
  }
  return context
}

export function decodeToken(token: string): TokenPayload | null {
  try {
    const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")
    return JSON.parse(atob(payload)) as TokenPayload
  } catch {
    return null
  }
}