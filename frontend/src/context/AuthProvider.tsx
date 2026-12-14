import { useState, type ReactNode } from "react"
import { login as loginRequest } from "@/api/userApi"
import { AuthContext, decodeToken } from "./authContext"

function readStoredToken(): string | null {
  const token = localStorage.getItem("token")
  if (!token) {
    return null
  }

  const payload = decodeToken(token)
  if (!payload || payload.exp * 1000 < Date.now()) {
    localStorage.removeItem("token")
    return null
  }

  return token
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(readStoredToken)

  const payload = token ? decodeToken(token) : null
  const user = payload ? { id: Number(payload.sub), role: payload.role } : null

  async function login(email: string, password: string) {
    const result = await loginRequest({ email, password })
    localStorage.setItem("token", result.token)
    setToken(result.token)
  }

  function logout() {
    localStorage.removeItem("token")
    setToken(null)
  }

  const value = {
    token,
    user,
    isAuthenticated: user !== null,
    isAdmin: user?.role === "ADMIN",
    login,
    logout,
  }

  return <AuthContext value={value}>{children}</AuthContext>
}