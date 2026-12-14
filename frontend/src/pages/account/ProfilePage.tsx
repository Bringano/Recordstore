import { useEffect, useState } from "react"
import type { FormEvent } from "react"
import { getMe, updateMyUsername } from "@/api/userApi"
import type { UserDto } from "@/types/user"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import Container from "@/components/Container"

export default function ProfilePage() {
  const [user, setUser] = useState<UserDto | null>(null)
  const [error, setError] = useState("")
  const [newUsername, setNewUsername] = useState("")
  const [formMessage, setFormMessage] = useState("")
  const [isSaving, setIsSaving] = useState(false)

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setError("Kunde inte hämta profilen"))
  }, [])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setFormMessage("")
    setIsSaving(true)

    try {
      const updated = await updateMyUsername({ username: newUsername })
      setUser(updated)
      setNewUsername("")
      setFormMessage("Användarnamnet är uppdaterat")
    } catch {
      setFormMessage("Kunde inte uppdatera användarnamnet")
    } finally {
      setIsSaving(false)
    }
  }

  if (error) {
    return (
      <Container>
        <p className="text-red-600">{error}</p>
      </Container>
    )
  }

  if (!user) {
    return (
      <Container>
        <p>Laddar...</p>
      </Container>
    )
  }

  return (
    <Container>
      <div className="max-w-sm space-y-6">
        <div className="space-y-2">
          <h1 className="text-2xl font-bold">Min profil</h1>
          <p>E-post: {user.email}</p>
          <p>Användarnamn: {user.username}</p>
          <p>Roll: {user.roleName}</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-3">
          <Label htmlFor="username">Nytt användarnamn</Label>
          <Input
            id="username"
            value={newUsername}
            onChange={(e) => setNewUsername(e.target.value)}
            required
          />
          <Button type="submit" disabled={isSaving}>
            {isSaving ? "Sparar..." : "Spara"}
          </Button>
          {formMessage && <p>{formMessage}</p>}
        </form>
      </div>
    </Container>
  )
}