import { useState, type FormEvent } from "react"
import { useNavigate } from "react-router"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { ApiError } from "@/api/client"
import { register } from "@/api/userApi"
import { useAuth } from "@/context/authContext"
import FormAlert from "@/pages/account/FormAlert"
import { buttonClass, inputClass, labelClass } from "@/pages/account/formStyles"

type FormError = { title: string; text: string }
type Field = "email" | "username" | "password"

function RegisterForm() {
  const { login } = useAuth()
  const navigate = useNavigate()

  const [email, setEmail] = useState("")
  const [username, setUsername] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState<FormError | null>(null)
  const [invalidField, setInvalidField] = useState<Field | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setInvalidField(null)
    setIsSubmitting(true)

    try {
      await register({ email, username, password })
      await login(email, password)
      navigate("/")
    } catch (err) {
      if (err instanceof ApiError && err.status === 409 && err.message === "Email already in use") {
        setError({ title: "E-postadressen används redan", text: "Logga in i stället, eller välj en annan adress." })
        setInvalidField("email")
      } else if (err instanceof ApiError && err.status === 409) {
        setError({ title: "Användarnamnet är upptaget", text: "Välj ett annat användarnamn." })
        setInvalidField("username")
      } else if (err instanceof ApiError && err.status === 400) {
        setError({ title: "Lösenordet är för kort", text: "Det måste vara minst 7 tecken." })
        setInvalidField("password")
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
            aria-invalid={invalidField === "email"}
            className={inputClass}
            required
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="username" className={labelClass}>Användarnamn</Label>
          <Input
            id="username"
            autoComplete="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            aria-invalid={invalidField === "username"}
            className={inputClass}
            required
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="password" className={labelClass}>Lösenord</Label>
          <Input
            id="password"
            type="password"
            autoComplete="new-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={invalidField === "password"}
            className={inputClass}
            required
          />
        </div>
      </div>

      <button type="submit" disabled={isSubmitting} className={`${buttonClass} mt-6`}>
        {isSubmitting ? "Skapar konto..." : "Skapa konto"}
      </button>
    </form>
  )
}

export default RegisterForm