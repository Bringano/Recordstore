import { useEffect, useState } from "react"
import { getMe } from "@/api/userApi"
import type { UserDto } from "@/types/user"

export default function ProfilePage() {
  const [user, setUser] = useState<UserDto | null>(null)
  const [error, setError] = useState("")

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setError("Kunde inte hämta profilen"))
  }, [])

  if (error) return <p className="text-red-600">{error}</p>
  if (!user) return <p>Laddar...</p>

  return (
    <div className="space-y-2">
      <h1 className="text-2xl font-bold">Min profil</h1>
      <p>E-post: {user.email}</p>
      <p>Användarnamn: {user.username}</p>
      <p>Roll: {user.roleName}</p>
    </div>
  )
}