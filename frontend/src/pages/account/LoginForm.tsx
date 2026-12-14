import { useState, type FormEvent } from "react"
import { useNavigate, useLocation } from "react-router"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { ApiError } from "@/api/client"
import { useAuth } from "@/context/authContext"
import FormAlert from "@/pages/account/FormAlert"
import { buttonClass, inputClass, labelClass } from "@/pages/account/formStyles"

type FormError = { title: string; text: string }

function LoginForm() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = (location.state as { from?: string } | null)?.from ?? "/"

  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState<FormError | null>(null)
  const [isInvalid, setIsInvalid] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setIsInvalid(false)
    setIsSubmitting(true)

    try {
      await login(email, password)
      navigate(from, { replace: true })
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        setError({ title: "Fel e-post eller lösenord", text: "Kontrollera stavningen och försök igen." })
        setIsInvalid(true)
      } else {
        setError({ title: "Något gick fel", text: "Försök igen om en stund." })
      }
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <form onSubmit={handleSubmit}>
      {error && <FormAlert title={error.title} text={error.text} />}

      <div className="space-y-5">
        <div className="space-y-2">
          <Label htmlFor="email" className={labelClass}>E-post</Label>
          <Input
            id="email"
            type="email"
            autoComplete="email"
            placeholder="du@exempel.se"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-invalid={isInvalid}
            className={inputClass}
            required
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="password" className={labelClass}>Lösenord</Label>
          <Input
            id="password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={isInvalid}
            className={inputClass}
            required
          />
        </div>
      </div>

      <button type="submit" disabled={isSubmitting} className={`${buttonClass} mt-6`}>
        {isSubmitting ? "Loggar in..." : "Logga in"}
      </button>
    </form>
  )
}

export default LoginForm