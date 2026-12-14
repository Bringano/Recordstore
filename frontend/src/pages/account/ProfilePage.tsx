import OrderTable from "@/pages/account/OrderTable"
import { useEffect, useState } from "react"
import type { FormEvent } from "react"
import { getMe, updateMyUsername } from "@/api/userApi"
import { ApiError } from "@/api/client"
import type { UserDto } from "@/types/user"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import Container from "@/components/Container"
import { inputClass, labelClass } from "@/pages/account/formStyles"
import ReceiptList from "./ReceiptList"

const boxHeadingClass = "mb-6 border-b-[1.5px] border-ink pb-4 font-display text-3xl font-extrabold uppercase"

export default function ProfilePage() {
  const [user, setUser] = useState<UserDto | null>(null)
  const [error, setError] = useState("")
  const [newUsername, setNewUsername] = useState("")
  const [formError, setFormError] = useState("")
  const [formSuccess, setFormSuccess] = useState("")
  const [isSaving, setIsSaving] = useState(false)

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch(() => setError("Kunde inte hämta profilen"))
  }, [])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setFormError("")
    setFormSuccess("")
    setIsSaving(true)

    try {
      const updated = await updateMyUsername({ username: newUsername })
      setUser(updated)
      setNewUsername("")
      setFormSuccess("Klart, användarnamnet är bytt.")
    } catch (err) {
      if (err instanceof ApiError && err.status === 409) {
        setFormError("Användarnamnet är redan upptaget.")
      } else {
        setFormError("Kunde inte byta användarnamn. Försök igen.")
      }
    } finally {
      setIsSaving(false)
    }
  }

  if (error) {
    return (
      <Container>
        <p role="alert">{error}</p>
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
      <h1 className="mb-10 font-display text-7xl font-extrabold uppercase leading-none text-outline">
        Min profil
      </h1>

      <div className="grid grid-cols-2 gap-8">
        <section className="border-[1.5px] border-ink bg-sand-dark p-8">
          <h2 className={boxHeadingClass}>Kontot</h2>
          <dl className="grid grid-cols-[160px_1fr] gap-y-3">
            <dt className={labelClass}>E-post</dt>
            <dd>{user.email}</dd>
            <dt className={labelClass}>Användarnamn</dt>
            <dd>{user.username}</dd>
          </dl>
        </section>

        <section className="border-[1.5px] border-ink bg-paper p-8">
          <h2 className={boxHeadingClass}>Byt användarnamn</h2>
          <form onSubmit={handleSubmit} className="space-y-2">
            <Label htmlFor="username" className={labelClass}>Nytt användarnamn</Label>
            <div className="flex">
              <Input
                id="username"
                placeholder="t.ex. bsidesbengt"
                value={newUsername}
                onChange={(e) => setNewUsername(e.target.value)}
                aria-invalid={formError !== ""}
                className={`${inputClass} flex-1`}
                required
              />
              <button
                type="submit"
                disabled={isSaving}
                className="h-13 bg-ink px-6 font-display text-lg font-bold uppercase tracking-wider text-sand hover:bg-orange disabled:opacity-60"
              >
                {isSaving ? "Sparar..." : "Spara"}
              </button>
            </div>
            {formError && <p role="alert" className="text-sm text-orange">{formError}</p>}
            {formSuccess && <p role="status" className="text-sm">{formSuccess}</p>}
          </form>
        </section>
      </div>
      <OrderTable />
      <ReceiptList />
    </Container>
  )
}