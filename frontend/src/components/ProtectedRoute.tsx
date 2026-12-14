import type { ReactNode } from "react"
import { Navigate, useLocation } from "react-router"
import { useAuth } from "@/context/authContext"

export default function ProtectedRoute({ children }: { children: ReactNode }) {
  const { isAuthenticated } = useAuth()
  const location = useLocation()

  if (!isAuthenticated) {
    return <Navigate to="/logga-in" state={{ from: location.pathname }} replace />
  }

  return children
}