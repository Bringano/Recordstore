import { useState } from "react"
import LoginForm from "@/pages/account/LoginForm"
import RegisterForm from "@/pages/account/RegisterForm"

function LoginPage() {
  const [isRegistering, setIsRegistering] = useState(false)

  return (
    <div className="mx-auto max-w-sm">
      <h1 className="mb-6 text-2xl font-bold">
        {isRegistering ? "Skapa konto" : "Logga in"}
      </h1>

      {isRegistering ? <RegisterForm /> : <LoginForm />}

      <p className="mt-4 text-sm">
        {isRegistering ? "Har du redan ett konto? " : "Har du inget konto? "}
        <button type="button" className="underline" onClick={() => setIsRegistering(!isRegistering)}>
          {isRegistering ? "Logga in här" : "Registrera dig här"}
        </button>
      </p>
    </div>
  )
}

export default LoginPage